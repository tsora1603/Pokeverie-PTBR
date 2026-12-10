package com.cobblemon.mod.common.api.events.pokemon;

import com.cobblemon.mod.common.api.pokedex.FormDexRecord;
import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import java.util.UUID;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public interface PokedexDataChangedEvent {
    final class Pre extends com.cobblemon.mod.common.api.events.Cancelable implements PokedexDataChangedEvent {
        public PokedexEntryProgress getKnowledge() {
            return null;
        }

        public UUID getPlayerUUID() {
            return null;
        }

        public FormDexRecord getRecord() {
            return null;
        }
    }
}
