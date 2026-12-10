package com.cobblemon.mod.common.api.events;

import com.cobblemon.mod.common.api.events.pokemon.PokedexDataChangedEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import com.cobblemon.mod.common.api.reactive.CancelableObservable;
import com.cobblemon.mod.common.api.reactive.EventObservable;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public final class CobblemonEvents {
    public static final CancelableObservable<PokedexDataChangedEvent.Pre> POKEDEX_DATA_CHANGED_PRE = null;
    public static final EventObservable<PokemonCapturedEvent> POKEMON_CAPTURED = null;
}
