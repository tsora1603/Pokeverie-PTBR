package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.CapturaHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Catch Rate Display: a porcentagem final passa a contar a captura crítica, as tentativas
 * extras das insígnias e a captura garantida (pingente, correntes vermelhas).
 */
@Pseudo
@Mixin(targets = "com.catchrate.CatchRateFormula", remap = false)
abstract class CatchRateFormulaMixin {
    @Inject(method = "modifiedRateToPercentage", at = @At("HEAD"), cancellable = true)
    private void pokeverieAjustes$porcentagem(float modifiedCatchRate, CallbackInfoReturnable<Float> cir) {
        if (CapturaHud.calculando()) {
            cir.setReturnValue(CapturaHud.porcentagem(modifiedCatchRate));
        }
    }

    @Inject(method = "isGuaranteedByFormula", at = @At("HEAD"), cancellable = true)
    private void pokeverieAjustes$garantida(float modifiedCatchRate, CallbackInfoReturnable<Boolean> cir) {
        if (CapturaHud.calculando() && CapturaHud.garantida()) {
            cir.setReturnValue(true);
        }
    }
}
