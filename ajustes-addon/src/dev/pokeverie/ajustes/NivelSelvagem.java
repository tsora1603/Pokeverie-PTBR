package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import kotlin.ranges.IntRange;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Os Pokémon selvagens respeitam o limite de nível atual do jogador que os fez aparecer, incluindo a
 * dificuldade. Lendários, míticos e spawns das dimensões do CobbleSafari ficam de fora. Níveis acima
 * do limite são sorteados novamente na faixa ajustada ao limite.
 */
public final class NivelSelvagem {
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
        int max = RaidTiers.levelCap(player);
        return range == null ? limit(level, level, level, max) : limit(level, range.getFirst(), range.getLast(), max);
    }

    /** Se o nível passa do máximo, sorteia novamente na faixa ajustada ao limite. */
    static int limit(int level, int first, int last, int max) {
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
}
