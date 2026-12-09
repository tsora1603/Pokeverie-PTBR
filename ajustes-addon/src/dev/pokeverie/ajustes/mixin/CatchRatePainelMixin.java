package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.CapturaHud;
import java.util.Collection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Catch Rate Display: linhas só informativas (garantia, tentativas extras) sem o "1.00x". */
@Pseudo
@Mixin(targets = "com.catchrate.client.CatchRateHudRenderer", remap = false)
abstract class CatchRatePainelMixin {
    @Redirect(method = "buildUnifiedPanel", at = @At(value = "INVOKE", target = "Ljava/util/Collection;add(Ljava/lang/Object;)Z"))
    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean pokeverieAjustes$texto(Collection textos, Object texto) {
        return textos.add(CapturaHud.textoModificador(texto));
    }
}
