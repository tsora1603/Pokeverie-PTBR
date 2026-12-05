"""Monta o ZIP de instalação de uma versão que só altera textos.

Parte do ZIP de instalação da release anterior e troca apenas o manifest.json
e o resource pack de tradução. Antes, confere que todo o resto do ZIP anterior
continua igual ao repositório; se algo mais mudou, use `ptbr.py export`.

    python3 tools/release_zip.py ZIP_ANTERIOR COMPLEMENTO.jar SAIDA.zip

Arquivos guardados no Git LFS são aceitos sem o conteúdo baixado: o ZIP anterior
fornece o arquivo, desde que o SHA-256 bata com o ponteiro do repositório.
"""

import hashlib
import json
import subprocess
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import ptbr  # noqa: E402
from build_launcher_addon import ADDON_NAME, ADDON_VERSION  # noqa: E402

ROOT = Path(ptbr.ROOT)
RESOURCE_PACK = 'overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip'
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


def check_addon(addon_path):
    """O complemento anterior precisa corresponder ao que o export compilaria hoje."""
    if Path(addon_path).name != ADDON_NAME:
        fail(f'o complemento deve ser {ADDON_NAME}')
    tag = f'v{ADDON_VERSION}-ptbr'
    changed = subprocess.run(
        ['git', 'diff', '--quiet', tag, 'HEAD', '--', 'launcher-addon/src', 'tools/build_launcher_addon.py'],
        cwd=ROOT,
    ).returncode
    if changed:
        fail(f'o código do complemento mudou desde {tag}; gere o ZIP com ptbr.py export')
    with zipfile.ZipFile(addon_path) as jar:
        expected = {'assets/pokeverie_ptbr/guide/gameplay_guides.md':
                    (ROOT / 'translation/embedded/gameplay_guides.md').read_bytes()}
        resources = ROOT / 'launcher-addon/resources'
        expected.update({p.relative_to(resources).as_posix(): p.read_bytes()
                         for p in resources.rglob('*') if p.is_file()})
        with zipfile.ZipFile(ROOT / DATA_PACK) as data:
            expected.update({f'packs/translation_data/{n}': data.read(n)
                             for n in data.namelist() if not n.endswith('/')})
        names = {n for n in jar.namelist() if not n.endswith('/') and not n.endswith('.class')}
        if names != set(expected):
            fail(f'o complemento tem arquivos diferentes: {sorted(names ^ set(expected))[:10]}')
        for name, data in expected.items():
            if jar.read(name) != data:
                fail(f'{name} mudou desde o complemento anterior; gere o ZIP com ptbr.py export')


def main(base_path, addon_path, out_path):
    check_addon(addon_path)
    manifest = ptbr.export_manifest(ROOT)
    resource_pack = (ROOT / RESOURCE_PACK).read_bytes()

    with zipfile.ZipFile(base_path) as base:
        entries = [i for i in base.infolist() if not i.is_dir()]
        names = {i.filename for i in entries}

        expected = {'manifest.json', 'modlist.html', f'overrides/mods/{ADDON_NAME}'}
        for full in (ROOT / 'overrides').rglob('*'):
            rel = full.relative_to(ROOT).as_posix()
            if full.is_file() and rel != DATA_PACK:
                expected.add(rel)
        if names != expected:
            fail(f'lista de arquivos diferente da release anterior: {sorted(names ^ expected)[:10]}')

        old_manifest = json.loads(base.read('manifest.json'))
        if {**old_manifest, 'version': manifest['version']} != manifest:
            fail('manifest.json mudou além da versão; gere o ZIP com ptbr.py export')
        if base.read('modlist.html') != (ROOT / 'modlist.html').read_bytes():
            fail('modlist.html mudou; gere o ZIP com ptbr.py export')
        if base.read(f'overrides/mods/{ADDON_NAME}') != Path(addon_path).read_bytes():
            fail('o complemento informado não é o mesmo do ZIP anterior')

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
        if changed != [RESOURCE_PACK] and changed:
            fail(f'arquivos alterados além do resource pack: {[c for c in changed if c != RESOURCE_PACK]}')

        with zipfile.ZipFile(out_path, 'w', zipfile.ZIP_DEFLATED) as out:
            for info in entries:
                name = info.filename
                if name == 'manifest.json':
                    out.writestr(info, json.dumps(manifest, ensure_ascii=False, indent=2))
                elif name == RESOURCE_PACK:
                    out.writestr(info, resource_pack)
                else:
                    with base.open(info) as src, out.open(info, 'w') as dst:
                        for chunk in iter(lambda: src.read(1 << 20), b''):
                            dst.write(chunk)

    with zipfile.ZipFile(out_path) as check:
        bad = check.testzip()
        if bad:
            fail(f'ZIP gerado corrompido em {bad}')
    print(f'{out_path}: versão {manifest["version"]}, alterados: manifest.json'
          + (f', {RESOURCE_PACK}' if changed else ''))


if __name__ == '__main__':
    if len(sys.argv) != 4:
        raise SystemExit(__doc__)
    main(*sys.argv[1:])
