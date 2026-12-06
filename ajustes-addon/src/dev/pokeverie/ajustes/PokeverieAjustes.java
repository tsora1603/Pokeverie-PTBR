package dev.pokeverie.ajustes;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@Mod("pokeverie_ajustes")
public final class PokeverieAjustes {
    public PokeverieAjustes(IEventBus modBus) {
        if (FMLEnvironment.dist.isClient()) {
            LauncherPacks.placeDownloadedPacks(FMLPaths.GAMEDIR.get());
        }
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, VillageTrainers::onPlayerTick);
        modBus.addListener(EventPriority.LOWEST, AddPackFindersEvent.class, PokeverieAjustes::addStructurePack);
    }

    // Mais torres de Gimmighoul e sítios arqueológicos (packs/estruturas), sempre ativo
    private static void addStructurePack(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "packs/estruturas"),
                PackType.SERVER_DATA, Component.literal("Pokéverie Ajustes - estruturas"),
                PackSource.BUILT_IN, true, Pack.Position.TOP
            );
        }
    }
}
