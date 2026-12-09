package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.evolution.PreEvolution;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnPool;
import com.cobblemon.mod.common.pokemon.Species;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pokémon evoluídos aparecem bem menos na natureza: os spawns deles nos grupos "common" e "uncommon"
 * passam para o grupo "rare" (0,5% das tentativas de spawn, contra 94% do "common"), com o mesmo peso
 * de antes. Ficam de fora as evoluções de bebês (Pikachu, Marill, Lucario...), que nos jogos são a forma
 * comum da espécie; o Lucario é a exceção: fica no grupo raro com peso bem menor (fora do CobbleSafari). Roda a cada recarga dos spawns, antes do Cobblemon pré-calcular os grupos.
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
                if (!(detail instanceof PokemonSpawnDetail pokemon)) {
                    continue;
                }
                if (isLucario(pokemon.getPokemon().getSpecies()) && (detail.getId() == null || !detail.getId().contains("safari"))) {
                    detail.setBucket("rare");
                    detail.setWeight(detail.getWeight() * LUCARIO_WEIGHT);
                    lucario++;
                    continue;
                }
                String bucket = detail.getBucket();
                if (!"common".equals(bucket) && !"uncommon".equals(bucket)) {
                    continue;
                }
                if (evolved(pokemon.getPokemon().getSpecies())) {
                    detail.setBucket("rare");
                    moved++;
                }
            }
            LOGGER.info("Spawns de Pokémon evoluídos movidos para o grupo raro: {} (e {} do Lucario com peso menor)", moved, lucario);
        } catch (Throwable error) {
            LOGGER.warn("Não foi possível deixar os spawns de evoluídos raros", error);
        }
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
