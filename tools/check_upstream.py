#!/usr/bin/env python3
"""Avisa quando sai versão nova do Pokéverie no CurseForge.

Compara o arquivo mais novo do modpack com a base do manifest.json e, se for
mais novo, abre uma issue no repositório (uma por versão: não repete a de uma
versão que já tem issue, aberta ou fechada). Usado pelo workflow
.github/workflows/upstream.yml; também roda à mão com --dry-run.
"""
import argparse, html, json, os, re, subprocess, sys

PROJECT = 1845315
PAGE = 'https://www.curseforge.com/minecraft/modpacks/pokeverie-immersive-cobblemon-rpg'
API = f'https://www.curseforge.com/api/v1/mods/{PROJECT}/files'
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def get(url):
    r = subprocess.run(['curl', '-sS', '-f', '-m', '60', '--retry', '3', url], capture_output=True, text=True)
    if r.returncode != 0:
        sys.exit(f'Falha ao ler {url}: {r.stderr.strip()} (o CurseForge pode estar bloqueando o acesso automático)')
    return json.loads(r.stdout)


def version(text):
    m = re.search(r'(\d+(?:\.\d+)+)', text or '')
    return tuple(int(p) for p in m.group(1).split('.')) if m else None


def changelog(file_id):
    try:
        body = get(f'{API}/{file_id}/change-log').get('changelogBody') or ''
    except SystemExit:
        return ''
    body = re.sub(r'<a [^>]*href="([^"]+)"[^>]*>.*?</a>', r'\1', body)
    body = re.sub(r'</p>|<br\s*/?>|</li>', '\n', body)
    body = html.unescape(re.sub(r'<[^>]+>', '', body))
    lines = [l.strip() for l in body.splitlines() if l.strip()]
    return '\n'.join(lines)[:6000]


def gh(*args):
    r = subprocess.run(['gh', 'api', *args], capture_output=True, text=True)
    if r.returncode != 0:
        sys.exit(f'gh api {args[0]}: {r.stderr.strip()}')
    return r.stdout


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--dry-run', action='store_true', help='só mostra, não abre issue')
    a = ap.parse_args()

    base_text = json.load(open(os.path.join(ROOT, 'manifest.json'), encoding='utf-8'))['version']
    base = version(base_text)
    files = get(f'{API}?pageIndex=0&pageSize=20&sort=dateCreated&sortDescending=true')['data']
    files = [f for f in files if version(f.get('fileName')) and f.get('releaseType') in (1, 2)]
    if not files:
        sys.exit('Nenhum arquivo do modpack encontrado no CurseForge')
    latest = max(files, key=lambda f: version(f['fileName']))
    new_text = '.'.join(map(str, version(latest['fileName'])))
    print(f'Base do PT-BR: {base_text}; mais nova no CurseForge: {new_text} ({latest["displayName"]})')
    if version(latest['fileName']) <= base:
        print('Nada novo.')
        return

    title = f'Pokéverie {new_text} disponível (base atual: {base_text})'
    newer = sorted((f for f in files if version(f['fileName']) > base), key=lambda f: version(f['fileName']))
    notes = changelog(latest['id'])
    body = [
        f'Saiu **{latest["displayName"]}** no CurseForge ({latest["dateCreated"][:10]}). '
        f'A tradução está na base **{base_text}**.',
        '',
        'Versões novas desde a base: ' + ', '.join(f'[{f["displayName"]}]({PAGE}/files/{f["id"]})' for f in newer),
        '',
    ]
    if notes:
        body += ['Changelog do autor (o do arquivo mais novo costuma trazer as versões anteriores):', '', '```', notes, '```', '']
    body += [
        f'Para atualizar, peça ao Claude: "atualize a base do Pokéverie para a {new_text}". '
        'Feche esta issue quando a base for atualizada.',
        '',
        '_Aberta automaticamente pelo workflow "Verificar versão nova do Pokéverie"._',
    ]
    body = '\n'.join(body)
    if a.dry_run:
        print(f'--- issue: {title}\n{body}')
        return

    repo = os.environ['GITHUB_REPOSITORY']
    for page in range(1, 11):
        issues = json.loads(gh(f'repos/{repo}/issues?state=all&per_page=100&page={page}'))
        if any(i['title'].startswith(f'Pokéverie {new_text} disponível') for i in issues):
            print('Já existe issue para esta versão.')
            return
        if len(issues) < 100:
            break
    out = json.loads(gh(f'repos/{repo}/issues', '-f', f'title={title}', '-f', f'body={body}'))
    print(f'Issue aberta: {out["html_url"]}')


if __name__ == '__main__':
    main()
