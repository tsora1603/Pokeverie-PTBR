# Reides: estrelas pelo grupo e sincronização de nível

Como o complemento de ajustes (1.0.8 em diante) escolhe as estrelas dos cristais de reide do Cobblemon Raid Dens e limita o nível dos Pokémon nas reides. O código está em `ajustes-addon/src/dev/pokeverie/ajustes/RaidBalance.java` (modelo), `RaidTiers.java` (sorteio das estrelas) e `RaidLevelSync.java` (sincronização).

## 1. Levantamento

### Limite de nível por insígnia

Vem de `PokeverieLevelCapService.getProgressionLevelCap` (Pokéverie Core 1.1.5). Cada recompensa de ginásio sobe o limite. Os valores de referência foram confirmados: 16 sem insígnias e 23 depois da primeira.

| Progressão | Insígnias | Limite |
|---|---|---|
| Início | 0 | 16 |
| Ginásio de Pedra | 1 | 23 |
| Ginásio de Planta | 2 | 27 |
| Ginásio Fantasma | 3 | 36 |
| Ginásio de Gelo | 4 | 42 |
| Ginásio de Terra | 5 | 49 |
| Ginásio de Fogo | 6 | 57 |
| Ginásio Sombrio | 7 | 63 |
| Ginásio Elétrico | 8 | 75 |
| Elite Quatro | 8 | 80 |
| Campeão | 8 | 100 |

`getLevelCap` aplica a dificuldade do jogador sobre esse valor:

| Dificuldade | Limite |
|---|---|
| Normal | o da tabela |
| Difícil | o da tabela; 35 no lugar de 36 |
| Fácil | o da tabela + 5, até 100 |
| Bebê, ou limite desligado na configuração | 100 (sem limite) |

### O que muda a cada estrela

Os valores vêm de `config/cobblemonraiddens/tier_*.json5` do pack. Os atributos dos chefes são a média ponderada pelo peso de cada chefe:

- 1 a 5★: dados do Raid Dens 0.14.4;
- 6 e 7★: pacote de reides lendárias do Core, que só existe no modo livre.

| | 1★ | 2★ | 3★ | 4★ | 5★ | 6★ | 7★ |
|---|---|---|---|---|---|---|---|
| Nível do chefe | 12 | 20 | 35 | 45 | 75 | 75 | 100 |
| Vida (× HP do chefe) | 3 | 3 | 4 | 6 | 8 | 10 | 12 |
| Vida extra por jogador (m) | 1,2 | 1,2 | 1,3 | 1,3 | 1,5 | 1,5 | 1,4 |
| Total base média dos chefes | 228 | 294 | 372 | 478 | 524 | 576 | 649 |
| IVs perfeitos da recompensa | 0 | 1 | 2 | 3 | 4 | 5 | 6 |
| CobbleDollars | 1.000 | 2.000 | 5.000 | 10.000 | 20.000 | 50.000 | 100.000 |
| Energia de reide | 0 | 1 | 2 | 5 | 10 | 15 | 20 |
| Chefes no modo normal | 64 | 192 | 215 | 334 | 137 | — | — |

Regras iguais em todas as estrelas:

- Até 4 jogadores por reide.
- 1 Pokémon e 1 vida por jogador (`raid_party_size` e `lives`).
- 3 vitórias por cristal e 3 torcidas por jogador.
- Chefe com IA aleatória, IVs 31 em tudo e teracristalizado no tipo da reide.
- Cada jogador luta numa batalha própria contra o chefe, e a vida dele é compartilhada entre todas as batalhas:

  vida = HP do chefe × multiplicador × (1 + (m − 1) × jogadores)

  Essa fórmula foi lida em `RaidInstance`.

## 2. Modelo e tabela

### Hipóteses

