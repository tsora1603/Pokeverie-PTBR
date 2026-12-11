"""Compila os dois complementos NeoForge que vão no ZIP de instalação.

pokeverie-ptbr (launcher-addon/): a tradução, os textos que o resource pack não alcança e o layout para
os rótulos mais longos em português. pokeverie-ajustes (ajustes-addon/): correções de interface e ajustes
de jogabilidade, que valem em qualquer idioma.
"""

import hashlib
import json
import os
import re
import unicodedata
from pathlib import Path
import shutil
import subprocess
from tempfile import NamedTemporaryFile, TemporaryDirectory
from urllib.parse import urlsplit
from urllib.request import getproxies, urlopen
from zipfile import ZipFile

NEOFORGE = '21.1.268'
ADDON_VERSION = '1.0.19'
ADDON_NAME = f'pokeverie-ptbr-{ADDON_VERSION}.jar'
AJUSTES_VERSION = '1.0.19'
AJUSTES_NAME = f'pokeverie-ajustes-{AJUSTES_VERSION}.jar'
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
    'it/unimi/dsi/fastutil/8.5.12/fastutil-8.5.12.jar',
    'com/mojang/datafixerupper/8.0.16/datafixerupper-8.0.16.jar',
    'com/google/code/gson/gson/2.10.1/gson-2.10.1.jar',
    'org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar',
    'io/netty/netty-buffer/4.1.97.Final/netty-buffer-4.1.97.Final.jar',
    'io/netty/netty-common/4.1.97.Final/netty-common-4.1.97.Final.jar',
    'org/ow2/asm/asm/9.10.1/asm-9.10.1.jar',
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


# O Pokéverie Core corta as falas longas da história nas vírgulas do texto chinês
# (assets/pokeverie/story/dialogue_splits.tsv), e em português uma frase pode vir em pedaços. As partes
# são juntadas até uma terminar a frase: o complemento passa menos partes ao Core (DialogueSplits) e o
# resource pack põe o texto juntado nas chaves delas.
SPLIT_KEY = re.compile(r'(.+)\.split_(\d+)$')
SENTENCE_END = re.compile(r'[.!?…)"”»]\s*$')


def dialogue_split_groups(translations):
    """{chave base: [quantas partes cada parte juntada reúne]}, para as falas que têm partes juntadas."""
    parts = {}
    for key, text in translations.items():
        match = SPLIT_KEY.match(key)
        if match:
            parts.setdefault(match.group(1), {})[int(match.group(2))] = text
    groups = {}
    for base, texts in parts.items():
        if sorted(texts) != list(range(1, len(texts) + 1)):
            continue
        sizes, size = [], 0
        for number in range(1, len(texts) + 1):
            size += 1
            if SENTENCE_END.search(texts[number]) or number == len(texts):
                sizes.append(size)
                size = 0
        if len(sizes) < len(texts):
            groups[base] = sizes
    return groups


def joined_split_texts(translations, groups):
    """O texto de cada parte juntada, nas chaves split_1, split_2..., em ordem."""
    joined = {}
    for base, sizes in groups.items():
        first = 1
        for number, size in enumerate(sizes, 1):
            joined[f'{base}.split_{number}'] = ' '.join(
                translations[f'{base}.split_{part}'] for part in range(first, first + size))
            first += size
    return joined

# Textos em inglês das estruturas (placas, livros escritos, nomes de itens): o complemento os troca ao
# carregar (StructureTexts). A chave é o texto em inglês, de translation/source/_structure_texts.json e
# translation/pt_br/_structure_texts.json.
BOOK_WIDTH = 112      # a página do livro tem 114 px de largura
BOOK_LINES = 14       # e mostra 14 linhas
NARROW = {' ': 4, 'i': 2, 'l': 3, 't': 4, 'I': 4, 'f': 5, 'k': 5, '.': 2, ',': 2, ':': 2, ';': 2,
          "'": 2, '!': 2, '|': 2, '`': 3, '’': 2, '‘': 2, '(': 5, ')': 5, '[': 4, ']': 4,
          '{': 5, '}': 5, '<': 5, '>': 5, '"': 5, '“': 5, '”': 5, '*': 5, '—': 9}


def char_width(char, bold):
    base = unicodedata.normalize('NFD', char)[0]
    return NARROW.get(char, NARROW.get(base, 6)) + (1 if bold else 0)


def active_codes(text):
    """Os códigos de formatação § ainda valendo no fim do texto."""
    codes = []
    for code in re.findall(r'§(.)', text):
        code = code.lower()
        if code in '0123456789abcdef':
            codes = [code]
        elif code == 'r':
            codes = []
        elif code in 'klmno':
            codes.append(code)
    return ''.join('§' + code for code in codes)


