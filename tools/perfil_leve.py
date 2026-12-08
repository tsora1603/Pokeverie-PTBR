"""Monta o ZIP Lite (PCs com 8 GB de RAM) a partir do ZIP DH da mesma versão.

Mudanças em relação ao ZIP DH:
- manifest.json: o Distant Horizons vira opcional (o Prism pergunta na importação; desmarcado, entra
  desativado na lista de mods) e a memória recomendada cai para 4 GB;
- instance.cfg: 4 GB de mínimo e máximo e o coletor G1 (ptbr.PRISM_INSTANCE_CFG_LITE);
- options.txt: distância 6, simulação 5, mistura de biomas 1, mipmap 2, sem sombras de entidades;
- configs mais leves (shader, Distant Horizons, luz dinâmica, desfoque do Modern UI, Pokémon por
  chunk, regiões do mapa-múndi) e o aviso que o complemento de ajustes usa (PerfilLeve.java): na
  primeira abertura ele reaplica as opções de vídeo e desativa o Distant Horizons, caso ainda esteja
  ligado (no app do CurseForge, por exemplo); enquanto o aviso existir, o mapa-múndi da Xaero é
  redesenhado num ritmo menor (XaeroMapWriting.java).

Uso: python3 tools/perfil_leve.py <ZIP DH> <ZIP Lite>
"""
import json
import re
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import ptbr  # noqa: E402

DISTANT_HORIZONS = 508933  # projectID no CurseForge

AVISO = """Versão Lite do Pokéverie PT-BR (PCs com 8 GB de RAM).

Este arquivo pede ao complemento de ajustes que, na próxima abertura do jogo, mude:
- distância de renderização para 6;
- distância de simulação para 5;
- mistura de biomas para 1;
- níveis de mipmap para 2;
- sombras de entidades para desligadas;
- o Distant Horizons para desativado na lista de mods, se estiver ligado (o jar vira .jar.disabled;
  vale a partir da abertura seguinte). Para religar, marque o mod de novo na lista de mods do Prism
  e ligue a renderização no botão do DH em Configurações de vídeo.
Depois disso ele vira perfil-leve-aplicado.txt. Para aplicar de novo, renomeie-o de volta para
perfil-leve.txt.

As configs da versão Lite desligam os shaders, o Distant Horizons, a luz dinâmica (LambDynamicLights)
e o desfoque de fundo das telas (Modern UI), e baixam os Pokémon por chunk de 1.05 para 1.0 (vale
para quem hospeda). Os shaders voltam em Configurações de vídeo. O mapa-múndi da Xaero guarda até
120 regiões na memória, em vez de 300, e, enquanto este aviso (ou o perfil-leve-aplicado.txt)
existir, redesenha o mapa ao redor do jogador num ritmo menor.
"""

OPTIONS = {
    'renderDistance': '6',
    'simulationDistance': '5',
    'biomeBlendRadius': '1',
    'mipmapLevels': '2',
    'entityShadows': 'false',
}


def replace_once(text, pattern, new, name):
    result, count = re.subn(pattern, new, text, count=1, flags=re.M)
    if count != 1:
        sys.exit(f'versão Lite: não achei {pattern!r} em {name}')
    return result


def files(read):
    """Arquivos de overrides/ que mudam na Lite; read(caminho) lê o arquivo do ZIP DH."""
    iris = read('config/iris.properties')
    yield 'config/iris.properties', replace_once(iris, r'^enableShaders=true$', 'enableShaders=false', 'iris.properties')
    dh = read('config/DistantHorizons.toml')
    yield 'config/DistantHorizons.toml', replace_once(dh, r'^(?=\[client\.)', '[client]\n\tquickEnableRendering = false\n\n', 'DistantHorizons.toml')
    lambd = read('config/lambdynlights.toml')
    yield 'config/lambdynlights.toml', replace_once(lambd, r'^mode = "[a-z]+"$', 'mode = "off"', 'lambdynlights.toml')
    modern = read('config/ModernUI/client.toml')
    yield 'config/ModernUI/client.toml', replace_once(modern, r'^(\s*)blurEffect = true$', r'\1blurEffect = false', 'ModernUI/client.toml')
    main = read('config/cobblemon/main.json')
    if json.loads(main).get('pokemonPerChunk') is None:
        sys.exit('versão Lite: cobblemon/main.json sem pokemonPerChunk')
    yield 'config/cobblemon/main.json', replace_once(main, r'("pokemonPerChunk": )[0-9.]+', r'\g<1>1.0', 'cobblemon/main.json')
    xaero = read('config/xaero/world-map/client.cfg')
    yield 'config/xaero/world-map/client.cfg', replace_once(xaero, r'^max_loaded_regions = [0-9]+$', 'max_loaded_regions = 120', 'xaero/world-map/client.cfg')
    options = read('options.txt')
    for key, value in OPTIONS.items():
        options = replace_once(options, rf'^{key}:.*$', f'{key}:{value}', 'options.txt')
    yield 'options.txt', options
    yield 'config/pokeverie_ajustes/perfil-leve.txt', AVISO


def lite_manifest(manifest):
    man = json.loads(manifest)
    dh = [f for f in man['files'] if f['projectID'] == DISTANT_HORIZONS]
    if len(dh) != 1:
        sys.exit('versão Lite: o Distant Horizons não está no manifest.json')
    dh[0]['required'] = False
    man['minecraft']['recommendedRam'] = ptbr.LITE_MEMORY_MB
    return json.dumps(man, ensure_ascii=False, indent=2)


def make_lite(dh_zip, lite_zip):
    with zipfile.ZipFile(dh_zip) as src:
        names = set(src.namelist())
        if src.read('instance.cfg').decode('utf-8') != ptbr.PRISM_INSTANCE_CFG:
            sys.exit(f'versão Lite: {dh_zip} não tem o instance.cfg da versão DH')

        def read(rel):
            return src.read(f'overrides/{rel}').decode('utf-8')

        overlay = {f'overrides/{rel}': text.encode('utf-8') for rel, text in files(read)}
        overlay['manifest.json'] = lite_manifest(src.read('manifest.json')).encode('utf-8')
        overlay['instance.cfg'] = ptbr.PRISM_INSTANCE_CFG_LITE.encode('utf-8')
        with zipfile.ZipFile(lite_zip, 'w', zipfile.ZIP_DEFLATED) as out:
            # Mesma ordem do ZIP DH (manifest.json antes do instance.cfg, para o Prism)
            for info in src.infolist():
                if info.filename in overlay:
                    out.writestr(info, overlay.pop(info.filename))
                else:
                    with src.open(info) as data, out.open(info, 'w') as dst:
                        while chunk := data.read(1 << 20):
                            dst.write(chunk)
            for name, data in sorted(overlay.items()):
                if name in names:
                    continue
                info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
                info.compress_type = zipfile.ZIP_DEFLATED
                out.writestr(info, data)
    print(f'{lite_zip}: versão Lite')


if __name__ == '__main__':
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    make_lite(sys.argv[1], sys.argv[2])
