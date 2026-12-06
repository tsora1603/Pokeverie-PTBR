#!/usr/bin/env python3
"""Gera as fontes Mojangles a partir da fonte padrão do Minecraft.

O Modern UI só desenha fontes TrueType/OpenType com o próprio motor. Este script converte os
glifos em bitmap do jogo (ascii.png, accented.png e nonlatin_european.png, conforme
assets/minecraft/font/include/default.json) em contornos vetoriais: cada pixel vira
um quadrado, e os quadrados vizinhos são unidos num contorno só. Larguras e avanços
seguem a regra do Minecraft: largura até a última coluna com pixel, mais 1 de espaço.

Saem duas fontes em overrides/resourcepacks/, pasta que o Modern UI registra sozinho:
- Mojangles.ttf: pixel de 1 unidade da interface, como o texto normal do jogo. É a
  escolhida em "Fonte" (config/ModernUI/client.toml).
- MojanglesUniform.ttf (família "Mojangles Uniform"): pixel de 0,75. O Cobblemon e alguns addons desenham títulos com a
  fonte minecraft:uniform, dimensionados para a Unifont, que tem letras menores; o
  complemento (UniformFontMixin) faz o Modern UI usar esta versão nessa fonte.

Uso: python3 tools/build_mojangles.py [client-1.21.1.jar]
Sem argumento, baixa o client.jar da 1.21.1 dos servidores da Mojang.
Requer fonttools e pillow (pip install fonttools pillow).
"""
import io
import json
import sys
import urllib.request
import zipfile
from pathlib import Path

from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = ROOT / 'overrides' / 'resourcepacks'
MC_VERSION = '1.21.1'
# (família, unidades por pixel da fonte); o em tem 1024 unidades nas duas.
VARIANTS = (('Mojangles', 128), ('Mojangles Uniform', 96))

# No tamanho 8 do jogo, o em de 1024 unidades vale 8 unidades da interface.
UPM = 1024
BASELINE = 7  # ascent padrão dos bitmaps de 8 px


def client_jar(arg):
    if arg:
        return zipfile.ZipFile(arg)
    manifest = json.load(urllib.request.urlopen(
        'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'))
    url = next(v['url'] for v in manifest['versions'] if v['id'] == MC_VERSION)
    client = json.load(urllib.request.urlopen(url))['downloads']['client']['url']
    return zipfile.ZipFile(io.BytesIO(urllib.request.urlopen(client).read()))


def trace(pixels):
    """Contornos (sentido horário, y para cima) da união dos pixels (x, y)."""
    edges = {}
    for x, y in pixels:
        square = [(x, y), (x, y + 1), (x + 1, y + 1), (x + 1, y)]
        for a, b in zip(square, square[1:] + square[:1]):
            if (b, a) in edges:
                del edges[(b, a)]
            else:
                edges[(a, b)] = True
    outgoing = {}
    for a, b in edges:
        outgoing.setdefault(a, []).append(b)
    contours = []
    while outgoing:
        start = next(iter(outgoing))
        contour, point, prev = [start], start, None
        while True:
            options = outgoing[point]
            if len(options) > 1 and prev is not None:
                # Pixels que se tocam só pela quina: vira à direita para fechar contornos separados.
                dx, dy = point[0] - prev[0], point[1] - prev[1]
                right = (point[0] + dy, point[1] - dx)
                nxt = right if right in options else options[0]
            else:
                nxt = options[0]
            options.remove(nxt)
            if not options:
                del outgoing[point]
            prev, point = point, nxt
            if point == start:
                break
            contour.append(point)
        simplified = [p for i, p in enumerate(contour)
                      if not collinear(contour[i - 1], p, contour[(i + 1) % len(contour)])]
        contours.append(simplified)
    return contours


def collinear(a, b, c):
    return (b[0] - a[0]) * (c[1] - b[1]) == (b[1] - a[1]) * (c[0] - b[0])