def line_starts(text):
    """Índice do caractere onde começa cada linha que o livro mostra (quebrando nos espaços, como o Minecraft)."""
    starts, width, bold, index, last_space = [0], 0, False, 0, None
    while index < len(text):
        char = text[index]
        if char == '§' and index + 1 < len(text):
            code = text[index + 1].lower()
            bold = code == 'l' or (bold and code in 'klmno')
            index += 2
            continue
        if char == '\n':
            starts.append(index + 1)
            width, last_space = 0, None
        else:
            if char == ' ':
                last_space = index
            width += char_width(char, bold)
            if width > BOOK_WIDTH:
                cut = last_space + 1 if last_space is not None and last_space + 1 > starts[-1] else index
                starts.append(cut)
                width = sum(char_width(c, bold) for c in text[cut:index + 1] if c != '§')
                last_space = None
        index += 1
    return starts


def paginate(page):
    """Divide uma página traduzida que não caberia numa página do livro."""
    pages = []
    while True:
        starts = line_starts(page.rstrip())
        if len(starts) <= BOOK_LINES:
            pages.append(page)
            return pages
        cut = starts[BOOK_LINES]
        pages.append(page[:cut].rstrip(' '))
        page = active_codes(page[:cut]) + page[cut:].lstrip(' ')


def book_key(title, first_page):
    """Título e primeira página, sem os códigos § e com os espaços em sequência juntados, como StructureTexts.bookKey."""
    # strip() dos caracteres até o espaço, como o String.trim do Java
    text = re.sub(r'[ \t\n\r\f]+', ' ', re.sub('§.', '', first_page)).strip(''.join(map(chr, range(33))))
    return f'{title}\n{text}'


def tsv_field(text):
    return text.replace('\\', '\\\\').replace('\t', '\\t').replace('\n', '\\n')


def structure_texts(source, translated):
    rows = []
    books = {}
    for key, item in source.items():
        if key not in translated:
            continue
        english, portuguese = item['en'], translated[key]
        if key.startswith('structure.sign.'):
            rows.append(('S', english, portuguese))
        elif key.startswith('structure.name.'):
            rows.append(('N', english, portuguese))
        elif key.startswith('structure.book.'):
            book, _, part = key[len('structure.book.'):].partition('.')
            entry = books.setdefault(book, {'pages': {}})
            if part == 'title':
                entry['title'] = (english, portuguese)
            else:
                entry['pages'][int(part.split('.')[1])] = (english, portuguese)
    for entry in books.values():
        numbers = sorted(entry['pages'])
        pages = [text for number in numbers for text in paginate(entry['pages'][number][1])]
        title_en, title_pt = entry['title']
        rows.append(('B', book_key(title_en, entry['pages'][numbers[0]][0]), title_pt, *pages))
    return ''.join('\t'.join(map(tsv_field, row)) + '\n' for row in rows).encode('utf-8')


def compile_addon(source, cache):
    """Recursos e classes compiladas do complemento em source (launcher-addon/ ou ajustes-addon/)."""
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
        classes = Path(temporary) / 'classes'
        classpath = list(map(str, libraries))
        # stubs/: assinaturas mínimas de classes de outros mods, só para compilar;
        # não entram no jar (em jogo, valem as classes do próprio mod)
        stubs = sorted((source / 'stubs').rglob('*.java'))
        if stubs:
            stub_classes = Path(temporary) / 'stubs'
            subprocess.run(
                ['java', '-jar', str(compiler), '-21', '-proc:none', '-encoding', 'UTF-8',
                 '-cp', os.pathsep.join(classpath), '-d', str(stub_classes), *map(str, stubs)],
                check=True,
            )
            classpath.append(str(stub_classes))
        subprocess.run(
            ['java', '-jar', str(compiler), '-21', '-proc:none', '-encoding', 'UTF-8',
             '-cp', os.pathsep.join(classpath), '-d', str(classes),
             *map(str, sorted((source / 'src').rglob('*.java')))],
            check=True,
        )
        files.update({path.relative_to(classes).as_posix(): path.read_bytes()
                      for path in classes.rglob('*.class')})
    return files


def build_ajustes_files(root, cache):
    return compile_addon(root / 'ajustes-addon', cache)


def build_files(root, cache, data_pack):
    files = compile_addon(root / 'launcher-addon', cache)

    # Nome em inglês -> nome em português, para os NPCs que as estruturas nomeiam em inglês (EntityNames)
    names = json.loads((root / 'translation/pt_br/_entity_names.json').read_text(encoding='utf-8'))
    files['pokeverie_ptbr/entity_names.tsv'] = ''.join(
        f'{english}\t{portuguese}\n' for english, portuguese in names.items()).encode('utf-8')

    translations = {}
    for path in sorted((root / 'translation/pt_br').glob('*.json')):
        translations.update(json.loads(path.read_text(encoding='utf-8')))
    files['pokeverie_ptbr/dialogue_splits.tsv'] = ''.join(
        f'{base}\t{",".join(map(str, sizes))}\n'
        for base, sizes in sorted(dialogue_split_groups(translations).items())).encode('utf-8')

    structure_source = json.loads(
        (root / 'translation/source/_structure_texts.json').read_text(encoding='utf-8'))
    files['pokeverie_ptbr/structure_texts.tsv'] = structure_texts(structure_source, translations)

    with ZipFile(data_pack) as archive:
        files.update({f'packs/translation_data/{entry}': archive.read(entry)
                      for entry in archive.namelist()})
    return files
