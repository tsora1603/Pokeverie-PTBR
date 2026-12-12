package com.cobblemon.mod.common.api.spawning.detail;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import java.util.List;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public final class PokemonHerdSpawnDetail extends SpawnDetail {
    public final List<Herdable> getHerdablePokemon() {
        return null;
    }

    public static final class Herdable {
        public final PokemonProperties getPokemon() {
            return null;
        }
    }
}
