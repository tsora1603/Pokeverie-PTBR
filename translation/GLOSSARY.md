# Glossário e guia de estilo — Pokéverie PT-BR

## Princípios

- **Idioma do jogo:** Português (Brasil). O pack gera `assets/<ns>/lang/pt_br.json`; o pt_br do próprio mod vale onde for bom e completo, e `translation/pt_br/<ns>.json` o substitui onde for melhor.
- **Tom:** português brasileiro natural e leve, no estilo dos jogos de Pokémon. O jogador é tratado por **você**.
- **Fica em inglês** (só isto):
  - nomes de **Pokémon** (espécies);
  - nomes de **golpes** (moves) — a descrição do golpe é traduzida;
  - nomes e abreviações de **stats** em todos os textos Pokémon: interfaces, descrições de itens, golpes e habilidades, mensagens de batalha e guias (HP, Attack, Defense, Special Attack, Special Defense, Speed, Accuracy, Evasion, Atk, Def, Sp.A, Sp.D e Spd), com o artigo do nome em PT ("o Attack", "a Defense", "a Speed");
  - nomes de **Poké Balls**, incluindo variantes antigas e dos mods (Poké Ball, Great Ball, Ancient Ultra Ball, Prism Ball);
  - nomes próprios de personagens, de equipes (Equipe **Shadow**) e de mods;
  - nomes canônicos de mecânicas sem forma oficial em PT: Dynamax, Gigantamax, Terastal, Shiny, IVs, EVs, Raid, Z-Move;
  - **Technical Machine (TM)**, **Technical Record (TR)** e **Hidden Machine (HM)**, com as abreviações em inglês (TM Vazia, Estojo de TR, Egg Hidden Machine).
- **É traduzido:** todo o resto — tipos, habilidades, itens, blocos, status, atributos, interface, configurações, comandos que o jogador vê, diálogos, missões e guias.
- **Minecraft:** use os nomes do pt_br oficial do jogo (Ovo gerador de X, Disco musical, Supersalto, Exaustão…).
- **Cobblemon:** use os nomes do pt_br do Cobblemon para tipos (Fogo, Sombrio, Lutador…), outros itens (Doce Raro) e naturezas (Rígida, Alegre, Ingênua). Nas naturezas, mantenha as setas e cores dos stats, como em `Ingênua §7(§c↑Spd§9↓Sp.D§7)§r`.
- Tipos em frases: "Pokémon do tipo **Fogo**", "Ginásio do tipo **Sombrio**".
- Gênero: use formas neutras quando o gênero do jogador ou NPC for desconhecido (prefira reescrever a frase).
- **Preserve exatamente:** `%s`, `%1$s`, `%d`, `§a` (cores), `{{key:...}}`, `{nome}`, `<tags>`, `\n`. O estilo dos placeholders (`%s` ou `%1$s`) deve ser o mesmo do inglês.

## Termos

