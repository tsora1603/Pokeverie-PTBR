"""Monta o ZIP de instalação de uma versão que só altera textos.

Parte do ZIP de instalação da release anterior e troca apenas o manifest.json
(que pode ganhar mods novos, junto com o modlist.html), o resource pack de
tradução, as configs com texto listadas em translation/configs.json e, se a
versão do complemento de tradução subiu, esse complemento. O complemento de ajustes
passa igual: se o código dele mudou, use `ptbr.py export`.
Antes, confere que todo o resto do ZIP anterior continua igual ao repositório;
se algo mais mudou, use `ptbr.py export`.

    python3 tools/release_zip.py ZIP_ANTERIOR SAIDA.zip [COMPLEMENTO_SAIDA.jar]

O complemento vem do ZIP anterior. Quando ADDON_VERSION é maior que a versão
dele e o código Java não mudou desde a tag dessa versão, o complemento novo é
montado com as classes já compiladas do anterior e os textos do repositório,
o mesmo conteúdo que `ptbr.py export` geraria.

Arquivos guardados no Git LFS são aceitos sem o conteúdo baixado: o ZIP anterior
fornece o arquivo, desde que o SHA-256 bata com o ponteiro do repositório.
"""

import hashlib
import io
import json
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import ptbr  # noqa: E402
from build_launcher_addon import ADDON_NAME, ADDON_VERSION, AJUSTES_NAME  # noqa: E402
import re  # noqa: E402

ROOT = Path(ptbr.ROOT)
RESOURCE_PACK = 'overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip'
# configs cujo único conteúdo editado pelo projeto é texto traduzido
TEXT_CONFIGS = {k for k in json.loads((ROOT / 'translation' / 'configs.json')
                .read_text(encoding='utf-8')) if not k.startswith('_')}
DATA_PACK = 'overrides/pokeverie-ptbr/Pokeverie-PTBR-Dados.zip'
LFS_HEADER = b'version https://git-lfs.github.com/spec/v1'


def fail(message):
    raise SystemExit(f'ERRO: {message}')


def lfs_oid(data):
    if not data.startswith(LFS_HEADER):
        return None
    for line in data.decode('ascii').splitlines():
        if line.startswith('oid sha256:'):
            return line.split(':', 1)[1]
    fail('ponteiro LFS sem oid sha256')


ADDON_ENTRY = re.compile(r'overrides/mods/pokeverie-ptbr-([0-9.]+)\.jar')
AJUSTES_ENTRY = f'overrides/mods/{AJUSTES_NAME}'


def addon_files():
    """Arquivos do complemento que não são classes, como o export os geraria hoje."""
    resources = ROOT / 'launcher-addon/resources'
    expected = {p.relative_to(resources).as_posix(): p.read_bytes()
                for p in resources.rglob('*') if p.is_file()}
    with zipfile.ZipFile(ROOT / DATA_PACK) as data:
        expected.update({f'packs/translation_data/{n}': data.read(n)
                         for n in data.namelist() if not n.endswith('/')})
    return expected


def code_unchanged_since(tag):
    # As classes do complemento anterior só servem se o código Java e o
    # script de compilação não mudaram desde a release de origem (tag);
    # a linha ADDON_VERSION pode mudar.
    changed = subprocess.run(
        ['git', 'diff', '--quiet', tag, 'HEAD', '--', 'launcher-addon/src', 'ajustes-addon'],
        cwd=ROOT,
    ).returncode

    def script(rev):
        text = subprocess.run(
            ['git', 'show', f'{rev}:tools/build_launcher_addon.py'],
            cwd=ROOT, capture_output=True, text=True, check=True,
        ).stdout
        return re.sub(r"^ADDON_VERSION = .*$", '', text, flags=re.M)

    if changed or script(tag) != script('HEAD'):
        fail(f'o código do complemento mudou desde {tag}; gere o ZIP com ptbr.py export')


def build_addon(old_jar, old_version, base_tag):
    """Complemento desta versão: classes do anterior, textos do repositório."""
    code_unchanged_since(base_tag)
    with zipfile.ZipFile(io.BytesIO(old_jar)) as jar:
        files = {n: jar.read(n) for n in jar.namelist() if n.endswith('.class')}
        names = {n for n in jar.namelist() if not n.endswith('/') and not n.endswith('.class')}
    expected = addon_files()
    if old_version == ADDON_VERSION:
        if names != set(expected):
            fail(f'o complemento tem arquivos diferentes: {sorted(names ^ set(expected))[:10]}')
        with zipfile.ZipFile(io.BytesIO(old_jar)) as jar:
            for name, data in expected.items():
                if jar.read(name) != data:
                    fail(f'{name} mudou desde o complemento {old_version}; suba ADDON_VERSION')
        return old_jar
    if [int(x) for x in ADDON_VERSION.split('.')] <= [int(x) for x in old_version.split('.')]:
        fail(f'ADDON_VERSION {ADDON_VERSION} não é maior que a do ZIP anterior ({old_version})')
    if f'version = "{ADDON_VERSION}"' not in expected['META-INF/neoforge.mods.toml'].decode('utf-8'):
        fail(f'atualize a versão em launcher-addon/resources/META-INF/neoforge.mods.toml para {ADDON_VERSION}')
    files.update(expected)
    out = io.BytesIO()
    with tempfile.TemporaryDirectory() as temporary:
        path = Path(temporary) / ADDON_NAME
        ptbr.zip_dir(files, str(path))
        out.write(path.read_bytes())
    return out.getvalue()


