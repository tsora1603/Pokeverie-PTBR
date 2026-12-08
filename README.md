# Pokéverie em Português Brasileiro

Tradução para PT-BR do modpack **Pokéverie** (Minecraft 1.21.1 / NeoForge), na base 1.0.3 do Pokéverie (Core 1.1.5).

## O que tem no pack

### Tradução

- **O jogo inteiro em português:** diálogos, narração, missões, os 149 guias do Diário de Missões, descrições da Pokédex, menus, telas de configuração dos mods, itens e blocos.
- **Também o que os mods escrevem fixo no código:** nomes dos treinadores, falas, placas e livros das estruturas (Enfermeira Joy, lojistas, desafio do Hoopa), lojas, Party Extras e contatos do MineChat.
- **Termos como nos jogos de Pokémon:** nomes de Pokémon, golpes, natures, stats, TM/TR/HM e mecânicas como Dynamax, Shiny, Raid e Z-Move ficam em inglês, assim como biomas, estruturas e dimensões de outros mods. Os lugares do Pokéverie ficam em português (Cidade de Lapilaz, Salão das Provações, Instituto de Pesquisa…). Regras completas no [glossário](translation/GLOSSARY.md).

### Sprites dos Pokémon

- **Sprites 2D** no time da lateral, na batalha, nos espaços do PC, na lista do resumo e na Pokédex. Formas sem ícone próprio usam o ícone comum da espécie.
- **Pulo como nos jogos de GBA:** o selecionado no time, o aberto no resumo, o seu na batalha, o aberto na Pokédex e o que está sob o mouse na Pokédex e no PC.
- O resumo e a prévia do PC continuam com o modelo 3D. O pacote **Pokémon em 3D nos menus** (**Opções → Pacotes de recursos**) volta ao 3D em tudo.

### Interface

- **Batalha enxuta:** sem a coluna de Poké Balls, os painéis de Mega/Gigamax/Tera e a linha de velocidade; o registro começa recolhido e o HP aparece sem `.0`.
- **Quadro de missões** no modo Foco, logo abaixo do minimapa, com as mensagens recentes do MineChat e o balão de fala embaixo dele.
- **Fonte do Minecraft no Modern UI:** a Mojangles, convertida para o motor de texto do Modern UI, com uma versão menor nos títulos do Cobblemon.
- **Visual Cobblemon:** grama clássica no mundo e no fundo do PC, placas de conquista e cursor no estilo Cobblemon (Cursors Extended, em escala 1,5).
- **Correções menores:** layout da loja do CobbleDollars, cartões de golpes do Cobblemon no Party Extras, cliques nas equipes salvas, número da Pokédex, ícones da lista de guias, setinha do PC e Loot Balls fora do minimapa.

### Mundo e desempenho