1. **Time do jogador.** Seis Pokémon no limite de nível. Só um luta, porque `raid_party_size` = 1. Os seis servem para escolher o melhor contra-ataque.
2. **Base média do Pokémon do jogador.** Cresce com a etapa da progressão:

   | Nível | 16 | 23 | 27 | 36 | 42 | 49 | 57 | 63 | 75 | 80 | 100 |
   |---|---|---|---|---|---|---|---|---|---|---|---|
   | Base | 55 | 60 | 65 | 72 | 78 | 83 | 87 | 90 | 93 | 95 | 97 |

   - IVs 20.
   - EVs de ataque: 3 × nível, até 252.
   - EVs de HP e defesa: até 85.
3. **Golpe do jogador.**
   - Poder 70 até o Nv. 23, 80 até o 56 e 90 a partir do 57.
   - STAB 1,5.
   - Eficácia média 1,5: com seis, metade das vezes há um golpe supereficaz.
4. **Golpe do chefe.**
   - Poder médio 65, porque a IA aleatória também usa golpes de status.
   - STAB 1,5 da teracristalização.
   - Eficácia neutra contra o contra-ataque escolhido.
5. **Fórmula.** A fórmula de dano das gerações 3 em diante, com dano aleatório médio de 0,925 e precisão de 0,9. Torcidas, itens e aumentos de atributo ficam de fora, então o modelo é conservador.
6. **Força do jogador.** É o dano que o Pokémon dele causa antes de desmaiar: dano por golpe × (HP ÷ dano recebido + 0,5).
7. **Razão R.** É a soma das forças do grupo dividida pela vida do chefe.

   | R | Leitura |
   |---|---|
   | R ≥ 1,2 | vence com folga (✔) |
   | 0,9 ≤ R < 1,2 | desafio, cerca de metade das vezes (~) |
   | R < 0,9 | não vence (✗) |

### Limite de nível × estrelas, sozinho e com time completo

| Limite | Insígnias | 1★ | 2★ | 3★ | 4★ | 5★ | 6★ | 7★ | Maior estrela solo |
|---|---|---|---|---|---|---|---|---|---|
| 16 | 0 | ✔ 1,64 | ✗ 0,32 | ✗ 0,03 | ✗ 0,01 | ✗ 0,00 | ✗ 0,00 | ✗ 0,00 | 1★ |
| 23 | 1 | ✔ 5,55 | ~ 1,04 | ✗ 0,09 | ✗ 0,02 | ✗ 0,00 | ✗ 0,00 | ✗ 0,00 | 1★ (desafio 2★) |
| 27 | 2 | ✔ 12 | ✔ 2,22 | ✗ 0,19 | ✗ 0,04 | ✗ 0,01 | ✗ 0,00 | ✗ 0,00 | 2★ |
| 36 | 3 | ✔ 36 | ✔ 7,03 | ✗ 0,59 | ✗ 0,11 | ✗ 0,01 | ✗ 0,01 | ✗ 0,00 | 2★ |
| 42 | 4 | ✔ 67 | ✔ 14 | ~ 1,16 | ✗ 0,21 | ✗ 0,02 | ✗ 0,02 | ✗ 0,00 | 2★ (desafio 3★) |
| 49 | 5 | ✔ 126 | ✔ 27 | ✔ 2,30 | ✗ 0,42 | ✗ 0,04 | ✗ 0,03 | ✗ 0,01 | 3★ |
| 57 | 6 | ✔ 254 | ✔ 56 | ✔ 4,95 | ✗ 0,90 | ✗ 0,08 | ✗ 0,06 | ✗ 0,01 | 3★ |
| 63 | 7 | ✔ 376 | ✔ 86 | ✔ 7,73 | ✔ 1,40 | ✗ 0,12 | ✗ 0,09 | ✗ 0,02 | 4★ |
| 75 | 8 | ✔ 722 | ✔ 174 | ✔ 16 | ✔ 2,96 | ✗ 0,26 | ✗ 0,18 | ✗ 0,04 | 4★ |
| 80 | Elite Quatro | ✔ 937 | ✔ 230 | ✔ 22 | ✔ 4,02 | ✗ 0,35 | ✗ 0,24 | ✗ 0,06 | 4★ |
| 100 | Campeão | ✔ 1974 | ✔ 510 | ✔ 51 | ✔ 9,61 | ✗ 0,84 | ✗ 0,58 | ✗ 0,14 | 4★ |

