package com.cobblemon.mod.common.entity.pokemon;

import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.world.entity.Entity;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public abstract class PokemonEntity extends Entity {
    protected PokemonEntity() {
        super(null, null);
    }

    public final Pokemon getPokemon() {
        return null;
    }

    public final com.cobblemon.mod.common.block.entity.PokemonPastureBlockEntity.Tethering getTethering() {
        return null;
    }
}
