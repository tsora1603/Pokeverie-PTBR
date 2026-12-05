#!/usr/bin/env python3
"""Aplica um arquivo de correções pontuais sobre translation/pt_br/<ns>.json.

    python3 tools/apply_fixes.py correcoes.json [outro.json ...]

Formato: {"<namespace>": {"<chave>": "<novo texto>"}}. Seguro para rodar de novo.
Exige os arquivos como argumento: correções antigas reaplicadas desfariam revisões
posteriores. Depois de aplicadas, as correções ficam só em translation/pt_br.
Chaves novas são aceitas quando existem em translation/source/<ns>.json; o arquivo
fica na ordem da fonte."""
import json, sys, glob, os
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
files = sys.argv[1:]
if not files:
    sys.exit(__doc__)
for f in files:
    for ns, fixes in json.load(open(f, encoding='utf-8')).items():
        p = os.path.join(root, 'translation/pt_br', ns + '.json')
        sp = os.path.join(root, 'translation/source', ns + '.json')
        d = json.load(open(p, encoding='utf-8')) if os.path.exists(p) else {}
        src = json.load(open(sp, encoding='utf-8')) if os.path.exists(sp) else {}
        missing = [k for k in fixes if k not in d and k not in src]
        if missing: sys.exit(f'{f}: chaves inexistentes em {ns}: {missing}')
        n = sum(1 for k, v in fixes.items() if d.get(k) != v)
        added = sum(1 for k in fixes if k not in d)
        d.update(fixes)
        if added:
            order = {k: i for i, k in enumerate(src)}
            d = dict(sorted(d.items(), key=lambda kv: order.get(kv[0], len(order))))
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
        open(p, 'a').write('\n')
        print(f'{os.path.basename(f)}: {ns}: {n} alteradas ({added} novas)')
