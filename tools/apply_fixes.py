#!/usr/bin/env python3
"""Aplica correções pontuais (translation/fixes/*.json) sobre translation/pt_br/<ns>.json.
Formato: {"<namespace>": {"<chave>": "<novo texto>"}}. Seguro para rodar de novo."""
import json, sys, glob, os
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
files = sys.argv[1:] or sorted(glob.glob(os.path.join(root, 'translation/fixes/*.json')))
for f in files:
    for ns, fixes in json.load(open(f, encoding='utf-8')).items():
        p = os.path.join(root, 'translation/pt_br', ns + '.json')
        d = json.load(open(p, encoding='utf-8'))
        missing = [k for k in fixes if k not in d]
        if missing: sys.exit(f'{f}: chaves inexistentes em {ns}: {missing}')
        n = sum(1 for k, v in fixes.items() if d[k] != v)
        d.update(fixes)
        json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
        open(p, 'a').write('\n')
        print(f'{os.path.basename(f)}: {ns}: {n} alteradas')