def main(base_path, out_path, addon_out=None):
    manifest = ptbr.export_manifest(ROOT)
    resource_pack = (ROOT / RESOURCE_PACK).read_bytes()

    with zipfile.ZipFile(base_path) as base:
        entries = [i for i in base.infolist() if not i.is_dir()]
        names = {i.filename for i in entries}
        old_addons = [(n, m[1]) for n in names if (m := ADDON_ENTRY.fullmatch(n))]
        if len(old_addons) != 1:
            fail(f'o ZIP anterior deveria ter um complemento em overrides/mods: {old_addons}')
        old_entry, old_version = old_addons[0]
        old_manifest = json.loads(base.read('manifest.json'))
        addon = build_addon(base.read(old_entry), old_version, f"v{old_manifest['version']}")
        if AJUSTES_ENTRY not in names:
            fail(f'o ZIP anterior não tem o {AJUSTES_NAME}; gere o ZIP com ptbr.py export')

        expected = {'manifest.json', 'modlist.html', 'instance.cfg', old_entry, AJUSTES_ENTRY}
        for full in (ROOT / 'overrides').rglob('*'):
            rel = full.relative_to(ROOT).as_posix()
            if full.is_file() and rel != DATA_PACK:
                expected.add(rel)
        if names != expected:
            fail(f'lista de arquivos diferente da release anterior: {sorted(names ^ expected)[:10]}')
        if base.read('instance.cfg').decode('utf-8') != ptbr.PRISM_INSTANCE_CFG:
            fail('instance.cfg mudou desde a release anterior; gere o ZIP com ptbr.py export')

        old_ids = {f['projectID'] for f in old_manifest['files']}
        kept = [f for f in manifest['files'] if f['projectID'] in old_ids]
        added = [f for f in manifest['files'] if f['projectID'] not in old_ids]
        if {**old_manifest, 'version': manifest['version'], 'files': kept} != {**manifest, 'files': kept} \
                or kept != old_manifest['files']:
            fail('manifest.json mudou além da versão e de mods novos; gere o ZIP com ptbr.py export')
        modlist = (ROOT / 'modlist.html').read_bytes()
        if base.read('modlist.html') != modlist and not added:
            fail('modlist.html mudou sem mod novo no manifest; gere o ZIP com ptbr.py export')

        changed = []
        for info in entries:
            name = info.filename
            if not name.startswith('overrides/') or name.startswith('overrides/mods/'):
                continue
            local = (ROOT / name).read_bytes()
            oid = lfs_oid(local)
            if oid:
                with base.open(info) as f:
                    digest = hashlib.sha256()
                    for chunk in iter(lambda: f.read(1 << 20), b''):
                        digest.update(chunk)
                if digest.hexdigest() != oid:
                    fail(f'{name}: o arquivo LFS mudou desde a release anterior')
            elif base.read(name) != local:
                changed.append(name)
        other = [c for c in changed if c != RESOURCE_PACK and c not in TEXT_CONFIGS]
        if other:
            fail(f'arquivos alterados além do resource pack e das configs de texto: {other}')

        with zipfile.ZipFile(out_path, 'w', zipfile.ZIP_DEFLATED) as out:
            for info in entries:
                name = info.filename
                if name == 'manifest.json':
                    out.writestr(info, json.dumps(manifest, ensure_ascii=False, indent=2))
                elif name == 'modlist.html':
                    out.writestr(info, modlist)
                elif name == RESOURCE_PACK:
                    out.writestr(info, resource_pack)
                elif name in changed:
                    out.writestr(info, (ROOT / name).read_bytes())
                elif name == old_entry:
                    info.filename = f'overrides/mods/{ADDON_NAME}'
                    out.writestr(info, addon)
                else:
                    with base.open(info) as src, out.open(info, 'w') as dst:
                        for chunk in iter(lambda: src.read(1 << 20), b''):
                            dst.write(chunk)

    with zipfile.ZipFile(out_path) as check:
        bad = check.testzip()
        if bad:
            fail(f'ZIP gerado corrompido em {bad}')
    if addon_out:
        Path(addon_out).write_bytes(addon)
    print(f'{out_path}: versão {manifest["version"]}, alterados: manifest.json'
          + (f' (+{len(added)} mods: {", ".join(str(f["projectID"]) for f in added)}), modlist.html' if added else '')
          + ''.join(f', {c}' for c in changed)
          + (f', {old_entry} → {ADDON_NAME}' if old_version != ADDON_VERSION else ''))


if __name__ == '__main__':
    if len(sys.argv) not in (3, 4):
        raise SystemExit(__doc__)
    main(*sys.argv[1:])
