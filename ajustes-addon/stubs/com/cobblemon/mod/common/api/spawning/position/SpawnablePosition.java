package com.cobblemon.mod.common.api.spawning.position;

import com.cobblemon.mod.common.api.spawning.SpawnCause;
import net.minecraft.server.level.ServerLevel;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public abstract class SpawnablePosition {
    public abstract SpawnCause getCause();

    public abstract ServerLevel getWorld();
}
