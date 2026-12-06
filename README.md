# Pokéverie em Português Brasileiro

Tradução para PT-BR do modpack **Pokéverie** (Minecraft 1.21.1 / NeoForge): diálogos, narração, missões, guias, menus, descrições, telas de configuração dos mods e nomes de itens e blocos.

Desde a versão 1.0.7, o perfil usa **Português (Brasil)** no Minecraft. Ficam em inglês os nomes de Pokémon, de golpes (moves) e de natures, as siglas TM, TR e HM e mecânicas como Dynamax, Shiny, Raid e Z-Move. Também ficam em inglês as configurações de servidor e de geração de mundo e os comandos de administrador. O resto fica em português. As regras completas estão em [`translation/GLOSSARY.md`](translation/GLOSSARY.md).

## O que vem traduzido

| Parte | Onde fica | Como chega ao jogo |
|---|---|---|
| Textos catalogados do RPG, incluindo os 149 guias do Diário de Missões, as descrições da Pokédex e as interfaces do Arc Quest e do CobbleDex no JEI | `overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip` | Resource pack carregado pelo próprio modpack |
| Guias de Oito Maluco, Diversão, Paciência, Blackjack e Texas Hold'em | `translation/resources/assets/` | Guias do Charta incluídos no resource pack |
| Nomes dos treinadores, rótulo da loja do restaurante, categorias das lojas, rótulos do Party Extras, painel de presets, número da Pokédex e fonte dos títulos do Cobblemon | `mods/pokeverie-ptbr-1.0.9.jar` na instância importada | Complemento ativado pelo NeoForge na inicialização |
| Fontes Mojangles do Modern UI | `overrides/resourcepacks/Mojangles.ttf` e `MojanglesUniform.ttf`, geradas por `tools/build_mojangles.py` a partir dos glifos do Minecraft | O Modern UI registra as duas; a Mojangles é a escolhida em **Fonte** (`config/ModernUI/client.toml`), e o complemento usa a Mojangles Uniform, menor, na fonte `minecraft:uniform` dos títulos do Cobblemon |
| Idioma do jogo e ordem dos packs | `overrides/options.txt` | `lang:pt_br`, com o pack PT-BR por último (acima dos outros) |
| Títulos das tarefas da Torre de Batalha e categorias da loja do minigame | `overrides/config/...` | Arquivos de configuração editados |

O catálogo em `translation/source/` está coberto. A tradução combina lotes manuais, adaptações de traduções distribuídas pelos mods e rascunhos gerados localmente e revisados em lotes. Use `python3 tools/ptbr.py status` para conferir a cobertura por mod. [Créditos e licenças](translation/resources/CREDITOS-TRADUCAO.txt)

## Instalação

### Prism Launcher

1. Abra **Adicionar instância → Importar** e selecione `Pokeverie-PTBR-1.0.18-ptbr.zip`.
2. O Prism 12 exibe um aviso de origem para `mods/pokeverie-ptbr-1.0.9.jar`, o complemento compilado deste projeto. Confira o nome no aviso antes de confirmar.
3. Se o Prism listar mods bloqueados pelo CurseForge, use **Open Missing** para abrir as páginas oficiais. Salve os arquivos na pasta de downloads ou selecione a pasta onde os salvou em **Watched Folders → Add Download Folder**. O Prism confere os arquivos e retoma a importação.
4. Ao terminar a importação, inicie a instância **Pokeverie-PTBR-1.0.18-ptbr**. O Cobblemon Cafe é baixado com as outras DLCs na primeira inicialização.

A 1.0.18 acompanha a base 1.0.2 do Pokéverie (Core 1.1.1). Para atualizar uma instância existente, siga as [notas da 1.0.18](releases/1.0.18.md). As notas anteriores estão em [`releases/`](releases/).

Para adicionar o Cobblemon Cafe a uma instância da versão 1.0.0 ou 1.0.1, copie `cobble-caf-forms.dc` da release para `minecraft/config/dlc_manager/required/` com o jogo fechado. O modpack baixa o ZIP oficial para `minecraft/global_packs/both/` na próxima inicialização. Essa pasta fornece os recursos visuais e os dados do pack para os mundos da instância.

Desde a 1.0.10, o modpack traz o **Distant Horizons** e o **Turbo for Distant Horizons**. Eles mostram o terreno além da distância de renderização normal em versão simplificada (LOD). As opções ficam no botão do DH em **Configurações de vídeo** e em **Mods → Turbo for Distant Horizons → Config**. Se a máquina pesar, baixe a **Carga da CPU** e a distância de renderização do DH. Com shaders, use um pacote compatível com o Distant Horizons.

O perfil já inclui **Português (Brasil)** e o resource pack ativo. O complemento carrega os dados traduzidos automaticamente. Em um servidor dedicado, os textos dos treinadores e da loja dependem do complemento instalado também no servidor.

O mesmo ZIP usa o formato de perfil do CurseForge. No app oficial, a opção é **Create Custom Profile → Import**. Os bloqueios de download acima são específicos de launchers de terceiros.

Treinadores que já tinham aparecido no mundo podem manter o nome antigo até sumirem e surgirem de novo.

## Limitações conhecidas

- **Textos fixos no código:** o Core ainda contém literais e textos de reserva em chinês. A tela de créditos é um exemplo de texto embutido no Java. Esses casos precisam de chaves de idioma na origem para atingir zero chinês na interface com este escopo de edição.
- **Downloads no Prism:** no teste com Prism 12, oito mods desta versão só estavam disponíveis pelo fluxo manual do CurseForge. Uma release do ZIP no GitHub mantém os mesmos requisitos.
- **Verificação dentro do jogo:** o catálogo, os arquivos dos packs e a integridade do ZIP de importação foram verificados. Ainda falta conferir a exibição dos textos em uma instância iniciada pelo launcher, incluindo textos cortados e a ordem dos packs.
- Placas, livros e nomes de baús colocados no mapa da cidade ficam dentro dos arquivos do mundo e não foram alterados.

