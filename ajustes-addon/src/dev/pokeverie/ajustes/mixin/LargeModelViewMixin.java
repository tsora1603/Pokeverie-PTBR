package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pokédex, trocas e escolha do inicial: o Pokémon em destaque continua em 3D. */
@Mixin(targets = {
    "com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonInfoWidget",
    "com.cobblemon.mod.common.client.gui.pokedex.widgets.SizeWidget",
    "com.cobblemon.mod.common.client.gui.trade.ModelWidget",
    "com.cobblemon.mod.common.client.gui.startselection.widgets.preview.StarterRoundabout"
}, remap = false)
abstract class LargeModelViewMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$enter(CallbackInfo callback) {
        PokemonSprites.enterLargeView();
    }

    @Inject(method = "renderWidget", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$exit(CallbackInfo callback) {
        PokemonSprites.exitLargeView();
    }
}
