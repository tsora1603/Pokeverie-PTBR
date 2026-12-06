package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.NeuterButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// One neuter button per summary screen, left of the portrait, as in Cobbreeding 2.3+ (see NeuterButton).
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.Summary", remap = false)
abstract class CobbreedingSummaryMixin {
    @Unique
    private Object pokeveriePtBr$neuterButton;

    @Inject(method = "init()V", at = @At("TAIL"), require = 0)
    private void pokeveriePtBr$addNeuterButton(CallbackInfo callback) {
        pokeveriePtBr$neuterButton = NeuterButton.addTo(this);
    }

    @Inject(method = "switchSelection(I)V", at = @At("TAIL"), require = 0)
    private void pokeveriePtBr$updateNeuterButton(CallbackInfo callback) {
        NeuterButton.update(pokeveriePtBr$neuterButton, this);
    }
}
