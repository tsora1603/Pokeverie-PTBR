package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Resumo e prévia do PC: o Pokémon em destaque continua em 3D. */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.ModelWidget", remap = false)
abstract class SummaryModelViewMixin {
    @Inject(method = "renderPKM", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$enter(CallbackInfo callback) {
        PokemonSprites.enterLargeView();
    }

    @Inject(method = "renderPKM", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$exit(CallbackInfo callback) {
        PokemonSprites.exitLargeView();
    }
}
