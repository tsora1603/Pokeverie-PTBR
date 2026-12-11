#!/usr/bin/env python3
"""Pipeline de tradução PT-BR do Pokéverie.

Subcomandos:
  fetch                 baixa mods do manifest.json e DLCs para .cache/mods
  catalog               extrai en_us/zh_cn/pt_br de todos os mods/packs -> .cache/catalog.json
  sources               aplica translation/scope.json -> translation/source/<ns>.json
  status                progresso por namespace
  next NS [-n N]        gera lote de strings não traduzidas (.cache/batch/NS.tsv)
  apply NS ARQ          aplica lote traduzido (linhas "id<TAB>texto")
  validate [NS] [--complete] confere formatação e, opcionalmente, cobertura
  build [--resource-only] gera resource pack e, por padrão, o datapack em overrides/
  export                 gera os ZIPs de instalação DH e Lite, com os dois complementos

Os textos usam \\n literal para quebras de linha dentro dos lotes TSV.
"""
import argparse, io, json, os, re, sys, zipfile, subprocess, urllib.parse
from collections import OrderedDict, defaultdict
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from tempfile import TemporaryDirectory

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, '.cache')
TR = os.path.join(ROOT, 'translation')
PACK_VERSION = '1.3.3'
CJK = re.compile(r'[\u3400-\u9fff]')


def jload(p):
    with open(p, encoding='utf-8-sig') as f:
        return json.load(f, object_pairs_hook=OrderedDict)


def jdump(obj, p):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write('\n')


# ---------------------------------------------------------------- fetch
def cmd_fetch(a):
    mods = os.path.join(CACHE, 'mods')
    os.makedirs(mods, exist_ok=True)
    m = jload(os.path.join(ROOT, 'manifest.json'))

    def get(f):
        p, fi = f['projectID'], f['fileID']
        url = f"https://www.curseforge.com/api/v1/mods/{p}/files/{fi}/download"
        loc = subprocess.run(['curl', '-s', '-m', '30', '-o', '/dev/null', '-w', '%{redirect_url}', url],
                             capture_output=True, text=True).stdout.strip()
        if not loc:
            return f'FALHA {p}/{fi}: sem redirect'
        name = urllib.parse.unquote(urllib.parse.urlparse(loc).path.split('/')[-1])
        out = os.path.join(mods, f'{p}__{name}')
        if os.path.exists(out) and os.path.getsize(out) > 0:
            return None
        r = subprocess.run(['curl', '-s', '-L', '--retry', '3', '-m', '600', '-o', out, loc])
        return None if r.returncode == 0 else f'FALHA {p}/{fi}: curl {r.returncode}'

    with ThreadPoolExecutor(8) as ex:
        for res in ex.map(get, m['files']):
            if res:
                print(res)
    dlc = os.path.join(ROOT, 'overrides/config/dlc_manager/required')
    for f in sorted(os.listdir(dlc)):
        if not f.endswith('.dc'):
            continue
        t = open(os.path.join(dlc, f), encoding='utf-8').read()
        url = re.search(r'directUrl = \["([^"]+)"', t)
        name = re.search(r'file_name = "([^"]+)"', t)
        if url and name:
            out = os.path.join(mods, 'dlc__' + name.group(1))
            if not os.path.exists(out):
                subprocess.run(['curl', '-s', '-L', '-o', out, url.group(1)])
    print('ok:', len(os.listdir(mods)), 'arquivos em', mods)


# ---------------------------------------------------------------- catalog
def iter_zip(zf, prefix):
    """Gera (caminho, bytes) para lang/npcs/trainers, inclusive em jars aninhados."""
    for info in zf.infolist():
        n = info.filename
        low = n.lower()
        if low.endswith(('.jar', '.zip')):
            try:
                with zipfile.ZipFile(io.BytesIO(zf.read(n))) as z2:
                    yield from iter_zip(z2, prefix + '!' + n)
            except zipfile.BadZipFile:
                pass
        elif (re.search(r'/lang/(en_us|zh_cn|pt_br)\.json$', low)
              or re.search(r'data/[^/]+/(npcs|dialogues)/.+\.json$', low)
              or re.search(r'data/rctmod/trainers/.+\.json$', low)
              or ADVANCEMENT.search(low)):
            yield prefix + '!' + n, zf.read(n)


# conquistas: o título e a descrição às vezes vêm como texto fixo, que nenhum idioma traduz
ADVANCEMENT = re.compile(r'(?:^|/)data/[^/]+/advancements?/.+\.json$')


def literal_text(component):
    """O texto de um componente sem chave de tradução (None se ele usa translate)."""
    if isinstance(component, str):
        return component or None
    if isinstance(component, list):
        parts = [literal_text(part) for part in component]
        return None if None in parts else ''.join(parts) or None
    if isinstance(component, dict) and 'translate' not in component:
        parts = [component.get('text', '')] + [literal_text(part) or '' for part in component.get('extra', [])]
        return ''.join(parts) or None
    return None


