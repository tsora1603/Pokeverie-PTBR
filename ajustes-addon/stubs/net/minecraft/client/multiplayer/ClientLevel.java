package net.minecraft.client.multiplayer;

import net.minecraft.world.level.Level;

/** Só para compilar: assinatura do Minecraft do cliente 1.21.1. */
public abstract class ClientLevel extends Level {
    private ClientLevel() {
        super(null, null, null, null, null, false, false, 0L, 0);
    }
}
