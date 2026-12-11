package com.cobblemon.mod.common.api.battles.model;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public class PokemonBattle {
    public final Iterable<BattleActor> getActors() {
        return null;
    }

    public final boolean getStarted() {
        return false;
    }

    public final boolean getEnded() {
        return false;
    }

    public final java.util.List<net.minecraft.server.level.ServerPlayer> getPlayers() {
        return null;
    }
}
