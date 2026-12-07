package dev.pokeverie.ajustes;

/**
 * Modelo aproximado de reide do Cobblemon Raid Dens, para escolher as estrelas dos cristais pelo grupo
 * de jogadores. Cada jogador luta numa batalha própria contra o chefe, com um Pokémon e uma vida
 * (raid_party_size e lives = 1), e a vida do chefe é compartilhada:
 * vida = HP do chefe × health_multiplier × (1 + (multiplayer_health_multiplier − 1) × jogadores).
 * A força de um jogador é o dano que o Pokémon dele, no nível efetivo (o limite de nível), causa
 * antes de desmaiar; a razão de uma estrela é a soma das forças dividida pela vida do chefe (1 = o
 * grupo vence na média). Hipóteses e tabela em docs/reides.md; não depende do jogo para poder ser testado.
 */
public final class RaidBalance {
    /** A partir desta razão a estrela é a ideal do grupo; entre CHALLENGE e SAFE, é desafio. */
    public static final double SAFE = 1.2;
    public static final double CHALLENGE = 0.9;
    private static final double[] WEIGHT_IDEAL_AND_BELOW = {50, 25, 10};
    private static final double WEIGHT_CHALLENGE = 15;

    /**
     * Base média dos chefes de cada estrela (HP, ataque médio físico/especial, defesa média), com o peso
     * de cada chefe: dados do Raid Dens 0.14.4 (1 a 5 estrelas) e do pacote de reides lendárias do
     * Pokéverie (6 e 7, só no modo livre).
     */
    private static final double[][] BOSS_BASE = {
        {42, 36, 37.5}, {47, 50, 49}, {62, 63.5, 62}, {77, 82.5, 80.5}, {89, 92.5, 86.5}, {91, 100.5, 95},
        {106, 114.5, 105.5},
    };

    private RaidBalance() {
    }

    /** Uma estrela de reide: índice 0 a 6 e os valores da configuração dela. */
    public record Tier(int index, int bossLevel, double healthMultiplier, double playerHealthMultiplier) {
    }

    /** Base média de um Pokémon de um time no nível: formas típicas da etapa da progressão. */
    static double teamBase(int level) {
        int[] levels = {5, 16, 23, 27, 36, 42, 49, 57, 63, 75, 80, 100};
        double[] bases = {50, 55, 60, 65, 72, 78, 83, 87, 90, 93, 95, 97};
        if (level <= levels[0]) {
            return bases[0];
        }
        for (int index = 1; index < levels.length; index++) {
            if (level <= levels[index]) {
                double part = (double) (level - levels[index - 1]) / (levels[index] - levels[index - 1]);
                return bases[index - 1] + (bases[index] - bases[index - 1]) * part;
            }
        }
        return bases[bases.length - 1];
    }

    static double stat(double base, int level, int iv, int ev) {
        return Math.floor((2 * base + iv + ev / 4) * level / 100) + 5;
    }

    static double health(double base, int level, int iv, int ev) {
        return Math.floor((2 * base + iv + ev / 4) * level / 100) + level + 10;
    }

    private static double damage(int level, double power, double attack, double defence, double modifier) {
        return ((2.0 * level / 5 + 2) * power * attack / defence / 50 + 2) * modifier;
    }

    /** Dano que o Pokémon de um jogador no nível causa ao chefe da estrela antes de desmaiar. */
    public static double strength(int level, Tier tier) {
        double base = teamBase(level);
        int iv = 20;
        double attack = stat(base, level, iv, Math.min(252, 3 * level));
        double defence = stat(base, level, iv, Math.min(85, level));
        double health = health(base, level, iv, Math.min(85, level));
        double[] boss = BOSS_BASE[Math.min(tier.index(), BOSS_BASE.length - 1)];
        double bossAttack = stat(boss[1], tier.bossLevel(), 31, 0);
        double bossDefence = stat(boss[2], tier.bossLevel(), 31, 0);
        double power = level <= 23 ? 70 : level < 57 ? 80 : 90;
        // STAB 1,5, eficácia média 1,5 (o melhor contra-ataque entre seis), dano aleatório 0,925, precisão 0,9
        double dealt = damage(level, power, attack, bossDefence, 1.5 * 1.5 * 0.925 * 0.9);
        // Chefe: STAB da teracristalização, poder médio 65 (IA aleatória), eficácia neutra
        double taken = damage(tier.bossLevel(), 65, bossAttack, defence, 1.5 * 0.925 * 0.9);
        return dealt * (health / taken + 0.5);
    }

    /** Vida total do chefe da estrela com tantos jogadores. */
    public static double pool(Tier tier, int players) {
        double[] boss = BOSS_BASE[Math.min(tier.index(), BOSS_BASE.length - 1)];
        return health(boss[0], tier.bossLevel(), 31, 0) * tier.healthMultiplier()
            * (1 + (tier.playerHealthMultiplier() - 1) * players);
    }

    /** Força do grupo (níveis efetivos dos jogadores) contra a vida do chefe; 1 = vence na média. */
    public static double ratio(int[] levels, Tier tier) {
        double total = 0;
        for (int level : levels) {
            total += strength(level, tier);
        }
        return total / pool(tier, levels.length);
    }

    /**
     * Pesos de sorteio de cada estrela (na ordem de tiers, de menor para maior) para o grupo: 50 para a
     * maior estrela que o grupo vence com folga (razão ≥ SAFE), 25 e 10 para as duas abaixo e 15 para a
     * seguinte, se ela for um desafio possível (razão ≥ CHALLENGE). Sem nenhuma estrela com folga, só a menor.
     */
    public static double[] weights(int[] levels, Tier[] tiers) {
        double[] weights = new double[tiers.length];
        if (tiers.length == 0) {
            return weights;
        }
        int ideal = -1;
        double[] ratios = new double[tiers.length];
        for (int index = 0; index < tiers.length; index++) {
            ratios[index] = ratio(levels, tiers[index]);
            if (ratios[index] >= SAFE) {
                ideal = index;
            }
        }
        if (ideal < 0) {
            weights[0] = 1;
            return weights;
        }
        for (int step = 0; step < WEIGHT_IDEAL_AND_BELOW.length && ideal - step >= 0; step++) {
            weights[ideal - step] = WEIGHT_IDEAL_AND_BELOW[step];
        }
        if (ideal + 1 < tiers.length && ratios[ideal + 1] >= CHALLENGE) {
            weights[ideal + 1] = WEIGHT_CHALLENGE;
        }
        return weights;
    }
}
