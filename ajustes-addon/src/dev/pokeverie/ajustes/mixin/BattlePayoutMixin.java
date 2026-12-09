package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.Economia;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** CobbleDollars: dinheiro de vitória contra treinadores linear nos níveis (ver Economia). */
@Pseudo
@Mixin(targets = "fr.harmex.cobbledollars.common.utils.MiscUtilsKt", remap = false)
abstract class BattlePayoutMixin {
    @Inject(method = "calculateAndAwardCobbleDollars", at = @At("HEAD"), cancellable = true)
    private static void pokeverieAjustes$linear(ServerPlayer player, List<Integer> levels, CallbackInfo ci) {
        if (Economia.pagarBatalha(player, levels)) {
            ci.cancel();
        }
    }
}
