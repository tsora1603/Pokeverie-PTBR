package com.cobblemon.mod.common.api.battles.model.actor;

import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import java.util.List;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public abstract class BattleActor {
    public final List<BattlePokemon> getPokemonList() {
        return null;
    }

    public final java.util.UUID getUuid() {
        return null;
    }

    public final com.cobblemon.mod.common.api.battles.model.PokemonBattle getBattle() {
        return null;
    }
}
