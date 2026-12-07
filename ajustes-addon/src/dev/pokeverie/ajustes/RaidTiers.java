package dev.pokeverie.ajustes;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Estrelas dos cristais de reide do Raid Dens pelo grupo: toda vez que um cristal sorteia a estrela
 * (ao aparecer e a cada renovação), os pesos da configuração dão lugar aos de RaidBalance, calculados
 * com os jogadores online na mesma dimensão e o limite de nível de cada um. Sem jogadores, ou fora da
 * thread do servidor (geração de terreno), fica o sorteio do Raid Dens.
 */
public final class RaidTiers {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String CAP_SERVICE = "com.p1nero.pokeverie.integration.rct.PokeverieLevelCapService";
    private static Method getLevelCap;
    private static Method party;
    private static boolean unavailable;

    private RaidTiers() {
    }

    /** A estrela sorteada para o grupo, entre as candidatas, ou null para deixar o sorteio do Raid Dens. */
    public static Object choose(RandomSource random, String dimension, List<?> candidates) {
        if (unavailable || candidates == null || candidates.isEmpty()) {
            return null;
        }
        try {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null || !server.isSameThread()) {
                return null;
            }
            int[] levels = groupLevels(server, dimension);
            if (levels.length == 0) {
                return null;
            }
            List<Object> present = new ArrayList<>();
            List<RaidBalance.Tier> tiers = new ArrayList<>();
            for (Object tier : candidates) {
                RaidBalance.Tier values = tierValues(tier);
                if (values != null && (boolean) tier.getClass().getMethod("isPresent").invoke(tier)) {
                    present.add(tier);
                    tiers.add(values);
                }
            }
            if (present.isEmpty()) {
                return null;
            }
            double[] weights = RaidBalance.weights(levels, tiers.toArray(new RaidBalance.Tier[0]));
            double total = 0;
            for (double weight : weights) {
                total += weight;
            }
            double roll = random.nextDouble() * total;
            for (int index = 0; index < weights.length; index++) {
                roll -= weights[index];
                if (weights[index] > 0 && roll < 0) {
                    return present.get(index);
                }
            }
            return present.get(0);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            unavailable = true;
            LOGGER.warn("Estrelas de reide pelo grupo desativadas", error);
            return null;
        }
    }

    /** Níveis efetivos dos jogadores online na dimensão: o limite de nível, sem passar do maior nível do time. */
    static int[] groupLevels(MinecraftServer server, String dimension) throws ReflectiveOperationException {
        List<Integer> levels = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            if (!level.dimension().location().toString().equals(dimension)) {
                continue;
            }
            for (ServerPlayer player : level.players()) {
                if (player.isSpectator()) {
                    continue;
                }
                int effective = Math.min(levelCap(player), highestLevel(player));
                if (effective > 0) {
                    levels.add(effective);
                }
            }
        }
        int[] result = new int[levels.size()];
        for (int index = 0; index < result.length; index++) {
            result[index] = levels.get(index);
        }
        return result;
    }

    /** Limite de nível do jogador no Pokéverie (com a dificuldade); 100 sem o Core. */
    public static int levelCap(Player player) {
        try {
            if (getLevelCap == null) {
                getLevelCap = Class.forName(CAP_SERVICE).getMethod("getLevelCap", Player.class);
            }
            return (int) getLevelCap.invoke(null, player);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            return 100;
        }
    }

    private static int highestLevel(ServerPlayer player) throws ReflectiveOperationException {
        if (party == null) {
            party = Class.forName("com.cobblemon.mod.common.util.PlayerExtensionsKt").getMethod("party", ServerPlayer.class);
        }
        int highest = 0;
        for (Object pokemon : (Iterable<?>) party.invoke(null, player)) {
            if (pokemon instanceof com.cobblemon.mod.common.pokemon.Pokemon cobblemon) {
                highest = Math.max(highest, cobblemon.getLevel());
            }
        }
        return highest;
    }

    private static RaidBalance.Tier tierValues(Object tier) throws ReflectiveOperationException {
        Class<?> raidDens = Class.forName("com.necro.raid.dens.common.CobblemonRaidDens");
        Object config = ((Map<?, ?>) raidDens.getField("TIER_CONFIG").get(null)).get(tier);
        if (config == null) {
            return null;
        }
        Class<?> type = Class.forName("com.necro.raid.dens.common.config.TierConfig");
        int bossLevel = (int) type.getMethod("bossLevel").invoke(config);
        int health = (int) type.getMethod("healthMultiplier").invoke(config);
        float perPlayer = (float) type.getMethod("multiplayerHealthMultiplier").invoke(config);
        return new RaidBalance.Tier(((Enum<?>) tier).ordinal(), bossLevel, health, perPlayer);
    }
}
