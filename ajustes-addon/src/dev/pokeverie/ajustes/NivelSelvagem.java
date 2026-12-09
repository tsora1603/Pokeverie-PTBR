package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import kotlin.ranges.IntRange;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Pokémon selvagens vêm no máximo no próximo limite de nível do jogador que os fez aparecer: com o limite
 * 16 (sem insígnias), até o nível 23; com 23, até 27; e assim por diante (tabela de
 * PokeverieLevelCapService, docs/reides.md). Na dificuldade Fácil soma-se o mesmo bônus do limite. Sem
 * limite (dificuldade Bebê, limite desligado ou campeão), nada muda. Lendários, míticos e os spawns das
 * dimensões do CobbleSafari ficam de fora. Quando o nível sorteado passa do
 * máximo, sorteia de novo dentro da faixa do spawn cortada no máximo, para não juntar todos no mesmo nível.
 */
public final class NivelSelvagem {
    private static final String CAP_SERVICE = "com.p1nero.pokeverie.integration.rct.PokeverieLevelCapService";
    private static final int[] CAPS = {16, 23, 27, 36, 42, 49, 57, 63, 75, 80, 100};
    private static Method progressionCap;
    private static boolean missing;

    private NivelSelvagem() {
    }

    public static boolean exempt(String speciesName, ServerLevel world) {
        if (world != null && "cobblesafari".equals(world.dimension().location().getNamespace())) {
            return true;
        }
        if (speciesName == null) {
            return false;
        }
        Species species = PokemonSpecies.getByName(speciesName.substring(speciesName.indexOf(':') + 1).toLowerCase(Locale.ROOT));
        return species != null && (species.getLabels().contains("legendary") || species.getLabels().contains("mythical"));
    }

    public static Integer limit(Integer level, IntRange range, Entity cause) {
        if (level == null || !(cause instanceof ServerPlayer player)) {
            return level;
        }
        return range == null ? limit(level, level, level, player) : limit(level, range.getFirst(), range.getLast(), player);
    }

    /** Nível dentro do máximo do jogador; acima dele, sorteia de novo na faixa first..last cortada no máximo. */
    static int limit(int level, int first, int last, ServerPlayer player) {
        int max = maxWildLevel(player);
        if (level <= max) {
            return level;
        }
        int low = first;
        if (low > max) {
            low = max - Math.min(last - first, 5);
        }
        low = Math.max(1, Math.min(low, max));
        return ThreadLocalRandom.current().nextInt(low, max + 1);
    }

    static int maxWildLevel(Player player) {
        int cap = RaidTiers.levelCap(player);
        int progression = progressionCap(player);
        if (cap >= 100 || progression <= 0) {
            return 100;
        }
        int next = 100;
        for (int value : CAPS) {
            if (value > progression) {
                next = value;
                break;
            }
        }
        return Math.min(100, next + Math.max(0, cap - progression));
    }

    private static int progressionCap(Player player) {
        if (missing) {
            return -1;
        }
        try {
            if (progressionCap == null) {
                progressionCap = Class.forName(CAP_SERVICE).getMethod("getProgressionLevelCap", Player.class);
            }
            return (int) progressionCap.invoke(null, player);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            missing = true;
            return -1;
        }
    }
}
