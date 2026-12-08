"""Monta o Perfil-Leve-8GB.zip, anexo opcional da release para PCs com 8 GB de RAM.

Traz cópias das configs do pacote com ajustes mais leves e o aviso que o complemento de ajustes
usa para aplicar as opções de vídeo na abertura seguinte (PerfilLeve.java).

Uso: python3 tools/perfil_leve.py <saída.zip>
"""
import json
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONFIG = ROOT / 'overrides/config'

AVISO = """Perfil leve do Pokéverie PT-BR (PCs com 8 GB de RAM).

Este arquivo pede ao complemento de ajustes que, na próxima abertura do jogo, mude:
- distância de renderização para 6;
- distância de simulação para 5;
- mistura de biomas para 1;
- níveis de mipmap para 2;
- sombras de entidades para desligadas;
- o Distant Horizons para desativado na lista de mods (o jar vira .jar.disabled; vale a partir
  da abertura seguinte). Para religar, marque o mod de novo na lista de mods do Prism
  e ligue a renderização no botão do DH em Configurações de vídeo.
Depois disso ele vira perfil-leve-aplicado.txt. Para aplicar de novo, extraia o ZIP outra vez.

As configs que vieram junto desligam os shaders, o Distant Horizons, a luz dinâmica
(LambDynamicLights) e o desfoque de fundo das telas (Modern UI), e baixam os Pokémon por chunk
de 1.05 para 1.0 (vale para quem hospeda). Os shaders voltam em Configurações de vídeo.
O mapa-múndi da Xaero guarda até 120 regiões na memória, em vez de 300, e, enquanto este aviso
(ou o perfil-leve-aplicado.txt) existir, redesenha o mapa ao redor do jogador num ritmo menor.
"""


def replace_once(text, pattern, new, name):
    result, count = re.subn(pattern, new, text, count=1, flags=re.M)
    if count != 1:
        sys.exit(f'perfil leve: não achei {pattern!r} em {name}')
    return result


def files():
    iris = (CONFIG / 'iris.properties').read_text(encoding='utf-8')
    yield 'config/iris.properties', replace_once(iris, r'^enableShaders=true$', 'enableShaders=false', 'iris.properties')
    dh = (CONFIG / 'DistantHorizons.toml').read_text(encoding='utf-8')
    yield 'config/DistantHorizons.toml', replace_once(dh, r'^(?=\[client\.)', '[client]\n\tquickEnableRendering = false\n\n', 'DistantHorizons.toml')
    lambd = (CONFIG / 'lambdynlights.toml').read_text(encoding='utf-8')
    yield 'config/lambdynlights.toml', replace_once(lambd, r'^mode = "[a-z]+"$', 'mode = "off"', 'lambdynlights.toml')
    modern = (CONFIG / 'ModernUI/client.toml').read_text(encoding='utf-8')
    yield 'config/ModernUI/client.toml', replace_once(modern, r'^(\s*)blurEffect = true$', r'\1blurEffect = false', 'ModernUI/client.toml')
    main = (CONFIG / 'cobblemon/main.json').read_text(encoding='utf-8')
    if json.loads(main).get('pokemonPerChunk') is None:
        sys.exit('perfil leve: cobblemon/main.json sem pokemonPerChunk')
    yield 'config/cobblemon/main.json', replace_once(main, r'("pokemonPerChunk": )[0-9.]+', r'\g<1>1.0', 'cobblemon/main.json')
    xaero = (CONFIG / 'xaero/world-map/client.cfg').read_text(encoding='utf-8')
    yield 'config/xaero/world-map/client.cfg', replace_once(xaero, r'^max_loaded_regions = [0-9]+$', 'max_loaded_regions = 120', 'xaero/world-map/client.cfg')
    yield 'config/pokeverie_ajustes/perfil-leve.txt', AVISO


def main(out):
    with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as archive:
        for name, text in files():
            info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            archive.writestr(info, text.encode('utf-8'))
    print(f'{out}: perfil leve')


if __name__ == '__main__':
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
