package com.cobblemon.mod.common.pokemon;

import com.cobblemon.mod.common.api.moves.MoveSet;
import java.util.UUID;
import net.minecraft.network.chat.MutableComponent;

/** Só para compilar: assinatura do Pokemon do Cobblemon 1.8. */
public class Pokemon {
    public UUID getUuid() {
        return null;
    }

    public final net.minecraft.nbt.CompoundTag getPersistentData() {
        return null;
    }

    public final com.cobblemon.mod.common.entity.pokemon.PokemonEntity getEntity() {
        return null;
    }

    public final boolean isWild() {
        return false;
    }

    public final int getLevel() {
        return 0;
    }

    public final void setLevel(int level) {
    }

    public final int getCurrentHealth() {
        return 0;
    }

    public final void setCurrentHealth(int health) {
    }

    public final int getMaxHealth() {
        return 0;
    }

    public final MoveSet getMoveSet() {
        return null;
    }

    public final Species getSpecies() {
        return null;
    }

    public final MutableComponent getDisplayName(boolean showGender) {
        return null;
    }

    public final FormData getForm() {
        return null;
    }

    public final com.cobblemon.mod.common.api.moves.BenchedMoves getBenchedMoves() {
        return null;
    }

    public final boolean setFriendship(int amount, boolean coerce) {
        return false;
    }

    public final String getOriginalTrainer() {
        return null;
    }

    public final void initializeMoveset(boolean preferLatest) {
    }

    public final boolean isFainted() {
        return false;
    }
}
