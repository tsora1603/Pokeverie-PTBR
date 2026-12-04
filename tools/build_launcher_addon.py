"""Compile the small NeoForge add-on included in the launcher export."""

import hashlib
from io import BytesIO
from itertools import zip_longest
import os
from pathlib import Path
import re
import shutil
import subprocess
from tempfile import NamedTemporaryFile, TemporaryDirectory
from urllib.parse import urlsplit
from urllib.request import getproxies, urlopen
from zipfile import ZipFile

NEOFORGE = '21.1.268'
ADDON_VERSION = '1.0.1'
ADDON_NAME = f'pokeverie-ptbr-{ADDON_VERSION}.jar'
CORE_FILE = '1841225__pokeverie-1.0.0.jar'
MANUSCRIPT = 'assets/pokeverie/guide/gameplay_guides.md'
GROUP = re.compile(r'<!--\s*group:\s*([^|]+?)\s*\|\s*(.+?)\s*-->')
PAGE = re.compile(r'^####\s+(\d+)\s*\.\s*(.+?)\s*$')
NEOFORGE_COORDINATE = f'net/neoforged/neoforge/{NEOFORGE}/neoforge-{NEOFORGE}'
INSTALLER_URL = f'https://maven.neoforged.net/releases/{NEOFORGE_COORDINATE}-installer.jar'
INSTALLER_SHA256 = '6e9da1f350ab34b303ebdec2d446389bd176632d84b61f7ba52eb5a80086c8ff'
COMPILER_URL = 'https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.40.0/ecj-3.40.0.jar'
COMPILER_SHA256 = '05cc22a24e7982970f63a405fc6c820bc80b806f27f3c5a6236fc475f8f7152b'
COMPILE_LIBRARIES = (
    f'{NEOFORGE_COORDINATE}-server.jar',
    'net/minecraft/server/1.21.1-20240808.144430/server-1.21.1-20240808.144430-srg.jar',
    f'{NEOFORGE_COORDINATE}-universal.jar',
    'net/neoforged/fancymodloader/loader/4.0.45/loader-4.0.45.jar',
    'net/fabricmc/sponge-mixin/0.16.4+mixin.0.8.7/sponge-mixin-0.16.4+mixin.0.8.7.jar',
    'net/neoforged/bus/8.0.5/bus-8.0.5.jar',
    'net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar',
)


def sha256(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def verified_download(destination, url, expected_hash):
    if destination.is_file() and sha256(destination) == expected_hash:
        return

    with NamedTemporaryFile(dir=destination.parent, delete=False) as file:
        temporary = Path(file.name)
    try:
        with urlopen(url, timeout=60) as response, temporary.open('wb') as file:
            shutil.copyfileobj(response, file)
        if sha256(temporary) != expected_hash:
            raise RuntimeError(f'SHA-256 divergente para {url}')
        temporary.replace(destination)
    finally:
        temporary.unlink(missing_ok=True)


def java_proxy_options():
    options = []
    for scheme in ('http', 'https'):
        address = urlsplit(getproxies().get(scheme, ''))
        if address.scheme == 'http' and address.hostname:
            options.extend((
                f'-D{scheme}.proxyHost={address.hostname}',
                f'-D{scheme}.proxyPort={address.port or 80}',
            ))
    return options


def guide_structure(manuscript):
    """Record the delimiters and metadata the Pokéverie guide parser consumes."""
    page_line = None
    has_page_text = False
    for line_number, line in enumerate(manuscript.decode('utf-8').splitlines(), 1):
        if not line.strip():
            continue
        if line.startswith('#') or line.startswith(('<!-- category:', '<!-- group:')):
            if page_line is not None and not has_page_text:
                raise ValueError(f'Guia sem texto na página da linha {page_line}')
            page_line = None
        if line.startswith('####'):
            match = PAGE.fullmatch(line)
            if not match:
                raise ValueError(f'Página de guia com título inválido na linha {line_number}: {line}')
            page_line = line_number
            has_page_text = False
            yield line_number, ('page', match[1])
        elif line.startswith('#'):
            yield line_number, ('heading', line.split(maxsplit=1)[0])
        elif line.startswith('<!--'):
            group = GROUP.fullmatch(line)
            yield line_number, ('group', group[1]) if group else ('metadata', line)
        elif page_line is None and line.startswith('>'):
            yield line_number, ('summary',)
        elif page_line is not None:
            has_page_text = True
    if page_line is not None and not has_page_text:
        raise ValueError(f'Guia sem texto na página da linha {page_line}')


def validate_guides(core_jar, translated):
    with ZipFile(core_jar) as wrapper, ZipFile(BytesIO(wrapper.read('pokeverie-core/core.jar'))) as core:
        original_structure = list(guide_structure(core.read(MANUSCRIPT)))
    translated_structure = list(guide_structure(translated))
    missing = (None, None)
    for (source_line, original), (translation_line, target) in zip_longest(
        original_structure, translated_structure, fillvalue=missing
    ):
        if original != target:
            raise ValueError(
                f'Estrutura de guia alterada na linha {translation_line} do manuscrito traduzido '
                f'(original na linha {source_line}): {original!r} → {target!r}'
            )


def build_files(root, cache, data_pack):
    source = root / 'launcher-addon'
    guides = (root / 'translation/embedded/gameplay_guides.md').read_bytes()
    validate_guides(cache.parent / 'mods' / CORE_FILE, guides)
    cache.mkdir(parents=True, exist_ok=True)
    compiler = cache / 'ecj.jar'
    verified_download(compiler, COMPILER_URL, COMPILER_SHA256)

    server = cache / 'server'
    libraries = [server / 'libraries' / name for name in COMPILE_LIBRARIES]
    if not all(path.is_file() for path in libraries):
        installer = cache / 'neoforge-installer.jar'
        verified_download(installer, INSTALLER_URL, INSTALLER_SHA256)
        server.mkdir(exist_ok=True)
        log = cache / 'install-server.log'
        with log.open('w', encoding='utf-8') as output:
            result = subprocess.run(
                ['java', *java_proxy_options(), '-jar', str(installer), '--installServer'],
                cwd=server, stdout=output, stderr=subprocess.STDOUT,
            )
        if result.returncode or not all(path.is_file() for path in libraries):
            raise RuntimeError(f'Falha ao preparar o NeoForge. Veja {log}')

    resources = source / 'resources'
    files = {path.relative_to(resources).as_posix(): path.read_bytes()
             for path in resources.rglob('*') if path.is_file()}
    with TemporaryDirectory(dir=cache) as temporary:
        classes = Path(temporary)
        subprocess.run(
            ['java', '-jar', str(compiler), '-21', '-proc:none', '-encoding', 'UTF-8',
             '-cp', os.pathsep.join(map(str, libraries)), '-d', str(classes),
             *map(str, sorted((source / 'src').rglob('*.java')))],
            check=True,
        )
        files.update({path.relative_to(classes).as_posix(): path.read_bytes()
                      for path in classes.rglob('*.class')})

    files['assets/pokeverie_ptbr/guide/gameplay_guides.md'] = guides
    with ZipFile(data_pack) as archive:
        files.update({f'packs/translation_data/{entry}': archive.read(entry)
                      for entry in archive.namelist()})
    return files
