package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.moves.Move;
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
 * Sincronização de nível do Pokéverie com o limite de nível: no começo da batalha, o Core troca os
 * Pokémon do jogador acima do limite por cópias no limite (LevelSyncPrepareMixin faz as batalhas
 * contra treinadores do RCT funcionarem assim também, como as de ginásio). O Cobblemon põe os EVs e o
 * progresso de evolução nas cópias, e o HP e os PP gastos ficam nelas, que somem no fim da batalha.
 * Aqui ficam registradas as cópias, para os EVs e o progresso irem para o Pokémon de verdade e, no
 * fim da batalha, o HP (na mesma proporção) e os PP passarem para ele. Batalhas entre jogadores ficam
 * de fora. Roda só na thread do servidor.
 */
public final class LevelSyncCopies {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String PLAYER_ACTOR = "com.cobblemon.mod.common.battles.actor.PlayerBattleActor";
    /** Cópias criadas pela sincronização. */
    private static final Set<BattlePokemon> copies = Collections.newSetFromMap(new WeakHashMap<>());
    private static Map<BattleActor, List<BattlePokemon>> teamsBefore;

    private LevelSyncCopies() {
    }

    /** Antes da sincronização: guarda as equipes. */
    public static void beforeSync(PokemonBattle battle) {
        teamsBefore = new IdentityHashMap<>();
        for (BattleActor actor : battle.getActors()) {
            teamsBefore.put(actor, new ArrayList<>(actor.getPokemonList()));
        }
    }

    /** Depois da sincronização: registra as cópias novas, fora de batalhas entre jogadores. */
    public static void afterSync(PokemonBattle battle) {
        Map<BattleActor, List<BattlePokemon>> before = teamsBefore;
        teamsBefore = null;
        if (before == null) {
            return;
        }
        int players = 0;
        for (BattleActor actor : battle.getActors()) {
            if (actor.getClass().getName().equals(PLAYER_ACTOR)) {
                players++;
            }
        }
        if (players > 1) {
            return;
        }
        int registered = 0;
        for (BattleActor actor : battle.getActors()) {
            List<BattlePokemon> old = before.get(actor);
            List<BattlePokemon> now = actor.getPokemonList();
            if (old == null || old.size() != now.size()) {
                continue;
            }
            for (int index = 0; index < now.size(); index++) {
                if (now.get(index) != old.get(index)) {
                    copies.add(now.get(index));
                    registered++;
                }
            }
        }
        if (registered > 0) {
            LOGGER.debug("Sincronização de nível: {} Pokémon no limite de nível", registered);
        }
    }

    /** O Pokémon que recebe EVs e progresso de evolução. */
    public static Pokemon receiver(BattlePokemon pokemon) {
        return copies.contains(pokemon) ? pokemon.getOriginalPokemon() : pokemon.getEffectedPokemon();
    }

    /** Fim da batalha: o HP e os PP das cópias passam para os Pokémon de verdade. */
    public static void endBattle(PokemonBattle battle) {
        for (BattleActor actor : battle.getActors()) {
            for (BattlePokemon pokemon : actor.getPokemonList()) {
                if (copies.remove(pokemon)) {
                    keepDamage(pokemon.getEffectedPokemon(), pokemon.getOriginalPokemon());
                }
            }
        }
    }

    private static void keepDamage(Pokemon copy, Pokemon original) {
        if (copy == null || original == null || copy == original) {
            return;
        }
        int health = copy.getCurrentHealth();
        int max = copy.getMaxHealth();
        int originalMax = original.getMaxHealth();
        int kept = health <= 0 ? 0 : max <= 0 ? original.getCurrentHealth()
            : Math.max(1, Math.min(originalMax, (int) Math.ceil((double) health * originalMax / max)));
        original.setCurrentHealth(kept);
        List<Move> used = copy.getMoveSet().getMoves();
        List<Move> moves = original.getMoveSet().getMoves();
        for (Move move : moves) {
            for (Move battleMove : used) {
                if (battleMove.getName().equals(move.getName())) {
                    move.setCurrentPp(Math.max(0, Math.min(move.getMaxPp(), battleMove.getCurrentPp())));
                    break;
                }
            }
        }
    }
}
