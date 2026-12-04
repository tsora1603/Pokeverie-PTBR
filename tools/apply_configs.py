#!/usr/bin/env python3
"""Aplica translation/configs.json: troca valores de texto exatos em arquivos de config
(JSON: campos title/description/name; YAML: linhas `name: "..."`). Reaplicável."""
import json, os, re
R = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
M = json.load(open(os.path.join(R, 'translation/configs.json'), encoding='utf-8'))
for rel, table in M.items():
    if rel.startswith('_'):
        continue
    path = os.path.join(R, rel)
    txt = open(path, encoding='utf-8').read()
    n = 0
    for src, dst in table.items():
        if path.endswith('.json'):
            pat = re.compile(r'("(?:title|description|name)"\s*:\s*)' + re.escape(json.dumps(src, ensure_ascii=False)))
            txt, k = pat.subn(lambda m: m.group(1) + json.dumps(dst, ensure_ascii=False), txt)
        else:
            pat = re.compile(r'(name:\s*)"' + re.escape(src) + '"')
            txt, k = pat.subn(lambda m: m.group(1) + '"' + dst + '"', txt)
        n += k
    open(path, 'w', encoding='utf-8').write(txt)
    print(f'{rel}: {n} trocas')
