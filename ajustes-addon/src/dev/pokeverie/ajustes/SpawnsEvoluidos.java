package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.evolution.PreEvolution;
import com.cobblemon.mod.common.api.spawning.detail.PokemonHerdSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnPool;
import com.cobblemon.mod.common.pokemon.Species;
import java.util.Locale;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Spawns comuns ou incomuns que podem gerar um evoluído passam para a categoria rara, tanto os
 * individuais quanto os de grupo. Evoluções de bebês como Pikachu e Marill mantêm a categoria
 * original. O Lucario selvagem fica com peso reduzido na categoria rara, fora do CobbleSafari.
 */
public final class SpawnsEvoluidos {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    /** O Lucario já vinha no grupo raro, mas com peso 66 (os evoluídos raros ficam entre 2 e 20): fica com 5%. */
    private static final float LUCARIO_WEIGHT = 0.05F;

    private SpawnsEvoluidos() {
    }

    public static void apply(SpawnPool pool) {
        try {
            int moved = 0;
            int lucario = 0;
            for (SpawnDetail detail : pool.getDetails()) {
                String bucket = detail.getBucket();
                boolean commonOrUncommon = "common".equals(bucket) || "uncommon".equals(bucket);
                if (detail instanceof PokemonHerdSpawnDetail && !commonOrUncommon && !"rare".equals(bucket)) {
                    // Preserva categorias especiais de grupos, como os chefes Alpha.
                    continue;
                }
                if ((detail.getId() == null || !detail.getId().contains("safari"))
                        && containsSpecies(detail, SpawnsEvoluidos::isLucario)) {
                    detail.setBucket("rare");
                    detail.setWeight(detail.getWeight() * LUCARIO_WEIGHT);
                    lucario++;
                    continue;
                }
                if (commonOrUncommon && containsSpecies(detail, SpawnsEvoluidos::evolved)) {
                    detail.setBucket("rare");
                    moved++;
                }
            }
            LOGGER.info("Spawns de Pokémon evoluídos movidos para o grupo raro: {} (e {} do Lucario com peso menor)", moved, lucario);
        } catch (Throwable error) {
            LOGGER.warn("Não foi possível deixar os spawns de evoluídos raros", error);
        }
    }

    private static boolean containsSpecies(SpawnDetail detail, Predicate<String> matches) {
        if (detail instanceof PokemonSpawnDetail pokemon) {
            return matches.test(pokemon.getPokemon().getSpecies());
        }
        if (detail instanceof PokemonHerdSpawnDetail herd) {
            return herd.getHerdablePokemon().stream()
                    .anyMatch(member -> matches.test(member.getPokemon().getSpecies()));
        }
        return false;
    }

    private static boolean isLucario(String name) {
        return name != null && "lucario".equals(name.substring(name.indexOf(':') + 1).toLowerCase(Locale.ROOT));
    }

    private static boolean evolved(String name) {
        if (name == null) {
            return false;
        }
        Species species = PokemonSpecies.getByName(name.substring(name.indexOf(':') + 1).toLowerCase(Locale.ROOT));
        PreEvolution pre = species == null ? null : species.getPreEvolution();
        Species base = pre == null ? null : pre.getSpecies();
        return base != null && !base.getLabels().contains("baby");
    }
}
