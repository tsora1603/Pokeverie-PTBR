package dev.pokeverie.ptbr;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;

@Mod("pokeverie_ptbr")
public final class PokeveriePtBr {
    public PokeveriePtBr() {
        if (FMLEnvironment.dist.isClient()) {
            LauncherPacks.placeDownloadedPacks(FMLPaths.GAMEDIR.get());
        }
    }
}
