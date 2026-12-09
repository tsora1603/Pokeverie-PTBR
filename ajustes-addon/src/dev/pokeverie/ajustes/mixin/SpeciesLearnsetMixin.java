package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.GolpesOficiais;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Golpes por nível dos jogos oficiais depois que o Cobblemon aplica as species_additions (GolpesOficiais). */
@Mixin(targets = "com.cobblemon.mod.common.pokemon.SpeciesAdditions", remap = false)
abstract class SpeciesLearnsetMixin {
    @Inject(method = "reload(Ljava/util/Map;)V", require = 0, at = @At("TAIL"))
    private void pokeverieAjustes$officialLearnsets(CallbackInfo callback) {
        GolpesOficiais.apply();
    }
}
