package com.cobblemon.mod.common.api.storage;

import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.api.storage.pc.PCStore;
import net.minecraft.server.level.ServerPlayer;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public class PokemonStoreManager {
    public PlayerPartyStore getParty(ServerPlayer player) {
        return null;
    }

    public PCStore getPC(ServerPlayer player) {
        return null;
    }
}