## Como contribuir / atualizar

```bash
python3 tools/ptbr.py fetch       # baixa os mods do manifest (cache em .cache/)
```

```bash
python3 tools/ptbr.py catalog     # lê os arquivos de idioma de todos os mods
```

```bash
python3 tools/ptbr.py sources     # gera translation/source/*.json conforme translation/scope.json
```

```bash
python3 tools/ptbr.py next cobblemon -n 200    # separa um lote para traduzir em .cache/batch/
```

```bash
python3 tools/ptbr.py apply cobblemon arquivo.tsv   # aplica o lote traduzido e valida
```

```bash
python3 tools/ptbr.py build       # gera o resource pack e o datapack
```

Quando o lote só alterar textos de idioma, o resource pack pode ser gerado a partir dos arquivos versionados, sem baixar os mods:

```bash
python3 tools/ptbr.py validate --strict --complete
python3 tools/ptbr.py build --resource-only
```

O `build` completo e o `export` usam o catálogo e os JARs em `.cache/` para reconstruir o datapack de treinadores. Em um checkout novo, rode `fetch` e `catalog` antes desses comandos. Use `sources` ao atualizar o catálogo de textos do modpack.

`python3 tools/ptbr.py export` gera `dist/Pokeverie-PTBR-1.0.18-ptbr.zip`. Na primeira execução, usa Java 21 para preparar as bibliotecas do NeoForge (de maven.neoforged.net e dos servidores da Mojang) e compilar o complemento incluído no ZIP.

Uma versão que só altera textos pode ser publicada pelo GitHub Actions, sem baixar os mods. Suba `PACK_VERSION` em `tools/ptbr.py`, escreva as notas em `releases/<versão>.md`, rode `build --resource-only` e envie para a `main`. Depois abra **Actions → Publicar release → Run workflow** e informe a tag da release anterior. O workflow parte do ZIP de instalação dessa release e troca só o `manifest.json`, o resource pack de tradução e as configs de texto listadas em `translation/configs.json`. O `manifest.json` pode ganhar mods novos (o `modlist.html` acompanha), mas os mods que já estavam nele não podem mudar. Se `ADDON_VERSION` em `tools/build_launcher_addon.py` subir (por exemplo, quando os dados dos treinadores mudam), também gera o novo complemento com as classes compiladas do anterior; para isso, o código Java não pode ter mudado desde a release anterior. `tools/release_zip.py` recusa a montagem se qualquer outro arquivo do ZIP tiver mudado. Nesse caso (mods atualizados ou código do complemento alterado), rode o workflow com **completo** marcado: ele monta o ZIP inteiro com `ptbr.py export --packs-versionados`, a partir do resource pack e do pacote de dados versionados, sem baixar os mods. Antes, gere os packs localmente com `build` e envie-os junto.

Use `validate --strict --complete` para verificar a cobertura antes de exportar. Quando dois mods compartilham uma chave, mantenha o mesmo texto nos dois arquivos de tradução. O build grava uma única entrada para essa chave.

```bash
python3 tools/gen_rct.py          # regenera os nomes dos treinadores RCT (classes em tools/data/rct_classes.json)
```

### Onde fica cada parte

| Arquivo | O que guarda |
|---|---|
| `translation/pt_br/<namespace>.json` | Nossas traduções (chave → texto). Prevalecem sobre o pt_br do próprio mod. |
| `translation/source/<namespace>.json` | Fonte gerada pelo `sources`: `en`, `zh` (quando o texto original é chinês), `mod` (pt_br do mod) e `keep` (fica em inglês). Não edite à mão. |
| `translation/scope.json` | Escopo: `skip_namespaces` (mods ignorados), `global_exclude` e `namespaces.<ns>.exclude` (chaves fora do escopo), `namespaces.<ns>.allow` (chaves que entram mesmo batendo numa exclusão) e `keep_english` (chaves que ficam em inglês, como nomes de golpes). |
| `translation/GLOSSARY.md` | Termos e regras de estilo. |
| `translation/configs.json` | Textos de arquivos de config (Torre de Batalha, lojas do minigame), aplicados por `python3 tools/apply_configs.py` em `overrides/config/`. |
| `translation/resources/` | Arquivos copiados como estão para o resource pack (livros do Patchouli, guias do Charta, créditos). |
| `translation/PACK_README.txt` | O `LEIA-ME.txt` que vai dentro do resource pack. |

O `apply` e o `validate` conferem se os `%s`, códigos de cor `§`, `{...}` e `\n` foram preservados. O `validate` também aplica as regras de estilo do glossário (ponto duplo, palavra repetida, tipos em inglês, termos recusados); com `--strict`, qualquer alerta faz o comando falhar.

Para corrigir textos pontuais, escreva um JSON `{"<namespace>": {"<chave>": "<texto>"}}` e aplique com `python3 tools/apply_fixes.py arquivo.json`. A chave pode ser de um texto que hoje vem do pt_br do mod; ela passa a ser nossa. O arquivo de correções não fica no repositório: depois de aplicado, o texto vive em `translation/pt_br/`.

`python3 tools/zhlookup.py 小瑶` procura um termo chinês nos arquivos zh_cn do catálogo e mostra o equivalente em inglês.

Para testar um ZIP de release sem o GitHub Actions, baixe o ZIP de instalação da release anterior e rode:

```bash
python3 tools/release_zip.py Pokeverie-PTBR-ANTERIOR-ptbr.zip /tmp/teste.zip /tmp/complemento.jar
```