def advancement_texts(obj):
    display = obj.get('display') if isinstance(obj, dict) else None
    if not isinstance(display, dict):
        return {}
    texts = {field: literal_text(display.get(field)) for field in ('title', 'description')}
    return {field: text for field, text in texts.items() if text and re.search(r'[A-Za-z]', text)}


def advancement_key(rel, field):
    """data/<ns>/advancement/<caminho>.json -> pokeverie_ptbr.advancement.<ns>.<caminho>.<campo>"""
    m = re.match(r'data/([^/]+)/advancements?/(.+)\.json$', rel)
    return f"pokeverie_ptbr.advancement.{m.group(1)}.{m.group(2).replace('/', '.')}.{field}"


def layer_of(path):
    # 0 = mod; 1 = pack embutido em mod; 2 = pack global do modpack
    if path.startswith('OVR:'):
        return 2
    return 1 if re.search(r'!(?:[^!]*/)?packs/[^/]+/(assets|data)/', path) else 0


def cmd_catalog(a):
    mods = os.path.join(CACHE, 'mods')
    entries = []
    for f in sorted(os.listdir(mods)):
        try:
            with zipfile.ZipFile(os.path.join(mods, f)) as z:
                entries += list(iter_zip(z, f))
        except zipfile.BadZipFile:
            print('ignorado (não é zip):', f)
    gp = os.path.join(ROOT, 'overrides/global_packs')
    for d in ('both', 'resourcepacks', 'datapacks'):
        for f in sorted(os.listdir(os.path.join(gp, d))):
            if f.endswith('.zip') and 'PTBR' not in f:
                try:
                    with zipfile.ZipFile(os.path.join(gp, d, f)) as z:
                        entries += list(iter_zip(z, f'OVR:{d}/{f}'))
                except zipfile.BadZipFile:
                    pass
    entries.sort(key=lambda e: layer_of(e[0]))
    lang = {'en_us': defaultdict(OrderedDict), 'zh_cn': defaultdict(OrderedDict), 'pt_br': defaultdict(OrderedDict)}
    npcs, trainers, dialogues, advancements = {}, {}, {}, {}
    for path, data in entries:
        if '/zh_translation/' in path:
            continue
        inner = path.split('!')[-1]
        try:
            obj = json.loads(data.decode('utf-8-sig'), object_pairs_hook=OrderedDict)
        except Exception:
            continue
        m = re.search(r'assets/([^/]+)/lang/(en_us|zh_cn|pt_br)\.json$', inner)
        if m and isinstance(obj, dict):
            lang[m.group(2)][m.group(1)].update({k: v for k, v in obj.items() if isinstance(v, str)})
        elif '/npcs/' in inner:
            npcs[inner] = {'src': path, 'names': obj.get('names', []) if isinstance(obj, dict) else []}
        elif '/dialogues/' in inner:
            dialogues[inner] = path
        elif ADVANCEMENT.search(inner):
            # a camada de cima vale: se ela traduz o texto, a conquista sai da lista
            rel = re.sub(r'^.*?(?=data/[^/]+/advancements?/)', '', inner)
            texts = advancement_texts(obj)
            advancements[rel] = dict(src=path, **texts) if texts else None
        elif 'rctmod/trainers/' in inner:
            tid = inner.split('/')[-1][:-5]
            trainers.setdefault(tid, {})[('pokeverie' if 'pokeverie' in path else 'rct')] = {
                'src': path, 'name': obj.get('name') if isinstance(obj, dict) else None}
    cat = {'en_us': lang['en_us'], 'zh_cn': lang['zh_cn'], 'pt_br': lang['pt_br'], 'npcs': npcs, 'trainers': trainers,
           'advancements': {rel: info for rel, info in sorted(advancements.items()) if info}}
    jdump(cat, os.path.join(CACHE, 'catalog.json'))
    print('namespaces en:', len(lang['en_us']), 'zh:', len(lang['zh_cn']), 'pt:', len(lang['pt_br']),
          '| npcs:', len(npcs), '| treinadores:', len(trainers), '| conquistas com texto fixo:', len(cat['advancements']))


# ---------------------------------------------------------------- sources
def in_scope(key, rules):
    inc = rules.get('include')
    if inc and not any(re.search(p, key) for p in inc):
        return False
    if any(re.search(p, key) for p in rules.get('allow', [])):
        return True
    return not any(re.search(p, key) for p in rules.get('exclude', []))