| Inglês | PT-BR |
|---|---|
| Trainer | Treinador(a) — ou "treinador" genérico |
| Gym / Gym Leader / Gym Guide / Gym Trainer | Ginásio / Líder de Ginásio / Guia do Ginásio / Treinador do Ginásio |
| Badge | Insígnia |
| Elite Four | Elite dos Quatro |
| Champion | Campeão / Campeã |
| League / League Host | Liga / Apresentador da Liga |
| Hall of Fame | Hall da Fama |
| Hall of Trials | Salão das Provações (dimensão do Pokéverie; rótulo curto no menu de teleporte: Provações) |
| Pokémon Center | Centro Pokémon |
| Nurse Joy | Enfermeira Joy |
| Day-Care / Hatchery | Creche Pokémon / Berçário (o berçário de ovos selvagens do Pokéverie) |
| Move Tutor | Tutor de Golpes |
| move (palavra comum) | golpe |
| ability (palavra comum) | habilidade |
| held item | item segurado |
| wild Pokémon | Pokémon selvagem |
| Legendary / Mythical | Lendário / Mítico |
| level / Lv. | nível / Nv. |
| level cap | limite de nível |
| Quest / Commission / Daily Commission | Missão / Missão / Missão Diária |
| Investigation / Expedition | Investigação / Expedição |
| Quest Journal | Diário de Missões |
| Guide | Guia |
| Reward | Recompensa |
| Professor / Prof. | Professor / Prof. |
| Research Institute / Laboratory | Instituto de Pesquisa (dimensão do Pokéverie; completo: Instituto de Pesquisa do Professor P1nero) / Laboratório |
| Trainer Association | Associação de Treinadores |
| Trainer's Home | Lar dos Treinadores |
| Receptionist | Recepcionista |
| Merchant / Shopkeeper / Vendor | Mercador / Lojista / Vendedor |
| Black Market | Mercado Negro |
| Battle Tower / Battle Frontier | Torre de Batalha / Fronteira de Batalha |
| Safari Zone | Zona Safari |
| Arcade | Fliperama |
| Lapilaz City | Cidade de Lapilaz nos rótulos (títulos, Waystones, âncora de teletransporte); Lapilaz no texto ("em Lapilaz", "Centro Pokémon de Lapilaz", "de volta a Lapilaz") |
| Silverpine Inn | Pousada Silverpine |
| Wyrm's Rest | Wyrm's Rest (nome próprio) |
| Team Shadow / Grunt / Admin / Elite / Sage | Equipe Shadow / Recruta / Administrador(a) / Elite / Sábio |
| Team Rocket / Galactic / Aqua / Magma | Equipe Rocket / Galáctica / Aqua / Magma |
| Boss | Chefe |
| Rival | Rival |
| Single / Double / Triple Battle | Batalha Individual / Batalha Dupla / Batalha Tripla |
| New Game+ | Novo Jogo+ |
| Free Mode | Modo Livre |
| Difficulty: Baby / Easy / Normal / Hard / All-Hard | Bebê / Fácil / Normal / Difícil / Tudo Difícil |
| Waystone / Portstone / Sharestone | Waystone / Portstone / Sharestone, femininos ("a Waystone", "Sharestone Vermelha", "uma Waystone ativada") |
| Warp Stone / Warp Plate / Twinbound Feather | Pedra de Teletransporte / Placa de Teletransporte / Pena Gêmea |
| Mega Evolution / Mega Evolve | Megaevolução / megaevoluir ("Permite que Absol megaevolua em Mega Absol") |
| Ultra Beast / Ultra Space | Ultracriatura / Ultra Space |
| Plate (Arceus) / Legend Plate | Placa / Placa da Lenda |
| Coin Case / Arcade Coins | Porta-moedas (masculino) / Fichas do Fliperama |
| Pasture / Virtual Pasture | Pastagem / Pastagem Virtual (feminino) |
| Kitakami shrine caretaker | zelador (do santuário) |
| Distortion World | Distortion World |
| Nomes de biomas e estruturas (vanilla e de mods) | sempre em inglês, no rótulo e no texto: Snowy Plains, Ocean Monument, Jungle Temple, Spear Pillar, Sky Pillar, Crown Shrine… (artigo pelo gênero em PT: "no Ocean Monument", "na Burned Tower") |
| Accuracy / Priority / Contact (atributos do golpe) | Precisão / Prioridade / Contato (a precisão de um golpe não é o stat Accuracy) |
| Lugares exclusivos do Pokéverie (estruturas do próprio Core ou nomes que só existem na história) | em PT-BR: Cidade de Lapilaz, Salão das Provações, Instituto de Pesquisa, Salão de Kitakami, Santuário de Ilex, Esconderijo da Equipe Shadow, Ilha da Liberdade, Ilha Distante, Covil Temido, Mina de Mega Pedras, Mosteiro do Mestre Tongbi, Ultrafloresta, Ultrarruína. Estruturas de outros mods com o mesmo nome do mod (Legendary Monuments, Path to Legends, Mowzie's Mobs, The Lost Castle, Mega Showdown…) seguem em inglês |
| Friendship (também "Happiness" quando é a mecânica) / Comfort | Amizade / Conforto |
| Egg Group (resumo do Party Extras) | Grupo Ovo (rótulo curto, para caber na caixa) |
| Categorias de bioma (CobbleNav, Bússola do Explorador, Cobbledex) | também em inglês: Forest, Cold, Magical, Warm Ocean, Nether Basalt, Badlands… |
| Nomes de dimensões (vanilla e de mods) | sempre em inglês, exceto as dimensões do próprio Pokéverie (acima): Bell Tower, Hyperspace Lumiose, Ultra Megalopolis, Grand Underground, Hall of Origin, Union Room, The Safari… |
| HP | HP |
| Waypoint / deathpoint | waypoint / deathpoint |
| sub-world / world map | submundo / mapa-múndi |
| claim (Xaero) | território / reivindicar |
| loot table | tabela de saque |
| preset | predefinição |
| stamina | vigor |
| Overworld / The Nether / The End | Overworld / The Nether / The End (no texto: "no Overworld", "no Nether", "no End") |
| Trial Chambers / Trial Spawner / Ominous | Câmaras do Desafio / Gerador de Desafios / sombrio |
| bookmark (JEI) / cheat mode | favorito / modo trapaça |
| Stock Keeper (Create) | Administrador de Estoque |
| Apricorn (fruto e semente) / Apricorn (madeira) / Saccharine | Apricorn / Semente de Apricorn / Azinheira / Sacarina |
| Mint | Menta (Menta Rígida, Mentas) |
| Revive / Max Revive | Reviver / Reviver Máximo |
| Technical Machine / Hidden Machine (TM / HM) | mantidos em inglês |
| stats / stat | atributos / atributo (Atributos base, "os atributos não podem ser reduzidos") |
| Special Attack / Special Defense | Special Attack / Special Defense, ou Sp.A / Sp.D em espaços reduzidos |
| Z-Move / Z-Crystal / Z-Ring / Z-Power Ring | Z-Move / Cristal Z / Pulseira Z / Super Pulseira Z |
| Raid / Raid Den / Raid Shard | Raid / Toca de Raid / Fragmento de Raid |
| Tera Type / Tera Shard / Stellar | Tipo Tera / Fragmento Tera / Estelar |
| Shiny Stone | Pedra Brilhante |
| Alolan / Galarian / Hisuian / Paldean | Aloliano / Galariano / Hisuiano / Paldeano |
| Origin Forme | Forma de Origem |
| Genesect Drives / Ogerpon Masks | Disco Incendiante, Congelante, Hídrico, Elétrico / Máscara da Lareira, da Nascente, do Alicerce |
| Deepslate | Ardósia (Tijolos de ardósia, Minério de ferro de ardósia) |
| End City / Ancient City | End City / Ancient City |
| Compass / Explorer's Compass / Nature's Compass | Bússola / Bússola do Explorador / Bússola da Natureza |
| Boat with Chest | Bote com baú |
| Moon phases | Lua cheia, Gibosa minguante, Quarto minguante, Lua minguante, Lua nova, Lua crescente, Quarto crescente, Gibosa crescente |
| Shader / Shader Pack | shader / pacote de shaders |
| LOD, Chunk, Thread | LOD, chunk, thread (Distant Horizons e Turbo) |
| Seed (do mundo) | semente |
| Delete / Reset | Excluir / Redefinir (não "Deletar", "Repor") |
| Berry | Fruta, com o nome adaptado de [`FRUTAS.md`](FRUTAS.md) (Fruta Laran, Fruta Pêsso, Frutas Saciantes…); as bagas do Minecraft mantêm o nome oficial (Bagas doces, Bagas brilhantes) |
| Charta: Spades / Hearts / Clubs / Diamonds | Espadas / Copas / Paus / Ouros |
| Smartphone / Phone / App | celular / app ("Celular Vermelho", "Abrir Celular", "loja de celulares"); Rotom Phone fica em inglês |

## Personagens (nomes mantidos)

Yoyo (小瑶), Professor P1nero, Prof. Crystal (镜璃), Merlin, Sangbai, Arcadia, Polaris, Aramé, Roli/Rollie, Kaslana, Omura, Kusama, Qiu, ZiMin, Sakura Homura, Sakura Rin, Qin Yihe, Huangmeng, Pierre Cashon, Giovanni, Jessie, James, Meowth, Butch, Cassidy, Cyrus, Mars, Jupiter, Saturn, Archie, Maxie.

## Classes de treinadores (RCT)

Definidas em `translation/pt_br/_rct_classes.json`. Classes exclusivamente femininas usam o feminino (Lass → Garota, Picnicker → Piquenique, Beauty → Beldade…). As demais usam o masculino genérico.

## Checagem automática

`python3 tools/ptbr.py validate --strict` aplica as regras de `STYLE_RULES` em `tools/ptbr.py` às nossas traduções: ponto duplo, espaço duplo, palavra repetida, tipos em inglês e termos recusados por este glossário (Comerciante, Hortelã, Baga, Reanimar, Máquina Técnica/Oculta, MT/DT, Mega Evolução, Z-Crystal, Golpe Z, stats, Lv., Invasão, Elite Quatro, sombreador e formas de Portugal). Ao mudar um termo aqui, atualize também essas regras.