- **Distant Horizons:** terreno simplificado além da distância de renderização, até 128 chunks. As opções ficam no botão do DH em **Configurações de vídeo**. Se pesar, baixe a **Carga da CPU** e a distância do DH.
- **Shader:** vem ligado o Complementary Reimagined com Euphoria Patches, no perfil **Low**. Para trocar o perfil ou desligar, use **Configurações de vídeo → Pacotes de shaders**.
- 30% menos Pokémon selvagens que no Pokéverie original.
- Pokémon que você ainda não viu em batalha ficam com o nome oculto ("???") no mundo, no minimapa e no Pokénav, onde também aparecem como silhueta preta.
- O dobro de cristais de reide do Cobblemon Raid Dens, com as estrelas escolhidas pelo grupo online (número de jogadores e limite de nível de cada um). Nas reides, os Pokémon acima do limite lutam no limite, sem mudar de nível ([detalhes](docs/reides.md)).
- Treinadores aparecem com mais frequência: até 12 nas vilas e até 4 ao redor de cada jogador fora delas, quantas pessoas estiverem juntas.
- Mais ruínas, torres de Gimmighoul, habitats e Shipwreck Coves do Cobblemon, sítios arqueológicos e observatórios do Mega Showdown, ruínas de trilha e oceânicas e templos do deserto.
- Com a sincronização de nível ligada, as batalhas contra treinadores do RCT funcionam como as dos ginásios: só os seus Pokémon acima do limite de nível lutam no limite, e o adversário fica como é. Esses Pokémon ganham EVs, mas não XP, e terminam a batalha com o HP e os PP que gastaram.
- **Cobblemon Cafe**, baixado com as outras DLCs na primeira inicialização.
- **Menos memória:** os modelos 3D e as animações dos Pokémon são montados só quando aparecem, os modelos de blocos e itens são montados sob demanda (ModernFix, sem a varredura do More Culling que montava todos), as falas repetidas dos treinadores do RCT são compartilhadas e o AllTheLeaks corrige vazamentos de memória. More Culling e ImmediatelyFast aliviam a renderização.
- **Menos processamento:** o spawn natural de mobs tenta a cada 4 ticks em vez de todo tick (o Pokéverie já bloqueia os mobs do Minecraft, então as tentativas eram quase todas desperdiçadas), as partículas de ambiente consultam o bioma pelo caminho rápido e o profiler em segundo plano do spark fica desligado.
- **Java:** ao importar no Prism, a instância já vem com os argumentos `-XX:+UseZGC -XX:+ZGenerational -XX:+UseStringDeduplication -XX:TrimNativeHeapInterval=5000 -XX:MaxGCPauseMillis=50` (coletor de memória com pausas curtas).

## Instalação

1. No Prism Launcher, abra **Adicionar instância → Importar** e selecione o ZIP `Pokeverie-PTBR-<versão>-ptbr.zip` da [release mais recente](https://github.com/tsora1603/Pokeverie-PTBR/releases/latest).
2. O Prism avisa sobre a origem de `mods/pokeverie-ptbr-<versão>.jar` e `mods/pokeverie-ajustes-<versão>.jar`, os complementos deste projeto. Confira os nomes e confirme.
3. Se o Prism listar mods bloqueados pelo CurseForge, use **Open Missing**, salve os arquivos na pasta de downloads (ou adicione a pasta em **Watched Folders**) e a importação continua.
4. Inicie a instância. O perfil já vem em Português (Brasil), com o resource pack ativo.

No app do CurseForge, o mesmo ZIP entra por **Create Custom Profile → Import**. Para atualizar uma instância existente, siga as notas da versão em [`releases/`](releases/). Em servidor dedicado, instale os dois complementos também no servidor, para os nomes dos treinadores e das lojas e para os treinadores das vilas.

### PC com 8 GB de RAM

1. No Prism, em **Editar instância → Configurações → Java**, marque a memória e use **4096 MB** de máximo (até 4608 MB, se o resto do sistema couber). Os argumentos da JVM já vêm do pack.
2. Extraia o anexo **Perfil-Leve-8GB.zip** da release na pasta `minecraft/` da instância. Ele desliga o shader, a luz dinâmica e o desfoque do Modern UI e reduz os Pokémon por chunk. O mapa-múndi guarda menos regiões na memória (120 em vez de 300) e redesenha o mapa ao redor num ritmo menor. Na abertura seguinte, o jogo passa para distância 6, distância de simulação 5, mistura de biomas 1, mipmap 2 e sem sombras de entidades, e o Distant Horizons fica desativado na lista de mods do Prism, valendo a partir da abertura depois dessa. Se ele continuar marcado na lista, desmarque à mão em **Editar instância → Mods**.

## Limitações conhecidas

- Alguns textos estão fixos no código dos mods e ainda aparecem em inglês ou chinês (por exemplo, partes da tela de créditos do Core).
- Placas, livros e baús colocados no mapa da cidade ficam nos arquivos do mundo e não são traduzidos.
- Treinadores que já estavam no mundo mantêm o nome antigo até sumirem e surgirem de novo.

## Contribuir

Como o repositório está organizado, os comandos da tradução e como publicar uma versão estão em [CONTRIBUTING.md](CONTRIBUTING.md).

[Créditos e licenças](translation/resources/CREDITOS-TRADUCAO.txt)
