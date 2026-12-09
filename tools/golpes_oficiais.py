"""Gera a tabela de golpes por nível dos jogos oficiais que o complemento de ajustes aplica às espécies
do Cobblemon (GolpesOficiais.java).

O Cobblemon usa o learnset do jogo mais recente de cada espécie, mas junta no nível 1 os golpes por
nível de todas as gerações anteriores (o Marshtomp aprende Earthquake e Surf no nível 1 por causa de
Brilliant Diamond/Shining Pearl). A tabela guarda só os golpes por nível do jogo mais recente em que a
espécie aparece, segundo os learnsets do Pokémon Showdown: "9L20" é nível 20 em Scarlet/Violet; os
de evolução ("L0") ficam no nível 1, como no Cobblemon. Na geração 8, Sword/Shield e Brilliant
Diamond/Shining Pearl dividem o mesmo código; vale o menor nível entre os dois.

Entram as espécies do Cobblemon e as formas com golpes próprios. Uma forma sem learnset próprio no
Showdown (Rotom-Heat, Silvally-Fire) usa o da espécie base, como nos jogos; formas inventadas por
outros mods não entram e ficam como estão.

    python3 -I tools/golpes_oficiais.py learnsets.ts pokedex.ts Cobblemon.jar

learnsets.ts e pokedex.ts: data/ do repositório smogon/pokemon-showdown (só lidos como texto).
"""

import json
import re
import sys
import zipfile
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / 'ajustes-addon/resources/pokeverie_ajustes/golpes_por_nivel.json'


def to_id(text):
    return re.sub(r'[^a-z0-9]', '', text.lower())


def read_learnsets(path):
    data, species, inside = {}, None, False
    for line in open(path, encoding='utf-8'):
        match = re.match(r'^\t([a-z0-9]+): \{', line)
        if match:
            species, inside = match.group(1), False
            data[species] = {}
            continue
        if species is None:
            continue
        if re.match(r'^\t\tlearnset: \{', line):
            inside = True
        elif inside and re.match(r'^\t\t\},?$', line):
            inside = False
        elif inside:
            match = re.match(r'^\t\t\t([a-z0-9]+): \[(.*)\],?$', line)
            if match:
                data[species][match.group(1)] = re.findall(r'"([^"]+)"', match.group(2))
    return data


def read_pokedex_ids(path):
    return {m.group(1) for m in re.finditer(r'^\t([a-z0-9]+): \{', open(path, encoding='utf-8').read(), re.M)}


def level_up(learnset):
    """Golpes por nível da geração mais recente: [(nível, golpe)], ou None sem dados."""
    gens = [int(code[0]) for codes in learnset.values() for code in codes if code[1:2] == 'L']
    if not gens:
        return None
    gen = str(max(gens))
    moves = []
    for move, codes in learnset.items():
        levels = [int(code[2:]) for code in codes if code.startswith(gen + 'L')]
        if levels:
            moves.append((max(1, min(levels)), move))
    return sorted(moves)


def main():
    learnsets = read_learnsets(sys.argv[1])
    pokedex = read_pokedex_ids(sys.argv[2])
    table, missing = {}, []
    with zipfile.ZipFile(sys.argv[3]) as jar:
        for name in sorted(jar.namelist()):
            if not re.match(r'data/cobblemon/species/[^/]+/[^/]+\.json$', name):
                continue
            species = json.loads(jar.read(name))
            base = to_id(species['name'])
            entries = [base] + [base + to_id(form['name']) for form in species.get('forms', []) if 'moves' in form]
            for key in entries:
                moves = level_up(learnsets.get(key, {}))
                if moves is None and key != base and key in pokedex:
                    moves = level_up(learnsets.get(base, {}))
                if moves is None:
                    missing.append(key)
                    continue
                table[key] = ','.join(f'{level}:{move}' for level, move in moves)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(table, indent=0, sort_keys=True) + '\n', encoding='utf-8')
    print(f'{len(table)} espécies e formas -> {OUT.relative_to(OUT.parents[3])}')
    if missing:
        print('sem dados oficiais (ficam como no Cobblemon):', ', '.join(missing))


if __name__ == '__main__':
    main()