def cmd_sources(a):
    cat = jload(os.path.join(CACHE, 'catalog.json'))
    scope = jload(os.path.join(TR, 'scope.json'))
    glob_ex = scope.get('global_exclude', [])
    skip = set(scope.get('skip_namespaces', []))
    keep_en = scope.get('keep_english', [])
    listed = scope['namespaces']
    for ns in sorted(set(cat['en_us']) | set(listed)):
        if ns in skip:
            continue
        en = cat['en_us'].get(ns, {})
        zh = cat['zh_cn'].get(ns, {})
        pt = cat['pt_br'].get(ns, {})
        rules = dict(listed.get(ns, {}))
        rules['exclude'] = glob_ex + rules.get('exclude', [])
        out = OrderedDict()
        keys = list(en.keys()) + [k for k in zh if k not in en and rules.get('zh_only')]
        for k in keys:
            if not in_scope(k, rules):
                continue
            e, z = en.get(k), zh.get(k)
            if e is not None and not re.search(r'[A-Za-zÀ-ÿ]', e) and not CJK.search(e):
                continue  # só símbolos/números
            item = OrderedDict()
            item['en'] = e if e is not None else ''
            if z and (e is None or CJK.search(e) or rules.get('with_zh')):
                item['zh'] = z
            if any(re.search(p, k) for p in keep_en):
                item['keep'] = True
            elif pt.get(k) and pt[k] != e and not CJK.search(pt[k]):
                item['mod'] = pt[k]
            out[k] = item
        path = os.path.join(TR, 'source', ns + '.json')
        if out:
            jdump(out, path)
        elif os.path.exists(path):
            os.remove(path)
    print('fontes:', len(os.listdir(os.path.join(TR, 'source'))), 'arquivos')
    # nomes de NPCs do Cobblemon (são chaves de tradução literais, às vezes em chinês)
    names = OrderedDict()
    allen = {}
    for d in cat['en_us'].values():
        allen.update(d)
    for inner, info in sorted(cat['npcs'].items()):
        for n in info['names']:
            if isinstance(n, str) and n not in allen and CJK.search(n):
                names[n] = OrderedDict(en='', zh=n)
    jdump(names, os.path.join(TR, 'source', '_npc_names.json'))
    # nomes dos treinadores RCT sobrescritos em chinês pelo Pokeverie
    tr = OrderedDict()
    for tid, d in sorted(cat['trainers'].items()):
        pv, rc = d.get('pokeverie'), d.get('rct')
        if pv and pv.get('name') and CJK.search(pv['name']):
            tr[tid] = OrderedDict(en=(rc or {}).get('name') or '', zh=pv['name'])
    jdump(tr, os.path.join(TR, 'source', '_rct_trainers.json'))
    # conquistas com título ou descrição em texto fixo: o pacote de dados as troca por chaves de tradução
    adv = OrderedDict()
    for rel, info in sorted(cat.get('advancements', {}).items()):
        for field in ('title', 'description'):
            if info.get(field):
                adv[advancement_key(rel, field)] = OrderedDict(en=info[field])
    jdump(adv, os.path.join(TR, 'source', '_advancements.json'))
    print('_npc_names:', len(names), '| _rct_trainers:', len(tr), '| _advancements:', len(adv))


# ---------------------------------------------------------------- batches
def needs_pt(item):
    """A chave precisa de tradução nossa: o mod não traz pt_br e ela não fica em inglês."""
    return 'mod' not in item and not item.get('keep')


def load_ns(ns):
    src = jload(os.path.join(TR, 'source', ns + '.json'))
    p = os.path.join(TR, 'pt_br', ns + '.json')
    dst = jload(p) if os.path.exists(p) else OrderedDict()
    return src, dst, p


def esc(s):
    return s.replace('\\', '\\\\').replace('\n', '\\n').replace('\t', '\\t')


def unesc(s):
    out, i = [], 0
    while i < len(s):
        c = s[i]
        if c == '\\' and i + 1 < len(s):
            n = s[i + 1]
            out.append({'n': '\n', 't': '\t', '\\': '\\'}.get(n, '\\' + n))
            i += 2
        else:
            out.append(c)
            i += 1
    return ''.join(out)


def cmd_next(a):
    src, dst, _ = load_ns(a.ns)
    keys = [k for k in src if k not in dst and needs_pt(src[k]) and (not a.prefix or k.startswith(a.prefix))]
    batch = keys[:a.n]
    os.makedirs(os.path.join(CACHE, 'batch'), exist_ok=True)
    idx = {k: i for i, k in enumerate(src)}
    lines = []
    for k in batch:
        s = src[k]
        text = s['en'] if s['en'] and not CJK.search(s['en']) else s.get('zh', s['en'])
        tag = '' if text is s['en'] else '[ZH] '
        extra = f"  ||ZH: {esc(s['zh'])}" if a.zh and 'zh' in s and tag == '' else ''
        lines.append(f"{idx[k]}\t{tag}{esc(text)}{extra}")
    p = os.path.join(CACHE, 'batch', a.ns + '.tsv')
    with open(p, 'w', encoding='utf-8') as f:
        f.write('\n'.join(lines) + '\n')
    print(f'# {a.ns}: {len(batch)} de {len(keys)} pendentes (total {len(src)}) -> {p}')
    if not a.quiet:
        print('\n'.join(lines))


