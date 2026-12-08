package dev.pokeverie.ptbr.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Data pack da tradução (textos de missões, diálogos e treinadores que ficam nos dados do jogo), sempre
// ativo e acima dos pacotes do Pokéverie Core, que o registra no mesmo evento. require = 1: sem ele, nada
// dos dados é traduzido.
@Mixin(targets = "com.p1nero.pokeverie.PokeverieCoreMod", remap = false)
abstract class PackFindersMixin {
    @Inject(method = "onAddPackFinders", at = @At("TAIL"), require = 1)
    private void pokeveriePtBr$addTranslatedGameData(AddPackFindersEvent event, CallbackInfo callback) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath("pokeverie_ptbr", "packs/translation_data"),
                PackType.SERVER_DATA, Component.literal("Pokéverie PT-BR - dados"),
                PackSource.BUILT_IN, true, Pack.Position.TOP
            );
        }
    }
}