### Quanto cada jogador a mais ajuda

Com N jogadores no mesmo limite, a força soma N vezes. A vida do chefe também cresce: de 1 + (m − 1) para 1 + (m − 1) × N. A razão do grupo é a razão solo multiplicada por N·m ÷ (1 + (m − 1)·N):

| Estrelas | m | 2 jogadores | 3 jogadores | 4 jogadores |
|---|---|---|---|---|
| 1 e 2★ | 1,2 | × 1,71 | × 2,25 | × 2,67 |
| 3 e 4★ | 1,3 | × 1,62 | × 2,05 | × 2,36 |
| 5 e 6★ | 1,5 | × 1,50 | × 1,80 | × 2,00 |
| 7★ | 1,4 | × 1,56 | × 1,91 | × 2,15 |

Limite mínimo para vencer com folga (R ≥ 1,2), com todos no mesmo limite:

| Estrelas | Solo | 2 jogadores | 3 jogadores | 4 jogadores |
|---|---|---|---|---|
| 1★ | 15 | 12 | 11 | 10 |
| 2★ | 24 | 21 | 19 | 18 |
| 3★ | 43 | 38 | 36 | 35 |
| 4★ | 61 | 56 | 54 | 52 |
| 5★ | — | 99 | 95 | 92 |
| 6 e 7★ | — | — | — | — |

Com as configurações atuais, 5★ só cabe a um grupo no fim do jogo. Nenhum grupo vence 6 e 7★, que só existem no modo livre. O culpado é a vida do chefe: multiplicadores 8 a 12 e mais 1,4 a 1,5 por jogador, contra um Pokémon e uma vida por jogador. Para abrir essas estrelas, mude `health_multiplier` e `multiplayer_health_multiplier` nos `tier_*.json5`; o sorteio acompanha sozinho, porque lê os valores da configuração.

## 3. Estrelas dos cristais pelo grupo

### Quando o sorteio acontece

O Raid Dens sorteia a estrela quando o cristal ganha um chefe: ao aparecer perto de um jogador e a cada renovação. Com `cycle_mode` ALL, o padrão, a renovação acontece a cada `reset_time` (7200 ticks, 6 minutos do jogo) enquanto o cristal está carregado. O sorteio passa por `RaidTier.getWeightedRandom`, onde `RaidTierBalanceMixin` troca os pesos da configuração pelos de `RaidBalance.weights`.

### Como os pesos são calculados

1. **Grupo.** Os jogadores online na dimensão do cristal, fora os espectadores.
2. **Nível efetivo.** Para cada jogador, o limite de nível dele (com a dificuldade), sem passar do maior nível do time. Com a hipótese do time completo no limite, é o próprio limite. A segunda condição evita que um jogador sem limite (Bebê) conte como Nv. 100 com um time fraco.
3. **Razão.** Para cada estrela que tem chefes, R = força somada do grupo ÷ vida do chefe para esse número de jogadores. Os valores de cada estrela (nível, multiplicadores) são lidos da configuração do Raid Dens.
4. **Pesos.**

   | Estrela | Peso |
   |---|---|
   | Ideal: a maior com R ≥ 1,2 | 50 |
   | Uma abaixo da ideal | 25 |
   | Duas abaixo da ideal | 10 |
   | Uma acima da ideal, se R ≥ 0,9 | 15 |

   Se nenhuma estrela tiver R ≥ 1,2, só sai a menor.

Sem jogadores na dimensão, ou fora da thread do servidor (geração de terreno), fica o sorteio original do Raid Dens. Cristais que já têm chefe mantêm a estrela até a próxima renovação.

## 4. Sincronização de nível nas reides

Na batalha contra um chefe de reide, os Pokémon do jogador acima do limite dele lutam no limite. Nada impede um Pokémon acima do limite de entrar na reide.

