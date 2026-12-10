package dev.pokeverie.ajustes;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod("pokeverie_ajustes")
public final class PokeverieAjustes {
    public PokeverieAjustes(IEventBus modBus) {
        if (FMLEnvironment.dist.isClient()) {
            LauncherPacks.placeDownloadedPacks(FMLPaths.GAMEDIR.get());
            PerfilLeve.applyIfRequested(FMLPaths.GAMEDIR.get());
            modBus.addListener(RegisterClientReloadListenersEvent.class, event ->
                event.registerReloadListener((ResourceManagerReloadListener) resources -> {
                    PokemonSprites.reload(resources);
                    PcOverlay.reload(resources);
                }));
            NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, PokedexCapturaCliente::onClientTick);
        }
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, VillageTrainers::onPlayerTick);
        // Selvagens com a IA dos treinadores no Difícil (provider do Wild Battle API)
        IaSelvagem.registrar();
        // Moldes de estruturas sem uso saem da memória (StructureTemplateCacheMixin)
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, EstruturasCache::onServerTick);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, LimpezaGolpes::onLogin);
        modBus.addListener(EventPriority.LOWEST, AddPackFindersEvent.class, PokeverieAjustes::addPacks);
        // Pesos da captura do pack para o Catch Rate Display (CapturaHud)
        modBus.addListener(RegisterPayloadHandlersEvent.class, CapturaFatores::register);
        // Pokédex aberta na espécie depois da primeira captura dela
        PokedexCaptura.registrar();
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, PokedexCaptura::onServerTick);
        modBus.addListener(RegisterPayloadHandlersEvent.class, PokedexCaptura::register);
        // Anotações que só servem ao compilador saem da lista que o NeoForge guarda dos mods
        modBus.addListener(FMLLoadCompleteEvent.class, ScanDataLimpeza::onLoadComplete);
    }

    private static void addPacks(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            // Estruturas mais frequentes (ruínas, torres de Gimmighoul, habitats, sítios arqueológicos...), sempre ativo
            event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "packs/estruturas"),
                PackType.SERVER_DATA, Component.literal("Pokéverie Ajustes - estruturas"),
                PackSource.BUILT_IN, true, Pack.Position.TOP
            );
        } else if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            // Opcional, em Pacotes de recursos: volta aos modelos 3D nos menus (PokemonSprites)
            event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "packs/modelos_3d"),
                PackType.CLIENT_RESOURCES, Component.literal("Pokémon em 3D nos menus"),
                PackSource.BUILT_IN, false, Pack.Position.TOP
            );
        }
    }
}
