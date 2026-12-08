# Contribuir com o Pokéverie PT-BR

O que o pack traz e como instalar estão no [README](README.md). Aqui fica o lado de dentro: onde está cada parte, como traduzir e como publicar.

Os scripts usam Python 3; compilar os complementos (`export` ou release completa) precisa de Java 21.

## Onde fica cada parte

| Parte | Arquivo | O que leva |
|---|---|---|
| Resource pack de tradução | `overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip` | Textos dos mods, guias do Charta, livros do Patchouli, nomes das formas na Pokédex, gritos dos visuais do Ultimate Unleashed |
| Complemento de tradução | `mods/pokeverie-ptbr-<versão>.jar` (código em `launcher-addon/`) | Textos fixos no código dos mods e rótulos que precisam de mais espaço em português |
| Complemento de ajustes | `mods/pokeverie-ajustes-<versão>.jar` (código em `ajustes-addon/`) | Sprites, batalha, quadro de missões, correções de interface, treinadores das vilas, sincronização de nível nas batalhas do RCT e modelos de Hisui; vale em qualquer idioma |
| Fontes | `overrides/resourcepacks/` | Mojangles e Mojangles Uniform |
| Opções e configs | `overrides/options.txt` e `overrides/config/` | Idioma, ordem dos packs, Modern UI, HUD, minimapa, cursor, batalha, Torre de Batalha, lojas do minigame, frequência dos treinadores |

## Comandos

| Comando | O que faz |
|---|---|
| `python3 tools/ptbr.py fetch` | Baixa os mods do manifest para `.cache/` |
| `python3 tools/ptbr.py catalog` | Lê os arquivos de idioma de todos os mods |
| `python3 tools/ptbr.py sources` | Gera `translation/source/*.json` conforme `translation/scope.json` |
| `python3 tools/ptbr.py status` | Mostra a cobertura por mod |
| `python3 tools/ptbr.py next <ns> -n 200` / `apply <ns> lote.tsv` | Separa um lote para traduzir / aplica o lote e valida |
| `python3 tools/apply_fixes.py correcoes.json` | Aplica correções pontuais no formato `{"<ns>": {"<chave>": "<texto>"}}` |
| `python3 tools/ptbr.py validate --strict --complete` | Confere cobertura, placeholders (`%s`, `§`, `{...}`, `\n`) e as regras do glossário |
| `python3 tools/ptbr.py build --resource-only` | Gera o resource pack sem baixar os mods |
| `python3 tools/ptbr.py build` / `export` | Gera também o datapack dos treinadores / o ZIP de instalação em `dist/` (precisam de `fetch` e `catalog`; o `export` usa Java 21 para compilar o complemento) |
| `python3 tools/gen_rct.py` | Regenera os nomes dos treinadores RCT |
| `python3 tools/build_mojangles.py` | Regenera as fontes Mojangles a partir do client.jar do Minecraft |
| `python3 tools/zhlookup.py 小瑶` | Procura um termo chinês no catálogo e mostra o equivalente em inglês |

## Arquivos da tradução

| Arquivo | O que guarda |
|---|---|
| `translation/pt_br/<ns>.json` | As traduções (chave → texto); prevalecem sobre o pt_br do próprio mod |
| `translation/source/<ns>.json` | Fonte gerada pelo `sources` (`en`, `zh`, `mod`, `keep`); não edite à mão |
| `translation/pt_br/_<nome>.json` e `translation/source/_<nome>.json` | Textos sem arquivo de idioma no mod (nomes de NPCs, contatos do MineChat, formas da Pokédex…), escritos à mão; vão para o complemento ou, com `lang_namespace` no `scope.json`, para o idioma do mod |
| `translation/scope.json` | Mods e chaves dentro e fora do escopo, e chaves que ficam em inglês |
| `translation/GLOSSARY.md` | Termos e regras de estilo |
| `translation/configs.json` | Textos de configs, aplicados por `tools/apply_configs.py` em `overrides/config/` |
| `translation/resources/` | Arquivos copiados como estão para o resource pack (Patchouli, Charta, créditos, `sounds.json` do Cobblemon) |
| `translation/PACK_README.txt` | O `LEIA-ME.txt` que vai dentro do resource pack |

Quando dois mods compartilham uma chave, mantenha o mesmo texto nos dois arquivos; o build grava uma única entrada.

## Publicar uma versão

1. Suba `PACK_VERSION` em `tools/ptbr.py`, escreva `releases/<versão>.md`, rode `build --resource-only` e envie para a `main`. Se um complemento mudou depois da última release, suba também a versão dele em `tools/build_launcher_addon.py` (`ADDON_VERSION` ou `AJUSTES_VERSION`) e no `neoforge.mods.toml` correspondente. Deixe o `default` de `base` em `.github/workflows/release.yml` na tag da última release.
2. Em **Actions → Publicar release**, informe a tag da release anterior.
   - Modo normal: parte do ZIP da release anterior e troca só o `manifest.json` (mods novos podem entrar), o resource pack e as configs de `translation/configs.json`.
   - **Completo**: necessário quando o código de um dos complementos (tradução ou ajustes) muda, quando mods que já estavam no manifest mudam ou quando qualquer outro arquivo de `overrides/` muda. Monta o ZIP inteiro com `ptbr.py export --packs-versionados`, sem baixar os mods. Também é necessário quando muda o `instance.cfg` que vai na raiz do ZIP (memória e argumentos de Java que o Prism aplica na importação, `JVM_ARGS_DH` e `DH_MEMORY_MB` em `tools/ptbr.py`).
   - Os dois modos geram o ZIP **DH** e, a partir dele, o **Lite** (`tools/perfil_leve.py`), com o Distant Horizons opcional, 4 GB, G1 (`JVM_ARGS_LITE`) e configs mais leves. O modo normal parte do ZIP DH da release anterior, então só funciona a partir de uma base 1.2.0 ou mais nova.

Para testar a montagem localmente: `python3 tools/release_zip.py Pokeverie-PTBR-ANTERIOR-DH.zip /tmp/teste-DH.zip /tmp/complemento.jar` e depois `python3 tools/perfil_leve.py /tmp/teste-DH.zip /tmp/teste-Lite.zip`.

## Versões novas do Pokéverie

Toda segunda-feira o workflow **Verificar versão nova do Pokéverie** compara o arquivo mais novo do modpack no CurseForge com a `version` do `manifest.json` e abre uma issue quando sai versão nova, com o changelog do autor. Roda também à mão em **Actions**, ou localmente com `python3 tools/check_upstream.py --dry-run`.