def cmd_apply(a):
    src, dst, p = load_ns(a.ns)
    keys = list(src)
    n = bad = 0
    for line in open(a.file, encoding='utf-8'):
        line = line.rstrip('\n')
        if not line.strip() or line.startswith('#'):
            continue
        i, _, txt = line.partition('\t')
        if not i.strip().isdigit():
            print('linha inválida:', line[:80]); bad += 1; continue
        k = keys[int(i)]
        dst[k] = unesc(txt)
        n += 1
    ordered = OrderedDict((k, dst[k]) for k in keys if k in dst)
    jdump(ordered, p)
    probs = check_ns(a.ns, src, ordered, only=None)
    print(f'{a.ns}: +{n} aplicadas, {len(ordered)}/{len(src)} traduzidas, {len(probs)} alertas')
    for pr in probs[:30]:
        print('  !', pr)


# ---------------------------------------------------------------- validate
PH = re.compile(r'%(?:\d+\$)?[sdf%]|§[0-9a-fk-orA-FK-OR]|\{\{[^}]*\}\}|\{[A-Za-z0-9_.:]*\}|<[^<>\s]+>|\$\{[^}]+\}')


def placeholders(s):
    return sorted(PH.findall(s or ''))


KEEP_STYLE_NS = {'_rct_trainers', '_npc_names'}
TYPES_EN = 'Fire|Water|Grass|Electric|Ice|Fighting|Poison|Ground|Flying|Psychic|Bug|Rock|Ghost|Dragon|Dark|Steel|Fairy|Stellar'
# termos que o glossário não aceita: (regex no PT, regex no inglês que libera o caso, mensagem)
STYLE_RULES = [
    (r'(?<![.])[.][.](?![.])', None, 'ponto duplo'),
    (r'\S  +\S', None, 'espaço duplo'),
    (r'(?i)\b(?!para\b)([a-zà-ÿ]{3,}) \1\b', None, 'palavra repetida'),
    (r'\bComerciante', None, 'use Mercador (Merchant)'),
    (r'Hortel[ãa]', None, 'use Menta (Mint)'),
    (r'\bBagas?\b(?! (?:[Dd]oces|[Bb]rilhantes|com [Cc]hocolate))', None, 'use Fruta (Berry); bagas só para Bagas doces/brilhantes'),
    (r'Reanima', None, 'use Reviver (Revive)'),
    (r'M[áa]quinas? (?:Oculta|Técnica)', None, 'TM/HM ficam em inglês'),
    (r'\b(?:MT|DT)s?\b', r'\bMT\b', 'TM/TR ficam em inglês'),
    (r'Mega[ -]Evol', None, 'use Megaevolução / megaevoluir'),
    (r'Z-Crystal', None, 'use Cristal Z'),
    (r'Golpes? Z\b', None, 'use Z-Move'),
    (r'(?i)sombreador', None, 'use shaders'),
    (r'(?<![<\w])stats?\b', None, 'use atributos (stats)'),
    (r'\bLv\.', None, 'use Nv.'),
    (r'Invas(?:ão|ões)', r'(?i)invasi|invade', 'use Raid'),
    (r'Elite Quatro|Elite 4\b', None, 'use Elite dos Quatro'),
    (r'Formas? Origem', None, 'use Forma de Origem'),
    (r'\bFrutas? (?:Aguav|Apicot|Aspear|Belue|Bluk|Charti|Cheri|Chesto|Chilan|Chople|Coba|Colbur|Cornn|Custap|Figy|Ganlon|Grepa|Haban|Hondew|Hopo|Kasib|Kebia|Kee|Kelpsy|Leppa|Liechi|Mago|Micle|Nanab|Nomel|Occa|Oran|Pamtre|Payapa|Pecha|Persim|Petaya|Pinap|Pomeg|Qualot|Rabuta|Rawst|Razz|Rindo|Roseli|Rowap|Spelon|Starf|Tamato|Wacan|Watmel|Wepear|Wiki)\b', None, 'use o nome PT da fruta (translation/FRUTAS.md)'),
    (r'Berçário', r'^(?![\s\S]*Day-?Care)', 'use Creche Pokémon (Day-Care)'),
    (r'\b(?:PV|Pontos de Vida|Ataque Especial|Defesa Especial|Atq\. ?Esp|Def\. ?Esp)\b', None, 'stat em inglês (HP, Special Attack, Special Defense)'),
    (r'\b(?:Entraste|ecrã|utilizador\w*|ficheiro\w*|Repor|Guardar e Sair|registo\w*|[Dd]eletar)\b', None, 'forma de Portugal'),
    (r'\((?:' + TYPES_EN + r')\)|\b[Tt]ipo (?:Tera )?(?:d[oe] |para )?(?:' + TYPES_EN + r')\b|\bpara (?:' + TYPES_EN + r')\.?$', None, 'tipo em inglês'),
]


def check_ns(ns, src, dst, only=None):
    probs = []
    for k, t in dst.items():
        if k not in src:
            probs.append(f'{k}: chave não existe mais na fonte')
            continue
        s = src[k]
        base = s['en'] if s['en'] and not CJK.search(s['en']) else s.get('zh', '')
        if not t.strip() and base.strip():  # vazio de propósito só quando o original também é
            probs.append(f'{k}: tradução vazia')
        if CJK.search(t):
            probs.append(f'{k}: contém chinês')
        a, b = placeholders(base), placeholders(t)
        if a != b:
            probs.append(f'{k}: placeholders {a} != {b}')
        if any(base.count(newline) != t.count(newline) for newline in ('\n', r'\n')):
            probs.append(f'{k}: quebras de linha alteradas')
        if ns in KEEP_STYLE_NS:
            continue
        for rule, exempt, msg in STYLE_RULES:
            m = re.search(rule, t)
            if not m or (exempt and re.search(exempt, base)):
                continue
            if msg in ('ponto duplo', 'espaço duplo', 'palavra repetida') and re.search(rule, base):
                continue
            if True:
                probs.append(f'{k}: {msg}: "{m.group(0)}"')
    return probs


