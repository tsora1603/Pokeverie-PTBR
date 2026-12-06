package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.NeuterButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Cobbreeding 2.2.2 adds a new neuter button to the Info tab every frame and never removes it.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.screens.info.InfoWidget", remap = false)
abstract class CobbreedingInfoWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), require = 0)
    private void pokeveriePtBr$dropPerFrameButtons(CallbackInfo callback) {
        NeuterButton.removeFromInfoTab(this);
    }
}
