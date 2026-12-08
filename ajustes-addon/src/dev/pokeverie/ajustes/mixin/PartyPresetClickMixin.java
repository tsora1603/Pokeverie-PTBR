package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PartyPresetClicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Equipes salvas do Party Extras no resumo (PartyPresetClicks). Prioridade acima da do Party Extras e do
// Move Filter (1000), para ver o mouseClicked que ficou.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.Summary", priority = 1100, remap = false)
abstract class PartyPresetClickMixin {
    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void pokeverieAjustes$presetPanelClick(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (PartyPresetClicks.handle(this, x, y, button)) {
            cir.setReturnValue(true);
        }
    }
}
