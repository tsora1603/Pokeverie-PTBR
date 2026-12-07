# Pokéverie em Português Brasileiro

Tradução para PT-BR do modpack **Pokéverie** (Minecraft 1.21.1 / NeoForge), na base 1.0.3 do Pokéverie (Core 1.1.5).

## O que tem no pack

- **O jogo inteiro em Português (Brasil):** diálogos, narração, missões, os 149 guias do Diário de Missões, descrições da Pokédex, menus, telas de configuração dos mods, itens e blocos.
- **Termos como nos jogos de Pokémon:** nomes de Pokémon, golpes, natures, stats, TM/TR/HM e mecânicas como Dynamax, Shiny, Raid e Z-Move ficam em inglês. Biomas, estruturas e dimensões de outros mods também ficam em inglês. Os lugares do próprio Pokéverie ficam em português (Cidade de Lapilaz, Salão das Provações, Instituto de Pesquisa…). As regras completas estão no [glossário](translation/GLOSSARY.md).
- **Fonte do Minecraft no Modern UI:** a Mojangles, convertida para o motor de texto do Modern UI, com uma versão menor nos títulos do Cobblemon.
- **Distant Horizons** e **Turbo for Distant Horizons:** terreno simplificado além da distância de renderização. As opções ficam no botão do DH em **Configurações de vídeo** e em **Mods → Turbo for Distant Horizons → Config**. Se pesar, baixe a **Carga da CPU** e a distância do DH; com shaders, use um pacote compatível.
- **Sprites 2D dos Pokémon** no time da lateral, na batalha, nos espaços do PC, na lista do resumo e na Pokédex. Como nos jogos de GBA, pulam o Pokémon selecionado no time, o aberto no resumo, o seu na batalha, o aberto na Pokédex e o que está sob o mouse na Pokédex e no PC. Formas sem ícone próprio usam o ícone comum da espécie. O resumo e a prévia do PC continuam com o modelo 3D, e o pacote **Pokémon em 3D nos menus** (em **Opções → Pacotes de recursos**) volta ao 3D em tudo.
- **Tela de batalha enxuta:** sem a coluna de Poké Balls, os painéis de Mega/Gigamax/Tera e a linha de velocidade; o registro começa recolhido e o HP aparece sem `.0`.
- **Quadro de missões no modo Foco**, logo abaixo do minimapa, com as mensagens recentes do MineChat e o balão de fala embaixo dele.
- **Visual Cobblemon:** grama clássica no mundo e no fundo do PC, placas de conquista e cursor no estilo Cobblemon (Cursors Extended, em escala 1,5).
- **Cobblemon Cafe**, baixado com as outras DLCs na primeira inicialização.

| Parte | Onde fica |
|---|---|
| Resource pack de tradução (textos dos mods, guias do Charta, livros do Patchouli, nomes das formas na Pokédex, gritos dos visuais do Ultimate Unleashed) | `overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip` |
| Complemento de tradução: nomes dos treinadores, nomes, falas, placas e livros das estruturas (Enfermeira Joy, lojistas, desafio do Hoopa), textos que alguns mods escrevem fixos no código (lojas, Party Extras, contatos do MineChat), rótulos que precisam de mais espaço em português | `mods/pokeverie-ptbr-<versão>.jar` (código em `launcher-addon/`) |
| Complemento de ajustes, que valem em qualquer idioma: mais treinadores perto das vilas, layout da loja do CobbleDollars, cartões dos golpes do Cobblemon no lugar dos do Party Extras (resumo e troca de golpes), cliques nas equipes salvas do Party Extras, número da Pokédex, ícones da lista de guias, fonte dos títulos do Cobblemon, frequência de torres de Gimmighoul e sítios arqueológicos, sprites 2D dos Pokémon nos menus e o pulo deles, setinha do PC alinhada aos pixels, Loot Balls fora do minimapa, HP sem `.0` no quadro de batalha, quadro de missões preso embaixo do minimapa, mensagens do MineChat abaixo do quadro de missões | `mods/pokeverie-ajustes-<versão>.jar` (código em `ajustes-addon/`) |
| Fontes Mojangles e Mojangles Uniform | `overrides/resourcepacks/` |
| Idioma, ordem dos packs e configs dos mods (Modern UI, HUD, minimapa, cursor, tela de batalha enxuta, Torre de Batalha, lojas do minigame, frequência dos treinadores) | `overrides/options.txt` e `overrides/config/` |

## Instalação

1. No Prism Launcher, abra **Adicionar instância → Importar** e selecione o ZIP `Pokeverie-PTBR-<versão>-ptbr.zip` da [release mais recente](https://github.com/tsora1603/Pokeverie-PTBR/releases/latest).
2. O Prism avisa sobre a origem de `mods/pokeverie-ptbr-<versão>.jar` e `mods/pokeverie-ajustes-<versão>.jar`, os complementos deste projeto. Confira os nomes e confirme.
3. Se o Prism listar mods bloqueados pelo CurseForge, use **Open Missing**, salve os arquivos na pasta de downloads (ou adicione a pasta em **Watched Folders**) e a importação continua.
4. Inicie a instância. O perfil já vem em Português (Brasil), com o resource pack ativo.

No app do CurseForge, o mesmo ZIP entra por **Create Custom Profile → Import**. Para atualizar uma instância existente, siga as notas da versão em [`releases/`](releases/). Em servidor dedicado, instale os dois complementos também no servidor, para os nomes dos treinadores e das lojas e para os treinadores das vilas.

## Limitações conhecidas

- Alguns textos estão fixos no código dos mods e ainda aparecem em inglês ou chinês (por exemplo, partes da tela de créditos do Core).
- Placas, livros e baús colocados no mapa da cidade ficam nos arquivos do mundo e não são traduzidos.
- Treinadores que já estavam no mundo mantêm o nome antigo até sumirem e surgirem de novo.

## Desenvolvimento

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

### Publicar uma versão

1. Suba `PACK_VERSION` em `tools/ptbr.py`, escreva `releases/<versão>.md`, rode `build --resource-only` e envie para a `main`. Se um complemento mudou depois da última release, suba também a versão dele em `tools/build_launcher_addon.py` (`ADDON_VERSION` ou `AJUSTES_VERSION`) e no `neoforge.mods.toml` correspondente. Deixe o `default` de `base` em `.github/workflows/release.yml` na tag da última release.
2. Em **Actions → Publicar release**, informe a tag da release anterior.
   - Modo normal: parte do ZIP da release anterior e troca só o `manifest.json` (mods novos podem entrar), o resource pack e as configs de `translation/configs.json`.
   - **Completo**: necessário quando o código de um dos complementos (tradução ou ajustes) muda, quando mods que já estavam no manifest mudam ou quando qualquer outro arquivo de `overrides/` muda. Monta o ZIP inteiro com `ptbr.py export --packs-versionados`, sem baixar os mods.

Para testar a montagem localmente: `python3 tools/release_zip.py Pokeverie-PTBR-ANTERIOR-ptbr.zip /tmp/teste.zip /tmp/complemento.jar`.

### Versões novas do Pokéverie

Toda segunda-feira o workflow **Verificar versão nova do Pokéverie** compara o arquivo mais novo do modpack no CurseForge com a `version` do `manifest.json` e abre uma issue quando sai versão nova, com o changelog do autor. Roda também à mão em **Actions**, ou localmente com `python3 tools/check_upstream.py --dry-run`.

[Créditos e licenças](translation/resources/CREDITOS-TRADUCAO.txt)
