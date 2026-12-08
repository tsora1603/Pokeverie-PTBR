# Pokéverie em Português Brasileiro

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1-E68A00)
![Pokéverie 1.0.3](https://img.shields.io/badge/Pok%C3%A9verie-1.0.3%20(Core%201.1.5)-D94F4F)
![Idioma](https://img.shields.io/badge/idioma-PT--BR-009C3B)

O modpack **Pokéverie** traduzido para o português do Brasil, com sprites 2D, interface mais limpa, ajustes de jogabilidade e otimizações de memória.

**[Instalação](#-instalação)** · **[O que muda](#-o-que-muda-em-relação-ao-pokéverie-original)** · **[Mods](#-mods)** · **[Limitações](#-limitações-conhecidas)** · **[Contribuir](#-contribuir)**

---

## 📥 Instalação

<a name="pc-com-8-gb-de-ram"></a>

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

Instale também no servidor os dois complementos (`pokeverie-ptbr` e `pokeverie-ajustes`). Eles cuidam dos nomes dos treinadores e das lojas e dos treinadores das vilas.

</details>

---

## ✨ O que muda em relação ao Pokéverie original

### 🇧🇷 Tradução

- **O jogo inteiro:** diálogos, narração, missões, os 149 guias do Diário de Missões, Pokédex, menus, configurações dos mods, itens e blocos.
- **Textos fixos no código dos mods:** nomes e falas dos treinadores, placas e livros das estruturas, lojas, Party Extras e contatos do MineChat.

<details>
<summary><b>O que fica em inglês e o que fica em português</b></summary>

| Em Inglês | Em Português |
|---|---|
| Nomes de Pokémon e de golpes | Tipos, naturezas e habilidades (Fogo, Rígida…) |
| Stats (HP, Attack, Speed…) | Itens e blocos (Doce Raro, Fruta Laran…) |
| Poké Balls (Great Ball, Ultra Ball…) | Megaevolução, Tipo Tera e formas regionais (Aloliano…) |
| TM, TR e HM | Lugares do Pokéverie (Cidade de Lapilaz, Salão das Provações…) |
| Dynamax, Gigantamax, Terastal, Shiny, IVs, EVs, Raid, Z-Move | Menus, missões, diálogos e guias |
| Biomas, estruturas e dimensões do Minecraft e de outros mods | |

Regras completas no [glossário](translation/GLOSSARY.md).

</details>

### 🖼️ Sprites e interface

- **Sprites 2D** dos Pokémon no time, na batalha, no PC, na lista do resumo e na Pokédex, com **pulo como nos jogos de GBA**.
  - O resumo e a prévia do PC continuam com o modelo 3D.
  - O pacote **Pokémon em 3D nos menus** (**Opções → Pacotes de recursos**) volta ao 3D em tudo.
- **Batalha enxuta:** sem a coluna de Poké Balls, os painéis de Mega/Gigamax/Tera e a linha de velocidade, e o HP aparece sem `.0`.
- **Quadro de missões** no modo Foco, abaixo do minimapa, com as mensagens recentes do MineChat.
- **Fonte do Minecraft** (Mojangles) também nas telas do Modern UI.
- **Visual Cobblemon:** grama clássica, placas de conquista e cursor no estilo Cobblemon.

<details>
<summary><b>Correções menores</b></summary>

- Layout da loja do CobbleDollars.
- Cartões de golpes do Cobblemon no Party Extras.
- Cliques nas equipes salvas.
- Número da Pokédex e setinha do PC.
- Ícones da lista de guias.
- Loot Balls fora do minimapa.

</details>

### ⚔️ Jogabilidade

| | Como fica |
|---|---|
| Pokémon selvagens | Metade da quantidade do original[^pokemon] |
| Pokémon não vistos | Nome oculto (`???`) no mundo, no minimapa e no Pokénav, que também mostra uma silhueta |
| Reides | O dobro de cristais, com as estrelas escolhidas pelo grupo online ([detalhes](docs/reides.md)) |
| Treinadores | Até 12 nas vilas e até 4 ao redor de cada jogador fora delas |
| Sincronização de nível | Contra treinadores do RCT, só os seus Pokémon acima do limite lutam no limite, como nos ginásios[^sync] |
| Estruturas | Mais ruínas, torres de Gimmighoul, habitats, Shipwreck Coves, sítios arqueológicos, observatórios e templos |
| Cobblemon Cafe | Baixado com as outras DLCs na primeira inicialização |

### 🌄 Gráficos

- **Distant Horizons** (versão DH): terreno simplificado até 128 chunks.
  - Opções no botão do DH em **Configurações de vídeo**. Se pesar, baixe a **Carga da CPU** e a distância.
- **Shader ligado** (versão DH): Complementary Reimagined com Euphoria Patches, perfil **Low**.
  - Para trocar ou desligar: **Configurações de vídeo → Pacotes de shaders**.

### ⚡ Desempenho

- **Menos memória:**
  - Modelos 3D e animações dos Pokémon montados só quando aparecem.
  - Modelos de blocos e itens sob demanda.
  - Falas repetidas dos treinadores compartilhadas na memória.
- **Menos processamento:**
  - Spawn de mobs vanilla a cada 4 ticks[^mobs].
  - Partículas de ambiente mais leves.
  - Profiler em segundo plano do spark desligado.
- **Memória e Java prontos** ao importar no Prism, nas duas versões.

---

## 🧩 Mods

| Entram | Para quê |
|---|---|
| Distant Horizons | Terreno distante (só na versão DH) |
| AllTheLeaks | Corrige vazamentos de memória |
| More Culling, ImmediatelyFast | Renderização mais leve |
| Advancement Plaques | Conquistas em placas |
| Cursors Extended | Cursor no estilo Cobblemon |

| Saem |
|---|
| Cobblemon Info for REI/EMI/JEI |
| Just Enough Characters |
| Pokébelt |
| Cobblemon Quick Item Swap |

Pacotes de recursos adicionados: **Cobblemon Cursor**, **Cobblemon Classic Grass** e **Cobblemon Grass Classic PC**.

---

## 🚧 Limitações conhecidas

- Alguns textos fixos no código dos mods ainda aparecem em inglês ou chinês (por exemplo, partes dos créditos do Core).
- Placas, livros e baús colocados no mapa da cidade ficam nos arquivos do mundo e não são traduzidos.
- Treinadores que já estavam no mundo mantêm o nome antigo até sumirem e surgirem de novo.

## 🤝 Contribuir

A organização do repositório, os comandos da tradução e como publicar uma versão estão em [CONTRIBUTING.md](CONTRIBUTING.md).

[Créditos e licenças](translation/resources/CREDITOS-TRADUCAO.txt)

[^pokemon]: O Cobblemon para de gerar Pokémon numa área de 3×3 chunks quando ela chega a cerca de 7 (eram 14 no original).
[^sync]: Esses Pokémon ganham EVs, mas não XP, e terminam a batalha com o HP e os PP que gastaram. O adversário fica como é.
[^mobs]: O Pokéverie já bloqueia os mobs do Minecraft, então as tentativas a cada tick eram quase todas desperdiçadas. Pokémon e treinadores não mudam.
