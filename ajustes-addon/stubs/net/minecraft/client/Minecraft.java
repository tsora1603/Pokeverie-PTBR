package net.minecraft.client;

import com.mojang.blaze3d.platform.Window;

/** Só para compilar: assinatura do Minecraft do cliente 1.21.1. */
public class Minecraft {
    public net.minecraft.client.player.LocalPlayer player;
    public final Options options = null;

    public static Minecraft getInstance() {
        throw new AssertionError();
    }

    public Window getWindow() {
        throw new AssertionError();
    }
}