def cmd_validate(a):
    total = 0
    pending = 0
    files = set(os.listdir(os.path.join(TR, 'pt_br')))
    if a.complete:
        files.update(os.listdir(os.path.join(TR, 'source')))
    for f in sorted(files):
        ns = f[:-5]
        if a.ns and ns != a.ns:
            continue
        src, dst, _ = load_ns(ns)
        probs = check_ns(ns, src, dst)
        total += len(probs)
        for pr in probs:
            print(f'[{ns}] {pr}')
        if a.complete:
            missing = sum(1 for k in src if k not in dst and needs_pt(src[k]))
            pending += missing
            if missing:
                print(f'[{ns}] {missing} textos pendentes')
    print('alertas:', total)
    if a.complete:
        print('pendentes:', pending)
    return 1 if pending or (total and a.strict) else 0


def cmd_status(a):
    rows = []
    for f in sorted(os.listdir(os.path.join(TR, 'source'))):
        ns = f[:-5]
        src, dst, _ = load_ns(ns)
        src = {k: v for k, v in src.items() if needs_pt(v) or k in dst}
        w = sum(len((v['en'] or v.get('zh', '')).split()) for v in src.values())
        wd = sum(len((src[k]['en'] or src[k].get('zh', '')).split()) for k in dst if k in src)
        rows.append((ns, len(dst), len(src), wd, w))
    tot = [0, 0, 0, 0]
    for ns, d, s, wd, w in rows:
        print(f'{ns:40s} {d:6d}/{s:<6d} {100*d/max(s,1):5.1f}%  ({wd}/{w} palavras)')
        tot = [tot[0] + d, tot[1] + s, tot[2] + wd, tot[3] + w]
    print(f'{"TOTAL":40s} {tot[0]:6d}/{tot[1]:<6d} {100*tot[0]/max(tot[1],1):5.1f}%  ({tot[2]}/{tot[3]} palavras)')


# ---------------------------------------------------------------- build
PACK_FORMAT = 34  # 1.21 / 1.21.1