def main():
    jar = client_jar(sys.argv[1] if len(sys.argv) > 1 else None)
    providers = json.loads(jar.read('assets/minecraft/font/include/default.json'))['providers']

    glyphs = {}  # caractere -> (contornos em pixels, avanço em pixels)
    for provider in providers:
        if provider['type'] != 'bitmap':
            continue
        namespace, path = provider['file'].split(':')
        image = Image.open(io.BytesIO(jar.read(f'assets/{namespace}/textures/{path}'))).convert('RGBA')
        rows = provider['chars']
        cell_w = image.width // len(rows[0])
        cell_h = image.height // len(rows)
        height = provider.get('height', 8)
        ascent = provider['ascent']
        if height != cell_h:
            raise SystemExit(f'{path}: escala {height}/{cell_h} não suportada')
        for row, chars in enumerate(rows):
            for col, char in enumerate(chars):
                if char in ('\0', ' ') or char in glyphs:
                    continue  # o primeiro provedor com o caractere vence, como no jogo
                pixels, width = set(), 0
                for py in range(cell_h):
                    for px in range(cell_w):
                        if image.getpixel((col * cell_w + px, row * cell_h + py))[3]:
                            # y para cima, com a linha de base em BASELINE pixels do topo do bitmap padrão
                            pixels.add((px, ascent - 1 - py))
                            width = max(width, px + 1)
                glyphs[char] = (trace(pixels), width + 1)

    for family, px in VARIANTS:
        out = OUT_DIR / f'{family.replace(" ", "")}.ttf'
        save_font(glyphs, family, px, out)
        print(f'{out.relative_to(ROOT)}: {len(glyphs)} glifos')


def save_font(glyphs, family, PX, out):
    order = ['.notdef', 'space', 'zwnj'] + [f'uni{ord(c):04X}' for c in sorted(glyphs)]
    cmap = {0x20: 'space', 0x200C: 'zwnj'}
    outlines, metrics = {}, {}

    empty = TTGlyphPen(None).glyph()
    pen = TTGlyphPen(None)
    for x0, y0, x1, y1 in ((0, 0, 5, 8), (1, 1, 4, 7)):
        pts = [(x0, y0), (x0, y1), (x1, y1), (x1, y0)]
        if x0:
            pts.reverse()
        pen.moveTo((pts[0][0] * PX, pts[0][1] * PX))
        for p in pts[1:]:
            pen.lineTo((p[0] * PX, p[1] * PX))
        pen.closePath()
    outlines['.notdef'], metrics['.notdef'] = pen.glyph(), (6 * PX, 0)
    outlines['space'], metrics['space'] = empty, (4 * PX, 0)
    outlines['zwnj'], metrics['zwnj'] = TTGlyphPen(None).glyph(), (0, 0)

    for char, (contours, advance) in glyphs.items():
        name = f'uni{ord(char):04X}'
        pen = TTGlyphPen(None)
        for contour in contours:
            pen.moveTo((contour[0][0] * PX, contour[0][1] * PX))
            for x, y in contour[1:]:
                pen.lineTo((x * PX, y * PX))
            pen.closePath()
        outlines[name] = pen.glyph()
        xs = [x for c in contours for x, _ in c]
        metrics[name] = (advance * PX, min(xs) * PX if xs else 0)
        cmap[ord(char)] = name

    fb = FontBuilder(UPM, isTTF=True)
    fb.setupGlyphOrder(order)
    fb.setupCharacterMap(cmap)
    fb.setupGlyf(outlines)
    fb.setupHorizontalMetrics(metrics)
    fb.setupHorizontalHeader(ascent=BASELINE * PX, descent=-PX, lineGap=PX)
    fb.setupOS2(sTypoAscender=BASELINE * PX, sTypoDescender=-PX, sTypoLineGap=PX,
                usWinAscent=10 * PX, usWinDescent=3 * PX,
                sxHeight=5 * PX, sCapHeight=BASELINE * PX, fsSelection=0x40, achVendID='PVBR')
    fb.setupNameTable({
        'familyName': family,
        'styleName': 'Regular',
        'uniqueFontIdentifier': f'{family}-Regular (Pokeverie PT-BR)',
        'fullName': family,
        'psName': f'{family.replace(" ", "")}-Regular',
        'version': f'Version 1.0 (Minecraft {MC_VERSION})',
    })
    fb.setupPost()
    fb.setupHead(unitsPerEm=UPM)
    out.parent.mkdir(parents=True, exist_ok=True)
    fb.save(str(out))


if __name__ == '__main__':
    main()
