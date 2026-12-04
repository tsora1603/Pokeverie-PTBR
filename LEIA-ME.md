# Pokéverie em Português Brasileiro

Tradução para PT-BR das partes de RPG do modpack **Pokéverie** (Minecraft 1.21.1 / NeoForge). Isso cobre diálogos, narração, missões, guias, menus e descrições.

O **Minecraft continua em inglês**. Também ficam em inglês os nomes de Pokémon, golpes (moves), habilidades, natures, tipos, status e itens, que é como os jogadores já conhecem esses termos. As regras completas estão em [`translation/GLOSSARY.md`](translation/GLOSSARY.md).

## O que vem traduzido

| Parte | Onde fica | Como chega ao jogo |
|---|---|---|
| Textos do Pokéverie (história, missões, guias, menus, NPCs) | `overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip` | Resource pack carregado pelo próprio modpack |
| Nomes dos treinadores do RCT e loja grátis do restaurante | `overrides/pokeverie-ptbr/Pokeverie-PTBR-Dados.zip` | Datapack. Precisa ser copiado para cada mundo (veja abaixo) |
| Idioma do jogo e ordem dos packs | `overrides/options.txt` | `lang:en_us`, com o pack PT-BR por último (acima dos outros) |
| Títulos das tarefas da Battle Tower e categorias da loja do minigame | `overrides/config/...` | Arquivos de configuração editados |

Para ver quanto de cada mod já está traduzido, rode `python3 tools/ptbr.py status`.

## Instalação

### Instalação nova (recomendado)

1. Gere o modpack com `python3 tools/ptbr.py export`. O arquivo sai em `dist/Pokeverie-PTBR-1.0.0-ptbr.zip`.
2. No app do CurseForge, vá em **Create Custom Profile → Import** e escolha esse zip.
3. Abra o jogo uma vez. O idioma já vem como **English (US)** e o pack **Pokeverie-PTBR** já vem ativo, no topo da lista.

### Instalação existente do Pokéverie

1. Copie `overrides/global_packs/resourcepacks/Pokeverie-PTBR.zip` para a pasta `global_packs/resourcepacks/` da instância.
2. No jogo, em **Options → Language**, escolha **English (US)**.
3. Em **Options → Resource Packs**, deixe o **Pokeverie-PTBR** no **topo** da lista de ativos.

### Nomes dos treinadores (datapack, uma vez por mundo)

O Pokéverie troca os nomes dos treinadores do RCT por nomes em chinês direto nos arquivos de dados. Por isso essa parte não funciona por resource pack e precisa de um datapack:

- **Mundo que já existe:** copie `Pokeverie-PTBR-Dados.zip` (está na pasta `pokeverie-ptbr/` da instância) para `saves/<seu mundo>/datapacks/` e reabra o mundo. O Minecraft ativa sozinho packs novos dessa pasta e os coloca acima dos outros.
- **Mundo novo:** na tela **Create New World → More → Data Packs**, arraste o arquivo para a janela e confirme que ele ficou em **Selected**, no topo.
- **Servidor:** copie para `world/datapacks/` e reinicie o servidor.

Treinadores que já tinham aparecido no mundo podem manter o nome antigo até sumirem e surgirem de novo.

## Limitações conhecidas

- **Textos fixos no código:** cerca de 300 frases em chinês estão escritas direto no código Java do Pokéverie, sem arquivo de idioma. Nenhum resource pack consegue alterá-las. Boa parte é só texto reserva de falas que já têm tradução, mas algumas podem aparecer em chinês no jogo.
- **Entradas da Pokédex** (`species.*.desc`) ainda não foram traduzidas.
- **Outros mods** (Cobblemon, RCT, Arc Quest, Mega Showdown, Smartphone, Safari…) estão sendo traduzidos aos poucos. Veja `tools/ptbr.py status`.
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

```bash
python3 tools/gen_rct.py          # regenera os nomes dos treinadores RCT (classes em tools/data/rct_classes.json)
```

As traduções ficam em `translation/pt_br/<namespace>.json` (chave → texto em PT-BR). O `apply` e o `validate` conferem se os `%s`, códigos de cor `§`, `{...}` e `\n` foram preservados.
