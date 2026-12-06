package dev.pokeverie.ajustes;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@Mod("pokeverie_ajustes")
public final class PokeverieAjustes {
    public PokeverieAjustes() {
        if (FMLEnvironment.dist.isClient()) {
            LauncherPacks.placeDownloadedPacks(FMLPaths.GAMEDIR.get());
        }
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, VillageTrainers::onPlayerTick);
    }
}
