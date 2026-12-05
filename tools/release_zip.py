"""Monta o ZIP de instalação sem recompilar o complemento PT-BR.

Faz o mesmo que `ptbr.py export`, mas reaproveita da release anterior o
complemento (.jar), que só é aceito se o código, os guias e o datapack que ele
embute não mudaram. Se mudaram, use `ptbr.py export`.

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
    files = sorted(p for p in (ROOT / 'overrides').rglob('*')
                   if p.is_file() and p.relative_to(ROOT).as_posix() != DATA_PACK)

    with zipfile.ZipFile(base_path) as base, zipfile.ZipFile(out_path, 'w', zipfile.ZIP_DEFLATED) as out:
        base_names = set(base.namelist())
        if base.read(f'overrides/mods/{ADDON_NAME}') != Path(addon_path).read_bytes():
            fail('o complemento informado não é o mesmo do ZIP anterior')
        out.writestr('manifest.json', json.dumps(manifest, ensure_ascii=False, indent=2))
        out.write(ROOT / 'modlist.html', 'modlist.html')
        for full in files:
            name = full.relative_to(ROOT).as_posix()
            oid = lfs_oid(full.read_bytes()[:200])
            if not oid:
                out.write(full, name)
                continue
            # Arquivo do Git LFS sem conteúdo no checkout: vem do ZIP anterior.
            if name not in base_names:
                fail(f'{name} está no LFS e não existe no ZIP anterior')
            digest = hashlib.sha256()
            with base.open(name) as src, out.open(name, 'w') as dst:
                for chunk in iter(lambda: src.read(1 << 20), b''):
                    digest.update(chunk)
                    dst.write(chunk)
            if digest.hexdigest() != oid:
                fail(f'{name}: o arquivo do ZIP anterior não corresponde ao ponteiro LFS')
        out.write(addon_path, f'overrides/mods/{ADDON_NAME}')

    with zipfile.ZipFile(out_path) as new, zipfile.ZipFile(base_path) as base:
        bad = new.testzip()
        if bad:
            fail(f'ZIP gerado corrompido em {bad}')
        old = {i.filename: i.CRC for i in base.infolist() if not i.is_dir()}
        cur = {i.filename: i.CRC for i in new.infolist()}
    print(f'{out_path}: versão {manifest["version"]}')
    for label, names in (('adicionados', sorted(cur.keys() - old.keys())),
                         ('removidos', sorted(old.keys() - cur.keys())),
                         ('alterados', sorted(n for n in cur.keys() & old.keys() if cur[n] != old[n]))):
        print(f'  {label} ({len(names)}):', *names, sep='\n    ')


if __name__ == '__main__':
    if len(sys.argv) != 4:
        raise SystemExit(__doc__)
    main(*sys.argv[1:])
