package dev.pokeverie.ajustes.mixin;

import com.catchrate.api.CatchRateModifierResult;
import dev.pokeverie.ajustes.CapturaHud;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Catch Rate Display: os pesos do pack entram na lista de modificadores (e no cálculo). */
@Pseudo
@Mixin(targets = "com.catchrate.ExternalCatchRateModifiers", remap = false)
abstract class CatchRateModificadoresMixin {
    @Inject(method = "collect", at = @At("RETURN"), cancellable = true)
    private void pokeverieAjustes$pesos(Player player, CallbackInfoReturnable<List<CatchRateModifierResult>> cir) {
        if (player == null || !CapturaHud.calculando()) {
            return;
        }
        List<CatchRateModifierResult> extras = CapturaHud.modificadores();
        if (!extras.isEmpty()) {
            List<CatchRateModifierResult> lista = new ArrayList<>(cir.getReturnValue());
            lista.addAll(extras);
            cir.setReturnValue(lista);
        }
    }
}
