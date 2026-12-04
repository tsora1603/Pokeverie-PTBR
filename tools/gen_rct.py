#!/usr/bin/env python3
"""Gera translation/pt_br/_rct_trainers.json a partir dos nomes em inglês do RCT,
traduzindo só a classe do treinador (tools/data/rct_classes.json) e mantendo o nome próprio."""
import json, os, collections
R = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
src = json.load(open(os.path.join(R, 'translation/source/_rct_trainers.json')))
C = json.load(open(os.path.join(R, 'tools/data/rct_classes.json')))
EXACT = {
    'Silly Creator': 'Criador Bobo', 'Silly Gambler': 'Apostador Bobo', 'Silly Gian': 'Gian Bobo',
    'Silly Jojo Fan': 'Fã Bobo de JoJo', 'Silly Kid': 'Criança Boba',
    'GAME FREAK’s Morimoto': 'Morimoto da GAME FREAK',
}
keys = sorted(C, key=len, reverse=True)
out, miss = collections.OrderedDict(), collections.Counter()
for k, v in src.items():
    e = v['en']
    t = EXACT.get(e)
    if t is None:
        for c in keys:
            if e == c or e.startswith(c + ' '):
                t = (C[c] + ' ' + e[len(c):].strip()).strip()
                break
    if t is None:
        t = e
        miss[e] += 1
    out[k] = t.replace(' & ', ' e ')
with open(os.path.join(R, 'translation/pt_br/_rct_trainers.json'), 'w', encoding='utf-8') as f:
    json.dump(out, f, ensure_ascii=False, indent=2)
print(len(out), 'treinadores; mantidos como estão:', len(miss))
print(', '.join(sorted(miss)))
