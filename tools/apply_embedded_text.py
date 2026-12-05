#!/usr/bin/env python3
"""Aplica ao JAR local os guias, nomes e rótulos lidos diretamente pelo Core."""

import argparse
import hashlib
import io
import json
import os
import re
import stat
import tempfile
from pathlib import Path
from zipfile import BadZipFile, ZipFile


ORIGINAL_SHA256 = '73ed01a18d1a493813abe284a6e44a36f7935786f4787e4e9b5b6c1598d11e78'
CORE = 'pokeverie-core/core.jar'
GUIDE = 'assets/pokeverie/guide/gameplay_guides.md'
GUIDE_SHA256 = '13cd775760ef17cc4112ca403f321a0d50c2b136b3b0b6953bb0520561d1a174'
SHOP = 'data/pokeverie/cobbledollars/shop/restaurant_free_food.json'
TRAINERS = 'data/rctmod/trainers/'
HAN = re.compile(r'[\u3400-\u9fff\U00020000-\U0002fa1f]')


def digest(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def guide_structure(data):
    structure = []
    for line in data.decode('utf-8').splitlines():
        if line.startswith('<!-- group:'):
            structure.append(line.partition('|')[0])
        elif line.startswith('<!--'):
            structure.append(line)
        elif line.startswith('#'):
            structure.append(line.partition(' ')[0])
    return structure


def replace_entries(source, target, replacements):
    with ZipFile(source) as original, ZipFile(target, 'w') as rewritten:
        rewritten.comment = original.comment
        for info in original.infolist():
            data = replacements.get(info.filename)
            if data is None:
                data = original.read(info)
            rewritten.writestr(info, data)


def build_replacements(original, guide, data_pack):
    bundled_guide = original.read(GUIDE)
    if hashlib.sha256(bundled_guide).hexdigest() != GUIDE_SHA256:
        raise ValueError('O manuscrito original não corresponde ao Pokéverie 1.0.0 esperado.')
    if HAN.search(guide.decode('utf-8')) or guide_structure(guide) != guide_structure(bundled_guide):
        raise ValueError('O guia traduzido contém caracteres chineses ou alterou a estrutura esperada.')

    replacements = {GUIDE: guide}
    with ZipFile(data_pack) as pack:
        for source in pack.namelist():
            if source.startswith(TRAINERS) and source.endswith('.json'):
                target = f'packs/pokeverie_data/{source}'
                before = json.loads(original.read(target))
                after = json.loads(pack.read(source))
                if not HAN.search(before['name']) or HAN.search(after['name']):
                    raise ValueError(f'Nome de treinador não corresponde à tradução esperada: {source}')
                before['name'] = after['name']
            elif source == SHOP:
                target = SHOP
                before = json.loads(original.read(target))
                after = json.loads(pack.read(source))
                if len(before) != len(after):
                    raise ValueError('A loja de viagem foi alterada no datapack.')
                for previous, translated in zip(before, after):
                    previous['name'] = translated['name']
            else:
                continue
            if before != after:
                raise ValueError(f'O datapack altera dados além do nome exibido: {source}')
            replacements[target] = pack.read(source)
    if len(replacements) != 1561 or SHOP not in replacements:
        raise ValueError('Use o datapack PT-BR desta versão, com 1.559 nomes e a loja de viagem.')
    return replacements


def patch(jar, guide, data_pack):
    backup = jar.with_suffix('.jar.original')
    jar_digest = digest(jar)
    if backup.exists() and digest(backup) != ORIGINAL_SHA256:
        raise ValueError(f'O backup existente tem outro conteúdo: {backup}')
    if jar_digest != ORIGINAL_SHA256 and not backup.exists():
        raise ValueError('JAR diferente do Pokéverie Core 1.0.0 oficial. Use o arquivo do CurseForge 9953426.')

    source = backup if backup.exists() else jar
    with ZipFile(source) as outer:
        original_core = outer.read(CORE)
    with ZipFile(io.BytesIO(original_core)) as original:
        replacements = build_replacements(original, guide.read_bytes(), data_pack)

    with tempfile.TemporaryDirectory(dir=jar.parent) as tmp:
        rewritten_core = Path(tmp) / 'core.jar'
        replace_entries(io.BytesIO(original_core), rewritten_core, replacements)
        output = Path(tmp) / jar.name
        replace_entries(source, output, {CORE: rewritten_core.read_bytes()})
        if jar_digest == digest(output):
            print('Os textos PT-BR já estão aplicados.')
            return
        if jar_digest != ORIGINAL_SHA256:
            raise ValueError('O JAR já foi alterado. Restaure o backup oficial antes de aplicar outra versão.')
        with ZipFile(output) as check:
            if check.testzip() is not None:
                raise ValueError('O JAR atualizado não passou no teste de integridade.')
        if digest(jar) != jar_digest:
            raise ValueError('Outro processo alterou o JAR. Feche o jogo e tente novamente.')
        if not backup.exists():
            os.link(jar, backup)
        output.chmod(stat.S_IMODE(jar.stat().st_mode))
        output.replace(jar)
    print(f'Guias, loja e nomes dos treinadores aplicados. Backup: {backup}')


def main():
    folder = Path(__file__).resolve().parent
    bundled_guide = folder / 'gameplay_guides.md'
    in_profile = bundled_guide.is_file()
    root = folder.parent
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('jar', type=Path, nargs='?', default=root / 'mods/pokeverie-1.0.0.jar')
    parser.add_argument('--guide', type=Path, default=(bundled_guide if in_profile else
                        root / 'translation/embedded/gameplay_guides.md'))
    parser.add_argument('--data-pack', type=Path, default=(folder / 'Pokeverie-PTBR-Dados.zip' if in_profile else
                        root / 'overrides/pokeverie-ptbr/Pokeverie-PTBR-Dados.zip'))
    args = parser.parse_args()
    try:
        patch(args.jar.resolve(strict=True), args.guide, args.data_pack)
    except (OSError, ValueError, BadZipFile, KeyError) as error:
        parser.exit(1, f'Erro: {error}\n')


if __name__ == '__main__':
    main()