def zip_dir(files, out):
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as z:
        for name in sorted(files):
            zi = zipfile.ZipInfo(name, date_time=(2026, 1, 1, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(zi, files[name])


def read_nested(outer, parts, cache):
    """Lê um arquivo dentro de jars aninhados: parts = [jar_interno..., arquivo]."""
    key = (outer,) + tuple(parts[:-1])
    if key not in cache:
        z = zipfile.ZipFile(outer)
        for p in parts[:-1]:
            z = zipfile.ZipFile(io.BytesIO(z.read(p)))
        cache[key] = z
    return cache[key].read(parts[-1])


def restore_trainer_stats(obj, rct, mods, cache):
    """IVs e EVs do RCT original no time do Pokéverie (que zera todos), Pokémon a Pokémon na mesma
    posição. Se o Pokéverie trocou a espécie, só os IVs: os EVs do original eram da outra espécie."""
    if not rct:
        return
    parts = rct['src'].split('!')
    original = json.loads(read_nested(os.path.join(mods, parts[0]), parts[1:], cache).decode('utf-8-sig'))
    for pokemon, base in zip(obj.get('team', []), original.get('team', [])):
        if 'ivs' in base:
            pokemon['ivs'] = base['ivs']
        if 'evs' in base and pokemon.get('species') == base.get('species'):
            pokemon['evs'] = base['evs']


def cmd_build(a):
    meta = jload(os.path.join(TR, 'scope.json'))
    files = {}
    files['pack.mcmeta'] = json.dumps({'pack': {
        'pack_format': PACK_FORMAT,
        'supported_formats': [34, 34],
        'description': '§bPokéverie §fem Português Brasileiro'}}, ensure_ascii=False, indent=2)
    readme = os.path.join(ROOT, 'translation', 'PACK_README.txt')
    if os.path.exists(readme):
        files['LEIA-ME.txt'] = open(readme, encoding='utf-8').read()
    emitted = {}
    language_files = defaultdict(dict)
    for f in sorted(os.listdir(os.path.join(TR, 'pt_br'))):
        ns = f[:-5]
        dst = jload(os.path.join(TR, 'pt_br', f))
        # nomes dos treinadores RCT vão no datapack; textos das estruturas, no complemento
        if ns in ('_rct_trainers', '_structure_texts') or not dst:
            continue
        target = meta.get('lang_namespace', {}).get(ns, ns.lstrip('_') if not ns.startswith('_') else 'pokeverie_ptbr')
        path = f'assets/{target}/lang/pt_br.json'
        for key, value in dst.items():
            if key in emitted:
                old_ns, old_value = emitted[key]
                if old_value != value:
                    raise SystemExit(f'Traduções conflitantes para {key}: {old_ns} e {ns}')
                continue
            emitted[key] = (ns, value)
            language_files[path][key] = value
    # nomes que ficam em inglês mesmo quando o mod traz pt_br (golpes, Pokémon)
    kept = 0
    for f in sorted(os.listdir(os.path.join(TR, 'source'))):
        ns = f[:-5]
        if ns.startswith('_'):
            continue
        target = meta.get('lang_namespace', {}).get(ns, ns)
        for key, item in jload(os.path.join(TR, 'source', f)).items():
            if item.get('keep') and key not in emitted and item['en']:
                emitted[key] = (ns, item['en'])
                language_files[f'assets/{target}/lang/pt_br.json'][key] = item['en']
                kept += 1
    # falas que o Core corta nas vírgulas do chinês: os pedaços de uma frase vão juntos (o
    # complemento reduz o número de partes na mesma proporção)
    if __package__:
        from .build_launcher_addon import dialogue_split_groups, joined_split_texts
    else:
        from build_launcher_addon import dialogue_split_groups, joined_split_texts
    translated = {key: value for key, (_, value) in emitted.items()}
    for key, text in joined_split_texts(translated, dialogue_split_groups(translated)).items():
        for entries in language_files.values():
            if key in entries:
                entries[key] = text
    # O Core procura o texto dos guias do Lost Lore em lost_lore_species.lost_lore.<espécie>,
    # mas o traz em lost_lore_species.<espécie>; repete o texto na chave procurada
    prefix = 'guide.pokeverie.lost_lore_species.'
    for entries in language_files.values():
        for key in [k for k in entries if k.startswith(prefix)]:
            name = key[len(prefix):]
            if name not in ('title', 'summary') and '.' not in name:
                entries.setdefault(f'{prefix}lost_lore.{name}', entries[key])
    for path, entries in language_files.items():
        files[path] = json.dumps(entries, ensure_ascii=False, indent=1)
    resources = os.path.join(TR, 'resources')
    binary = {}
    for base, _, filenames in os.walk(resources):
        for filename in filenames:
            full = os.path.join(base, filename)
            path = os.path.relpath(full, resources).replace(os.sep, '/')
            if path in files or path in binary:
                raise SystemExit(f'Recurso estático conflita com arquivo gerado: {path}')
            if filename.endswith(('.ttf', '.otf', '.png')):
                with open(full, 'rb') as resource:
                    binary[path] = resource.read()
                continue
            with open(full, encoding='utf-8') as resource:
                files[path] = resource.read()
            # manuais do Charta: o mod procura a pasta do idioma atual
            if '/lang/charta_md/en_us/' in path:
                files[path.replace('/en_us/', '/pt_br/')] = files[path]
    out = os.path.join(ROOT, 'overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip')
    zip_dir({**{k: v.encode('utf-8') for k, v in files.items()}, **binary}, out)
    print(f'resource pack: {len(emitted)} textos ({kept} mantidos em inglês) -> {os.path.relpath(out, ROOT)}')

    if a.resource_only:
        return

    # datapack com nomes dos treinadores RCT
    trp = os.path.join(TR, 'pt_br', '_rct_trainers.json')
    if os.path.exists(trp):
        names = jload(trp)
        cat = jload(os.path.join(CACHE, 'catalog.json'))
        dfiles = {'pack.mcmeta': json.dumps({'pack': {'pack_format': 48,
                  'description': 'Pokéverie PT-BR: nomes de treinadores e lojas'}}, ensure_ascii=False, indent=2).encode()}
        mods = os.path.join(CACHE, 'mods')
        cache = {}
        for tid, nm in names.items():
            parts = cat['trainers'][tid]['pokeverie']['src'].split('!')
            data = read_nested(os.path.join(mods, parts[0]), parts[1:], cache)
            obj = json.loads(data.decode('utf-8-sig'), object_pairs_hook=OrderedDict)
            obj['name'] = nm
            restore_trainer_stats(obj, cat['trainers'][tid].get('rct'), mods, cache)
            # quem não tem limite de itens na batalha passa a ter 2 (os outros têm 2 ou 4)
            obj.setdefault('battleRules', {}).setdefault('maxItemUses', 2)
            rel =re.sub(r'^.*?(data/rctmod/trainers/)', r'\1', parts[-1])
            dfiles[rel] = json.dumps(obj, ensure_ascii=False, indent=1).encode('utf-8')
        # conquistas com texto fixo em inglês: a mesma conquista, com chave de tradução no lugar do texto
        advp = os.path.join(TR, 'pt_br', '_advancements.json')
        adv_pt = jload(advp) if os.path.exists(advp) else {}
        nadv = 0
        for rel, info in cat.get('advancements', {}).items():
            fields = [f for f in ('title', 'description') if info.get(f) and advancement_key(rel, f) in adv_pt]
            if not fields:
                continue
            parts = info['src'].split('!')
            outer = (os.path.join(ROOT, 'overrides/global_packs', parts[0][4:]) if parts[0].startswith('OVR:')
                     else os.path.join(mods, parts[0]))
            obj = json.loads(read_nested(outer, parts[1:], cache).decode('utf-8-sig'),
                             object_pairs_hook=OrderedDict)
            for field in fields:
                obj['display'][field] = OrderedDict(translate=advancement_key(rel, field), fallback=info[field])
            dfiles[rel] = json.dumps(obj, ensure_ascii=False, indent=1).encode('utf-8')
            nadv += 1
        # arquivos de dados fixos (lojas etc.) em translation/datapack/
        static = os.path.join(TR, 'datapack')
        nstatic = 0
        for base, _, fs in os.walk(static):
            for fn in fs:
                full = os.path.join(base, fn)
                dfiles[os.path.relpath(full, static).replace(os.sep, '/')] = open(full, 'rb').read()
                nstatic += 1
        out2 = os.path.join(ROOT, 'overrides/pokeverie-ptbr/Pokeverie-PTBR-Dados.zip')
        old = os.path.join(ROOT, 'overrides/pokeverie-ptbr/Pokeverie-PTBR-Treinadores.zip')
        if os.path.exists(old):
            os.remove(old)
        zip_dir(dfiles, out2)
        print(f'datapack: {len(names)} treinadores + {nadv} conquistas + {nstatic} arquivos fixos'
              f' -> {os.path.relpath(out2, ROOT)}')


# Estes pacotes já carregam de global_packs (inclusive a correção do MissingMon que vem no modpack); no
# manifest, o Prism pediria um segundo download de cada um e o poria em mods/.
BUNDLED_PACKS = {
    6141005: 'both/cobble_cats.zip',
    7050635: 'both/Poké Costume 3.1.1 [Overtime!].zip',
    7253016: 'both/PathToLegends-1.1.1-release.zip',
    7561731: 'both/MissingMon_v3.6.1 [Floral Awakening ]-fix.zip',
    7609364: 'both/CobblemonMoreCosmetics Release v1.1.1-1.21.x.zip',
    7714806: 'datapacks/BotanyPots - Cobblemon Integrations.zip',
    8451198: 'resourcepacks/Aeos Dunkers Resourcepack 1.7.zip',
    8518503: 'both/cobblemon_letsgo_partners 1.1.zip',
    8520550: 'datapacks/GenerousDrops-LegendaryMonuments.zip',
    9503863: 'both/CCCwLegends1.8.4.zip',
    9876293: 'both/Cobblemon-Biome-Expanded-Spawns-6.4.3.zip',
}


# Duas variantes do ZIP de instalação (perfil_leve.py monta a Lite a partir da DH):
# - DH: Distant Horizons ligado, 10 GB, ZGC geracional (pausas curtas do coletor de memória);
# - Lite: Distant Horizons desativado na lista de mods, 4 GB, G1 mirando pausas de até 50 ms,
#   configs e opções mais leves.
# UseStringDeduplication junta textos repetidos na memória. TrimNativeHeapInterval devolve ao sistema,
# a cada 5 s, a memória nativa livre (só no Linux; nos outros sistemas o Java ignora com um aviso).
# O Prism, ao importar um ZIP do CurseForge, usa como configurações da instância nova o instance.cfg
# que estiver na raiz do ZIP (o app do CurseForge ignora o arquivo); a memória máxima também vem do
# recommendedRam do manifest.json.
DH_MEMORY_MB = 10240
LITE_MEMORY_MB = 4096
JVM_ARGS_DH = '-XX:+UseZGC -XX:+ZGenerational -XX:+UseStringDeduplication -XX:TrimNativeHeapInterval=5000'
JVM_ARGS_LITE = '-XX:+UseG1GC -XX:MaxGCPauseMillis=50 -XX:+UseStringDeduplication -XX:TrimNativeHeapInterval=5000'


def prism_instance_cfg(memory_mb, jvm_args):
    return (f'[General]\nOverrideMemory=true\nMinMemAlloc={memory_mb}\nMaxMemAlloc={memory_mb}\n'
            f'OverrideJavaArgs=true\nJvmArgs={jvm_args}\n')


PRISM_INSTANCE_CFG = prism_instance_cfg(DH_MEMORY_MB, JVM_ARGS_DH)
PRISM_INSTANCE_CFG_LITE = prism_instance_cfg(LITE_MEMORY_MB, JVM_ARGS_LITE)


def zip_name(variant):
    """Nome do ZIP de instalação: variant é 'DH' ou 'Lite'."""
    return f'Pokeverie-PTBR-{PACK_VERSION}-{variant}.zip'


def export_manifest(root):
    """manifest.json do ZIP de instalação: sem os packs que já vão em global_packs."""
    man = jload(os.path.join(root, 'manifest.json'))
    global_packs = Path(root) / 'overrides/global_packs'
    man['files'] = [file for file in man['files']
                    if file['fileID'] not in BUNDLED_PACKS
                    or not (global_packs / BUNDLED_PACKS[file['fileID']]).is_file()]
    man['name'] = 'Pokéverie PT-BR'
    man['version'] = f'{PACK_VERSION}-ptbr'
    man['minecraft']['recommendedRam'] = DH_MEMORY_MB
    return man


def cmd_export(a):
    """Gera os ZIPs de instalação DH e Lite (perfil_leve.py), com os dois complementos carregados pelo NeoForge."""
    if __package__:
        from .build_launcher_addon import ADDON_NAME, AJUSTES_NAME, NEOFORGE, build_ajustes_files, build_files
    else:
        from build_launcher_addon import ADDON_NAME, AJUSTES_NAME, NEOFORGE, build_ajustes_files, build_files

    man = jload(os.path.join(ROOT, 'manifest.json'))
    if not any(loader['id'] == f'neoforge-{NEOFORGE}' for loader in man['minecraft']['modLoaders']):
        raise SystemExit('Atualize o complemento PT-BR para o NeoForge do manifest.json.')
    root = Path(ROOT)
    pointers = [f.relative_to(root).as_posix() for f in (root / 'overrides').rglob('*')
                if f.is_file() and f.open('rb').read(43) == b'version https://git-lfs.github.com/spec/v1\n']
    if pointers:
        raise SystemExit('Arquivos do Git LFS sem conteúdo: ' + ', '.join(pointers)
                         + '. Rode `git lfs pull` antes do export.')
    if a.packs_versionados:
        # usa o resource pack e o pacote de dados já versionados (sem baixar os mods)
        missing = [p for p in ('overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip',
                               'overrides/pokeverie-ptbr/Pokeverie-PTBR-Dados.zip') if not (root / p).is_file()]
        if missing:
            raise SystemExit('Faltam os packs versionados: ' + ', '.join(missing))
    else:
        cmd_build(a)
    cache = Path(CACHE) / 'import-and-play'
    data_pack = root / 'overrides/pokeverie-ptbr/Pokeverie-PTBR-Dados.zip'
    addons = {ADDON_NAME: build_files(root, cache, data_pack),
              AJUSTES_NAME: build_ajustes_files(root, cache)}
    man = export_manifest(root)
    out = root / 'dist' / zip_name('DH')
    out.parent.mkdir(exist_ok=True)
    with TemporaryDirectory(dir=out.parent) as temporary:
        for name, files in addons.items():
            zip_dir(files, Path(temporary) / name)
        pending = Path(temporary) / out.name
        with zipfile.ZipFile(pending, 'w', zipfile.ZIP_DEFLATED) as z:
            z.writestr('manifest.json', json.dumps(man, ensure_ascii=False, indent=2))
            if (root / 'modlist.html').is_file():
                z.write(root / 'modlist.html', 'modlist.html')
            # Depois do manifest.json: o Prism reconhece o ZIP pelo primeiro dos dois que encontrar
            z.writestr('instance.cfg', PRISM_INSTANCE_CFG)
            for full in sorted((root / 'overrides').rglob('*')):
                if full.is_file() and full != data_pack:
                    z.write(full, full.relative_to(root).as_posix())
            for name in addons:
                z.write(Path(temporary) / name, f'overrides/mods/{name}')
        pending.replace(out)
    print(f'modpack: {os.path.relpath(out, ROOT)} ({os.path.getsize(out) // 1048576} MB)')
    if __package__:
        from .perfil_leve import make_lite
    else:
        from perfil_leve import make_lite
    lite = out.with_name(zip_name('Lite'))
    make_lite(out, lite)
    print(f'modpack: {os.path.relpath(lite, ROOT)} ({os.path.getsize(lite) // 1048576} MB)')


def main():
    ap = argparse.ArgumentParser()
    sp = ap.add_subparsers(dest='cmd', required=True)
    sp.add_parser('fetch')
    sp.add_parser('catalog')
    sp.add_parser('sources')
    sp.add_parser('status')
    p = sp.add_parser('next'); p.add_argument('ns'); p.add_argument('-n', type=int, default=200)
    p.add_argument('--prefix'); p.add_argument('--zh', action='store_true'); p.add_argument('-q', '--quiet', action='store_true')
    p = sp.add_parser('apply'); p.add_argument('ns'); p.add_argument('file')
    p = sp.add_parser('validate'); p.add_argument('ns', nargs='?'); p.add_argument('--strict', action='store_true')
    p.add_argument('--complete', action='store_true', help='falha se houver chaves sem tradução')
    p = sp.add_parser('build')
    p.add_argument('--resource-only', action='store_true',
                   help='gera só o resource pack com as traduções locais, sem cache de mods')
    p = sp.add_parser('export')
    p.add_argument('--packs-versionados', action='store_true',
                   help='não reconstrói os packs; usa os do repositório (dispensa o cache de mods)')
    p.set_defaults(resource_only=False)
    a = ap.parse_args()
    sys.exit(globals()['cmd_' + a.cmd](a) or 0)


if __name__ == '__main__':
    main()