- **Como funciona.** O Core troca cada um desses Pokémon por uma cópia no limite, como nos ginásios. O nível do Pokémon de verdade não muda.
- **Fim da batalha.** O Pokémon de verdade recebe os EVs, o HP proporcional e os PP gastos (`LevelSyncCopies`). A cópia desaparece; a XP fica nela.
- **Interruptor do jogador.** A sincronização vale nas reides mesmo com a sincronização de nível do jogador desligada, porque o sorteio das estrelas conta com ela.
- **Vários jogadores.** Cada um tem a própria batalha contra o chefe, então cada um luta no próprio limite.
- **Sem efeito.** Com limite 100 (Campeão, Bebê ou limite desligado) nada muda.

## 5. Verificação teórica

Resultados de `RaidBalance.weights` com as configurações do pack (1 a 5★, modo normal), executando o código Java do complemento. A chance de cada estrela aparece entre parênteses.

### Solo

| Limite | Estrelas sorteadas | Leitura |
|---|---|---|
| 16 | 1★ (100%) | Só 1★ é vencível (R 1,64). |
| 23 | 1★ (77%), 2★ (23%) | 2★ é desafio (R 1,04). |
| 36 | 1★ (33%), 2★ (67%) | 3★ ainda não (R 0,59). |
| 49 | 1★ (12%), 2★ (29%), 3★ (59%) | |
| 63 | 2★ (12%), 3★ (29%), 4★ (59%) | 4★ vencível (R 1,40). |
| 80 | 2★ (12%), 3★ (29%), 4★ (59%) | 5★ fica de fora (R 0,35). |
| 100 | 2★ (12%), 3★ (29%), 4★ (59%) | 5★ ainda fica de fora (R 0,84). |

### Em grupo, mesmo limite

| Grupo | Estrelas sorteadas | Leitura |
|---|---|---|
| 2 jogadores no limite 23 | 1★ (33%), 2★ (67%) | 2★ sobe de R 1,04 (solo) para 1,78. |
| 4 jogadores no limite 23 | 1★ (33%), 2★ (67%) | 3★ continua fora (R 0,22). |
| 4 jogadores no limite 36 | 1★ (12%), 2★ (29%), 3★ (59%) | 3★ passa a vencível (R 1,39; solo 0,59). |
| 2 jogadores no limite 63 | 2★ (12%), 3★ (29%), 4★ (59%) | |
| 4 jogadores no limite 80 | 2★ (12%), 3★ (29%), 4★ (59%) | 5★ ainda fora (R 0,70). |
| 4 jogadores no limite 100 | 3★ (12%), 4★ (29%), 5★ (59%) | 5★ passa a vencível (R 1,67). |

### Limites diferentes

| Grupo | Estrelas sorteadas | Leitura |
|---|---|---|
| 23 + 63 | 1★ (10%), 2★ (25%), 3★ (50%), 4★ (15%) | O de limite 63 carrega o grupo. 4★ é desafio (R 1,16), abaixo dos 1,40 do 63 sozinho, porque o de limite 23 aumenta a vida do chefe e quase não causa dano. |
| 16 + 49 + 80 | 2★ (12%), 3★ (29%), 4★ (59%) | |
| 36 + 36 + 80 + 100 | 2★ (12%), 3★ (29%), 4★ (59%) | 5★ fica de fora (R 0,60). |
| 23 + 23 + 23 + 80 | 2★ (12%), 3★ (29%), 4★ (59%) | 4★ vencível (R 2,41), mas só com o de limite 80 junto. Os de limite 23 sozinhos vencem só 1★ com folga. As estrelas mais baixas (41% de 2 e 3★) ficam para eles. |

O sorteio considera quem está online, não quem vai entrar na reide. Num grupo com limites muito diferentes, um cristal de estrela alta exige o jogador mais forte junto. As duas estrelas abaixo da ideal continuam aparecendo para quem joga sozinho.
