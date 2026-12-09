package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Species;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Golpes por nível iguais aos dos jogos oficiais. O Cobblemon junta no nível 1 os golpes por nível de
 * todas as gerações (o Marshtomp tinha Earthquake e Surf no nível 1); a tabela
 * golpes_por_nivel.json (tools/golpes_oficiais.py) traz só os do jogo mais recente de cada espécie.
 * Roda depois das species_additions, a cada recarga de dados; TMs, tutores, golpes de ovo e de
 * evolução ficam como estão. Os Pokémon já capturados usam a tabela nova na troca de golpes, porque o
 * Cobblemon calcula os golpes por nível a partir do learnset da espécie; os golpes que eles já sabiam
 * por causa da tabela antiga são tirados por LimpezaGolpes.
 */
public final class GolpesOficiais {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static Map<String, String> table;
    /** Golpes por nível que o Cobblemon dava antes da troca (golpe → menor nível), por learnset; usado por LimpezaGolpes. */
    private static volatile Map<Learnset, Map<String, Integer>> previous = Map.of();

    private GolpesOficiais() {
    }

    public static void apply() {
        try {
            if (table == null) {
                table = load();
            }
            int changed = 0;
            List<String> unknown = new ArrayList<>();
            Map<Learnset, Map<String, Integer>> old = new IdentityHashMap<>();
            for (Species species : PokemonSpecies.getSpecies()) {
                String base = id(species.getName());
                Learnset learnset = species.getMoves();
                if (replace(learnset, table.get(base), unknown, old)) {
                    changed++;
                }
                for (FormData form : species.getForms()) {
                    Learnset own = form.getMoves();
                    if (own != null && own != learnset && replace(own, table.get(base + id(form.getName())), unknown, old)) {
                        changed++;
                    }
                }
            }
            previous = old;
            LOGGER.info("Golpes por nível dos jogos oficiais em {} espécies e formas", changed);
            if (!unknown.isEmpty()) {
                LOGGER.info("Golpes oficiais que o Cobblemon não tem (ignorados): {}", unknown);
            }
        } catch (RuntimeException error) {
            LOGGER.warn("Não deu para aplicar os golpes por nível dos jogos oficiais", error);
        }
    }

    static boolean applied() {
        return !previous.isEmpty();
    }

    static Map<String, Integer> previousLevelUpMoves(Learnset learnset) {
        return previous.get(learnset);
    }

    private static boolean replace(Learnset learnset, String entry, List<String> unknown, Map<Learnset, Map<String, Integer>> old) {
        if (learnset == null || entry == null) {
            return false;
        }
        Map<Integer, List<MoveTemplate>> levels = new TreeMap<>();
        for (String item : entry.split(",")) {
            int colon = item.indexOf(':');
            String name = item.substring(colon + 1);
            MoveTemplate move = Moves.getByName(name);
            if (move == null) {
                if (!unknown.contains(name)) {
                    unknown.add(name);
                }
                continue;
            }
            levels.computeIfAbsent(Integer.parseInt(item.substring(0, colon)), level -> new ArrayList<>()).add(move);
        }
        Map<Integer, List<MoveTemplate>> current = learnset.getLevelUpMoves();
        Map<String, Integer> names = new HashMap<>();
        current.forEach((level, moves) -> moves.forEach(move -> names.merge(move.getName(), level, Math::min)));
        old.put(learnset, names);
        current.clear();
        current.putAll(levels);
        return true;
    }

    private static Map<String, String> load() {
        Map<String, String> result = new TreeMap<>();
        try (InputStream input = GolpesOficiais.class.getResourceAsStream("/pokeverie_ajustes/golpes_por_nivel.json")) {
            if (input == null) {
                throw new IllegalStateException("golpes_por_nivel.json fora do jar");
            }
            JsonObject json = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            json.entrySet().forEach(e -> result.put(e.getKey(), e.getValue().getAsString()));
        } catch (java.io.IOException error) {
            throw new IllegalStateException(error);
        }
        return result;
    }

    private static String id(String name) {
        return name == null ? "" : name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
