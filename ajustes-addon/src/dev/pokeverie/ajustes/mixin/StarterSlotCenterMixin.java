package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Escolha do inicial: o sprite de cada Pokémon da lista fica no centro do seu quadro, e não acima dele. */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.startselection.widgets.CategoryList$Category", remap = false)
abstract class StarterSlotCenterMixin {
    @Inject(method = "render", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$enter(CallbackInfo callback) {
        PokemonSprites.starterSlot(true);
    }

    @Inject(method = "render", require = 0, at = @At("RETURN"))
    private void pokeverieAjustes$exit(CallbackInfo callback) {
        PokemonSprites.starterSlot(false);
    }
}
