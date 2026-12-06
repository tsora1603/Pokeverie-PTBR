package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.NeuterButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Hides the neuter buttons Cobbreeding 2.2.2 builds every frame in the Info tab (see NeuterButton).
@Mixin(targets = "ludichat.cobbreeding.gui.ToggleNeuterButton", remap = false)
abstract class CobbreedingNeuterButtonMixin {
    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void pokeveriePtBr$hidePerFrameButton(CallbackInfo callback) {
        NeuterButton.onConstructed(this);
    }
}
