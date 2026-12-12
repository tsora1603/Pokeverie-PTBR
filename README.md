# Pokéverie em Português Brasileiro

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1-E68A00)
![Pokéverie 1.0.3](https://img.shields.io/badge/Pok%C3%A9verie-1.0.3%20(Core%201.1.5)-D94F4F)
![Idioma](https://img.shields.io/badge/idioma-PT--BR-009C3B)

O modpack **Pokéverie** em português do Brasil, com mudanças de jogabilidade, interface e desempenho. A base é o **Pokéverie 1.0.3 (Core 1.1.5)**, e todas as comparações abaixo são com ele.

**[Idioma](#-idioma-o-que-está-em-português-e-o-que-fica-em-inglês)** · **[O que muda](#-o-que-muda-em-relação-ao-pokéverie-original)** · **[Instalação](#-instalação)** · **[Contribuir](#-contribuir)**

O README inclui mudanças da próxima versão, **1.3.7**. Os ZIPs para instalar ficam na página da última versão publicada. [Notas da 1.3.7](releases/1.3.7.md) · [Última versão publicada](https://github.com/tsora1603/Pokeverie-PTBR/releases/latest)

---

## 🇧🇷 Idioma: o que está em português e o que fica em inglês

O jogo abre no idioma **Português (Brasil)**. A regra é simples: **tudo o que o jogador lê está em português**, com exceção de uma lista fechada de nomes que ficam em inglês de propósito e de alguns textos técnicos que ainda não foram traduzidos.

### ✅ Em português

| Onde | O que |
|---|---|
| **História do Pokéverie** | Diálogos, narração, missões, recompensas e os 149 guias do Diário de Missões. Os guias e as falas foram traduzidos a partir do original em chinês. |
| **Cobblemon** | Menus, Pokédex, mensagens de batalha, tipos (Fogo, Sombrio…), habilidades, naturezas (Rígida, Ingênua…), status e a **descrição** dos golpes e das habilidades. |
| **Itens e blocos** | Todos, exceto Poké Balls e TM/TR/HM (veja abaixo). Usam o nome oficial do Minecraft e do Cobblemon quando existe (Doce Raro, Reviver, Menta Rígida, Ardósia…). As Frutas usam os nomes da lista em [`FRUTAS.md`](translation/FRUTAS.md) (Fruta Laran, Fruta Pêsso…). |
| **Minecraft** | A tradução oficial do jogo. |
| **Outros mods** | Interface, itens, mensagens, conquistas e livros-guia, incluindo nomes de criaturas e itens do Mowzie's Mobs e regras dos jogos de cartas do Charta. As telas de configuração mais usadas também estão em português, como as do Cobblemon, do Distant Horizons e do Xaero. |
| **Textos fixos no código** | O complemento `pokeverie-ptbr` traduz nomes de NPCs, classes de treinadores do RCT, placas, livros e nomes de itens das estruturas, categorias das lojas, contatos do MineChat e rótulos do Party Extras. Também traduz 104 conquistas do Legendary Monuments e do CobbleBash e a conquista “Tera-sform!” do Mega Showdown. |
| **Lugares do Pokéverie** | Os que só existem na história: Cidade de Lapilaz, Salão das Provações, Instituto de Pesquisa, Salão de Kitakami, Santuário de Ilex, Ilha da Liberdade… |

### 🔒 Fica em inglês de propósito

São nomes que o jogador conhece em inglês ou que não têm forma oficial em português.

| O quê | Exemplos |
|---|---|
| Nomes de Pokémon | Pikachu, Charizard |
| Nomes de golpes (a descrição é traduzida) | Earthquake, Surf |
| Stats e suas abreviações | HP, Attack, Special Defense, Speed, Sp.A |
| Poké Balls | Poké Ball, Great Ball, Ultra Ball, Prism Ball |
| TM, TR e HM | TM Vazia, Estojo de TR, Egg Hidden Machine |
| Mecânicas sem nome oficial em português | Dynamax, Gigantamax, Terastal, Shiny, IVs, EVs, Raid, Z-Move |
| Biomas, estruturas e dimensões do Minecraft e de outros mods | Snowy Plains, Ocean Monument, Sky Pillar, Ultra Megalopolis, Overworld |
| Categorias de bioma (CobbleNav, Bússola do Explorador) | Forest, Cold, Warm Ocean |
| Nomes próprios | Personagens (Yoyo, Prof. Crystal), equipes (Equipe **Shadow**), mods, Waystone, Rotom Phone |

As regras completas estão no [glossário](translation/GLOSSARY.md).

### ⚠️ Ainda em inglês (não traduzido)

- **Telas de configuração de mods técnicos e de bibliotecas:** Supplementaries, Mowzie's Mobs, estruturas do YUNG's, Cobblemon Trials Edition, Entity Model/Texture Features, Accelerated Rendering, Moonlight, ModernFix, (Sodium) Chloride, IMBlocker, Configured, Catalogue, Resourceful Config, oωo e Euphoria Patches.
- **Mensagens de comandos de administrador e de depuração**, como os comandos de teste do CobbleSafari.
- **Alguns textos fixos no código dos mods**, que aparecem em inglês ou chinês (por exemplo, partes dos créditos do Core).
- **Placas, livros e baús colocados no mapa da cidade**, que ficam gravados nos arquivos do mundo.
- **Treinadores que já estavam no mundo** mantêm o nome antigo até sumirem e surgirem de novo.

---

## ✨ O que muda em relação ao Pokéverie original

Tudo o que não está listado aqui funciona como no Pokéverie 1.0.3. As mudanças de jogabilidade ficam no complemento `pokeverie-ajustes` e nas configurações do pack, e valem em qualquer idioma. Num servidor, valem as do servidor.

### 🧩 Mods e pacotes

| Entram | Para quê |
|---|---|
| Distant Horizons | Terreno distante simplificado (desativado na versão Lite) |
| Cobblemon Catch Rate Display | Chance de captura na tela |
| Cosmetic Armor Reworked | Ocultar peças equipadas sem perder a proteção |
| Dynamic FPS | Menos quadros com o jogo fora de foco |
| AllTheLeaks | Corrige vazamentos de memória |
| More Culling, ImmediatelyFast | Renderização mais leve |
| Advancement Plaques | Conquistas em placas |
| Cursors Extended | Cursor no estilo Cobblemon |

| Saem |
|---|
| Cobblemon Info for REI/EMI/JEI |
| Just Enough Characters |
| Pokebelt |
| Cobblemon Quick Item Swap |

- **Atualizado:** CQS Animation.
- **Pacotes de recursos que entram:** tradução (`Pokeverie-PTBR.zip`), Cobblemon Cursor, Cobblemon Classic Grass Pack, Cobblemon Grass Classic PC e Region Bias Forms (do próprio Cobblemon, ligado).
- **Trilha sonora:** a mesma, recodificada em cerca de 128 kbps (cerca de 80 MB menor).

### 💰 Economia

Fabricar bolas, remédios e doces passa a sair bem mais barato que comprar.

| | Original | Neste pack |
|---|---|---|
| Vitória contra treinador | Cresce com o quadrado da soma dos níveis (40 a 80 mil no fim do jogo) | Cerca de 10 CobbleDollars por nível da equipe derrotada (três Pokémon no Nv. 50 dão cerca de 1.500) |
| Reides (1★ a 7★) | 1.000 / 2.000 / 5.000 / 10.000 / 20.000 / 50.000 / 100.000 | 500 / 1.000 / 2.000 / 3.500 / 6.000 / 10.000 / 20.000 |
| Revanche de Ginásio | 500 por treinador, 2.000 pelo líder | 250 e 1.000 |
| Venda no banco | Ex.: ferro 200, ouro 300, diamante 4.000, esmeralda 500, Fruta 128, Apricorn 64 | 133 de 153 itens valem menos. Ex.: ferro 40, ouro 60, diamante 1.000, esmeralda 150, Fruta 26, Apricorn 10 |
| Blocos de zinco e de latão (Create), no banco | 32 (menos que um lingote) | 360 e 540 |
| Líder de Planta comprando Frutas | 500 cada | 40 cada |
| Aldeões comprando itens | Pagavam em CobbleDollars (750 por esmeralda) | Não compram mais; vender a eles continua igual |
| Lojas de Lapilaz | Preço do Core | O dobro: vendedores da cidade, Mercado Negro, Creche e pousada. A loja de Kitakami não muda |
| Bilhete de Troca Surpresa | 2.000 | 5.000 |
| Loja de BP da Torre de Batalha | Preço do mod | O triplo |
| Presente do vendedor de experiência no passeio por Lapilaz | Doce de Exp. M | Doce de Exp. PP |

### ⚔️ Progressão e dificuldade

| | Original | Neste pack |
|---|---|---|
| Compartilhar Experiência | 100% | 50% |
| Exp All | Quem lutou ganha tudo, os outros ganham uma parte a mais | O time que não desmaiou divide a experiência em partes iguais, inclusive quem lutou |
| Batalha automática | Experiência normal e EVs | Metade da experiência e nenhum EV |
| Nível dos Pokémon selvagens | Sem teto | Até o **limite de nível atual** do jogador. No Normal, o teto é Nv. 16 sem insígnias e Nv. 23 com a primeira. A dificuldade pode alterar esses valores. Lendários, míticos e spawns do CobbleSafari são exceções |
| Pokémon selvagens no Difícil | IA de selvagens do Wild Battle API | A mesma IA dos treinadores da história no Difícil, sem Teracristalização. Chefes de surtos, de reides e da Torre não mudam |
| Treinadores de rota (RCT) | IVs e EVs zerados pelo Pokéverie | IVs e EVs do RCT original (cerca de 3 mil Pokémon com IVs), e no máximo 2 itens por batalha quando não havia limite |
| Sincronização de nível contra treinadores do RCT | Os dois lados no Nv. 50 | Como nos ginásios: só os seus Pokémon acima do limite lutam no limite. Eles ganham EVs (não XP) e saem com o HP e os PP gastos |
| Reides | Pokémon no nível real | Os seus acima do limite lutam no limite, sem mudar de nível |
| Golpes aprendidos por nível | O Cobblemon junta no Nv. 1 os golpes de todas as gerações (o Marshtomp vinha com Earthquake e Surf) | Os do jogo oficial mais recente de cada espécie. Nos Pokémon já capturados, saem os golpes que só vinham da tabela antiga |
| Botão de curar do celular | Espera 1 minuto | Espera 10 minutos |
| Máquinas de cura colocadas por jogadores | Carga infinita | Carga limitada (o Cobblemon recarrega em 15 minutos). A Enfermeira Joy continua sem limite |
| Ovos | Um ovo a cada 1 a 3 minutos | Um a cada 3 a 9 minutos, e chocar leva o triplo do tempo |
| Pokémon no pasto (PastureLoot) | 25% de chance de item por minuto, em qualquer número de pastos | 10% por minuto, em até 2 pastos por jogador |
| Troca Surpresa | 3 trocas grátis por dia; lendários 2% e pseudo-lendários cerca de 3,5% da fila | 1 troca grátis por dia; lendários 0,2% e pseudo-lendários (e pré-evoluções) cerca de 0,5%. O teto de nível da troca considera a próxima etapa da progressão do jogador |
| Ultra Buracos | Aparecem sozinhos no Overworld e levam à Ultra Megalopolis desde o começo | Não aparecem sozinhos. A Ultra Megalopolis abre pelos anéis de Lapilaz, depois da missão do pesquisador do Ginásio de Fogo |

### 🌍 Mundo e spawns

| | Original | Neste pack |
|---|---|---|
| Pokémon selvagens | Até cerca de 14 por área de 3×3 chunks | Metade (cerca de 7) |
| Pokémon evoluídos | Podem aparecer em spawns comuns, sozinhos ou em grupo | Spawns comuns ou incomuns que podem gerar um evoluído passam à categoria rara, inclusive os de grupo. Evoluções de bebês como Pikachu e Marill conservam a raridade original. O Lucario selvagem fica na categoria rara com 5% do peso original fora do CobbleSafari |
| Tamanho dos Pokémon | Variação aleatória do Cobblemon e do Size Variations | A escala aleatória foi desativada para novos Pokémon. Formas e Pokémon Alpha têm tamanhos próprios |
| Treinadores do RCT | Até 6 por jogador, a cada 30 s a 3 min | Até 4 ao redor de cada jogador e até 12 dentro de vilas, com tentativas a cada 5 a 40 s |
| Chance de Shiny | 1 em 8.192 | 1 em 4.096, como nos jogos a partir de X/Y (vale também nas reides) |
| Cristais de reide | 1 a cada 256 chunks | 1 a cada 128 chunks. As estrelas acompanham quem está online ([detalhes](docs/reides.md)) |
| Baús das vilas | Loot do Minecraft com acréscimos dos mods | Chances e quantidades de 16 tabelas do Cobbleverse 1.8.1, com TMs compatíveis com o Cobblemon do Pokéverie. A regra vale quando o conteúdo do baú é sorteado. [Detalhes do saque](docs/saque-das-vilas.md) |
| Estruturas | — | Mais ruínas e torres de Gimmighoul do Cobblemon, habitats, Shipwreck Coves, sítios arqueológicos, observatórios e Wishing Weald do Mega Showdown, ruínas de trilha e oceânicas e templos do deserto (só em áreas ainda não exploradas) |
| Pokémon ainda não vistos em batalha | Nome visível | "???" no mundo, sem nome no minimapa e silhueta preta no Pokénav |
| Mobs do Minecraft | Tentam surgir a cada tick | A cada 4 ticks. O Pokéverie já bloqueia quase todos; Pokémon e treinadores não mudam |

### 🖼️ Interface

- **Sprites 2D** (ícones do E19) no time da lateral, no PC, na lista do resumo, na Pokédex, nas trocas, na escolha do inicial, no Pokénav e na batalha. O Pokémon em destaque continua em 3D no resumo, na prévia do PC, na Pokédex, nas trocas e na escolha do inicial.
  - O selecionado no time, o aberto no resumo e o que está sob o mouse no PC, na Pokédex e no Pokénav **pulam**, como nos jogos de GBA.
  - O pacote **Pokémon em 3D nos menus** (**Opções → Pacotes de recursos**) volta ao 3D em tudo.
- **Chance de captura** (Catch Rate Display): segurando uma Poké Ball e mirando num Pokémon, mostra a chance e o que pesa nela. O pack soma as insígnias, o Poder de Captura do CobbleSafari, a penalidade de nível e a captura garantida. **G** compara as bolas, **K** esconde.
- **Pokédex na primeira captura** abre na página da espécie cerca de meio segundo depois. Se a batalha continuar, a espera começa quando ela termina.
- **Armadura Cosmética** fica no inventário. Clique no quadradinho do espaço da peça para alternar a visibilidade dela.
- **Batalha:**
  - Saem a coluna de Poké Balls, os painéis de Mega/Gigamax/Tera e a linha de velocidade.
  - O HP aparece sem `.0`, e descrições longas de golpe encolhem para caber.
  - O registro fica no canto inferior direito.
- **HUD:**
  - Minimapa do Xaero ligado, quadrado e maior, no canto superior direito.
  - Quadro de missões no modo Foco, logo abaixo do minimapa.
  - Notificações de missão abaixo do quadro. As mensagens recentes do MineChat abrem espaço para elas.
  - Hotbar do Ares HUD encostada embaixo.
- **Fonte do Minecraft** (Mojangles) também nas telas do Modern UI e nos títulos do Cobblemon.
- **Visual Cobblemon:** grama clássica no mundo e no fundo do PC, cursor do Cobblemon (escala 1,5) e conquistas em placas.
- **Teclas:** **F** troca o item com a mão secundária (no original, fazia o F-Sweep guardar tudo).
- **Correções:**
  - Loja do CobbleDollars.
  - Cartões de golpe do Cobblemon no resumo e na troca de golpes, no lugar dos do Party Extras.
  - Cliques nas equipes salvas.
  - Número da Pokédex.
  - Setinha e grade do PC.
  - Ícones da lista de guias.
  - Growlithe e Arcanine de Hisui com a textura certa.
  - O radar do Xaero oculta quadros, molduras comuns e com saque, suportes de armaduras, expositores, blocos em queda e Loot Balls.
  - Waypoints do Xaero compartilhados no chat aparecem no MineChat.
  - Cobblemon Cafe baixado com as outras DLCs na primeira inicialização.

### ⚡ Gráficos e desempenho

- **Gráficos (versão DH):** Distant Horizons em 128 chunks, sem a tela de atualização ao abrir. O shader vem ligado: Complementary Reimagined com Euphoria Patches, perfil **Low**. Se pesar, baixe a **Carga da CPU** do DH ou troque o shader em **Configurações de vídeo**.
- **Menos memória:**
  - Modelos 3D e animações dos Pokémon montados só quando aparecem, e números das animações compartilhados.
  - Modelos de blocos e itens sob demanda (ModernFix), sem o More Culling montar todos na abertura.
  - Falas repetidas dos treinadores compartilhadas.
  - Sem o Pokémon de exemplo de cada regra de spawn, e as funções de script de cada Pokémon só são montadas quando algum script as usa.
  - Sem as anotações de compilador que o NeoForge guardava.
  - Moldes de estruturas sem uso há 3 minutos saem da memória.
- **Menos processamento:**
  - Spawn de mobs do Minecraft a cada 4 ticks.
  - Partículas de ambiente mais leves.
  - Profiler em segundo plano do spark desligado.
  - Dynamic FPS: 1 quadro por segundo fora de foco e nenhum minimizado.
- **Memória e argumentos de Java prontos** ao importar no Prism (veja [Instalação](#-instalação)).

---

## 📥 Instalação

Cada [release](https://github.com/tsora1603/Pokeverie-PTBR/releases/latest) tem duas versões. Escolha pela memória RAM do seu PC:

- **16 GB ou mais:** `Pokeverie-PTBR-<versão>-DH.zip`
- **8 GB:** `Pokeverie-PTBR-<versão>-Lite.zip`

| | **DH** | **Lite** |
|---|:---:|:---:|
| Distant Horizons | ligado | desligado |
| Shader | ligado | desligado |
| Memória do Java | 10 GB | 4 GB |
| Coletor de memória | ZGC | G1 |

<details>
<summary><b>Tudo o que muda na versão Lite</b></summary>

| Opção | DH | Lite |
|---|:---:|:---:|
| Distância de renderização | 8 | 6 |
| Distância de simulação | 8 | 5 |
| Mistura de biomas | 2 | 1 |
| Níveis de mipmap | 4 | 2 |
| VSync | ligado | desligado |
| FPS máximo | 260 | 60 |
| Luz dinâmica | ligada | desligada |
| Desfoque das telas (Modern UI) | ligado | desligado |
| Regiões do mapa-múndi na memória | 300 | 120 |
| Ritmo de redesenho do mapa-múndi | 1.500 chunks/s | 500 chunks/s |
| Aviso de pouca memória do Pokéverie | aparece | escondido |

O Distant Horizons continua na lista de mods do Lite, desativado.

</details>

### 📝 Passo a passo (Prism Launcher)

1. Abra **Adicionar instância → Importar** e selecione o ZIP.
2. O Prism avisa sobre `pokeverie-ptbr-<versão>.jar` e `pokeverie-ajustes-<versão>.jar`, os complementos deste projeto. Confira os nomes e confirme.
3. Se aparecerem mods bloqueados pelo CurseForge, use **Open Missing** e salve os arquivos na pasta de downloads. A importação continua sozinha.
4. Inicie a instância. O jogo já abre em português, com o resource pack ativo.

> [!IMPORTANT]
> **Na versão Lite**, o Prism mostra o Distant Horizons como mod opcional. Deixe **desmarcado**.

> [!TIP]
> A memória e os argumentos de Java já vêm configurados na importação. Para atualizar uma instância que já existe, siga as notas da versão em [`releases/`](releases/).

> [!TIP]
> Para levar um mundo de outra instância, copie as pastas `minecraft/saves` e `minecraft/xaero` (mapas da Xaero) da antiga para a nova, com o jogo fechado.

<details>
<summary><b>Argumentos de Java de cada versão</b></summary>

Ficam em **Editar instância → Configurações → Java**.

```text
DH:   -XX:+UseZGC -XX:+ZGenerational -XX:+UseStringDeduplication -XX:TrimNativeHeapInterval=5000
Lite: -XX:+UseG1GC -XX:MaxGCPauseMillis=50 -XX:+UseStringDeduplication -XX:TrimNativeHeapInterval=5000
```

</details>

<details>
<summary><b>App do CurseForge</b></summary>

Os ZIPs entram por **Create Custom Profile → Import**, mas o app não lê a memória nem os argumentos de Java do ZIP: ajuste os dois à mão, com os valores acima.

</details>

<details>
<summary><b>Servidor dedicado</b></summary>

Instale também no servidor os complementos `pokeverie-ptbr` e `pokeverie-ajustes`. O primeiro traduz os nomes dos NPCs e dos treinadores, e o segundo aplica as mudanças de jogabilidade, economia e spawns.

A partir da **1.3.7**, instale o **Cosmetic Armor Reworked** também no servidor e aplique nele as configurações de tamanho dos Pokémon. [Notas de atualização](releases/1.3.7.md)

</details>

---

## 🤝 Contribuir

A organização do repositório, os comandos da tradução e como publicar uma versão estão em [CONTRIBUTING.md](CONTRIBUTING.md).

[Créditos e licenças](translation/resources/CREDITOS-TRADUCAO.txt)
