package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.pokemon.experience.ExperienceCalculator;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sincronização de nível do Pokéverie: no começo da batalha, o Core troca os Pokémon
 * por cópias no Nv. 50 (ou no limite de nível). O Cobblemon não dá XP a cópias e põe
 * EVs e progresso de evolução nelas, que somem no fim da batalha. Aqui ficam
 * registradas as cópias que a sincronização criou e o nível que cada Pokémon teria
 * sem ela, para o XP sair com os níveis reais e ir, junto com EVs e progresso, para o
 * Pokémon de verdade. Roda só na thread do servidor.
 */
public final class LevelSyncExperience {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    /** Cópias criadas pela sincronização. */
    private static final Set<BattlePokemon> copies = Collections.newSetFromMap(new WeakHashMap<>());
    /** Nível de cada Pokémon antes da sincronização, quando ela mudou o nível. */
    private static final Map<BattlePokemon, Integer> realLevels = new WeakHashMap<>();
    private static Map<BattleActor, List<BattlePokemon>> teamsBefore;
    private static Map<BattlePokemon, Integer> levelsBefore;

    private LevelSyncExperience() {
    }

    /** Antes da sincronização: guarda as equipes e os níveis. */
    public static void beforeSync(PokemonBattle battle) {
        teamsBefore = new IdentityHashMap<>();
        levelsBefore = new IdentityHashMap<>();
        for (BattleActor actor : battle.getActors()) {
            List<BattlePokemon> team = new ArrayList<>(actor.getPokemonList());
            teamsBefore.put(actor, team);
            for (BattlePokemon pokemon : team) {
                levelsBefore.put(pokemon, pokemon.getEffectedPokemon().getLevel());
            }
        }
    }

    /** Depois da sincronização: registra as cópias novas e os níveis que mudaram. */
    public static void afterSync(PokemonBattle battle) {
        if (teamsBefore == null) {
            return;
        }
        int changed = 0;
        for (BattleActor actor : battle.getActors()) {
            List<BattlePokemon> before = teamsBefore.get(actor);
            List<BattlePokemon> after = actor.getPokemonList();
            if (before == null || before.size() != after.size()) {
                continue;
            }
            for (int index = 0; index < after.size(); index++) {
                BattlePokemon old = before.get(index);
                BattlePokemon now = after.get(index);
                int level = levelsBefore.get(old);
                if (now != old) {
                    copies.add(now);
                }
                if (now != old || now.getEffectedPokemon().getLevel() != level) {
                    realLevels.put(now, level);
                    changed++;
                }
            }
        }
        teamsBefore = null;
        levelsBefore = null;
        if (changed > 0) {
            LOGGER.debug("Sincronização de nível: {} Pokémon com nível trocado", changed);
        }
    }

    /** O Pokémon que recebe XP, EVs e progresso de evolução. */
    public static Pokemon receiver(BattlePokemon pokemon) {
        return copies.contains(pokemon) ? pokemon.getOriginalPokemon() : pokemon.getEffectedPokemon();
    }

    /** XP de derrotar o Pokémon, calculado com os níveis de antes da sincronização. */
    public static int experience(ExperienceCalculator calculator, BattlePokemon victor, BattlePokemon fainted,
                                 double multiplier) {
        Integer victorLevel = realLevels.get(victor);
        Integer faintedLevel = realLevels.get(fainted);
        if (victorLevel == null && faintedLevel == null) {
            return calculator.calculate(victor, fainted, multiplier);
        }
        // a calculadora lê o nível das cópias; elas voltam ao nível real só durante a conta
        int[] victorState = swap(victor, victorLevel);
        int[] faintedState = swap(fainted, faintedLevel);
        try {
            return calculator.calculate(victor, fainted, multiplier);
        } finally {
            restore(fainted, faintedState);
            restore(victor, victorState);
        }
    }

    private static int[] swap(BattlePokemon pokemon, Integer level) {
        if (level == null) {
            return null;
        }
        Pokemon effected = pokemon.getEffectedPokemon();
        int[] state = {effected.getLevel(), effected.getCurrentHealth()};
        if (state[0] != level) {
            effected.setLevel(level);
        }
        return state;
    }

    private static void restore(BattlePokemon pokemon, int[] state) {
        if (state == null) {
            return;
        }
        Pokemon effected = pokemon.getEffectedPokemon();
        if (effected.getLevel() != state[0]) {
            effected.setLevel(state[0]);
        }
        effected.setCurrentHealth(state[1]);
    }
}
