#!/usr/bin/env python3
"""Procura termos chineses nos lang zh_cn e mostra o equivalente en_us (itens, lugares, Pokémon)."""
import json, sys, os
cat = json.load(open(os.path.join(os.path.dirname(__file__), '..', '.cache', 'catalog.json')))
pairs = []
for ns, zh in cat['zh_cn'].items():
    en = cat['en_us'].get(ns, {})
    for k, v in zh.items():
        if k in en and len(v) <= 24:
            pairs.append((v, en[k], k))
for term in sys.argv[1:]:
    exact = [p for p in pairs if p[0] == term]
    hits = exact or [p for p in pairs if term in p[0]][:6]
    seen = set()
    out = []
    for z, e, k in hits:
        if e not in seen:
            seen.add(e); out.append(f'{z}={e}')
    print(term, '->', ' | '.join(out[:5]) if out else '?')
