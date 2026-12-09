package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.TrocaSurpresa;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Troca Surpresa: renova a fila uma vez por mundo, com as chances novas (TrocaSurpresa). */
@Mixin(targets = "maxigregrze.cobblesafari.wondertrade.WonderTradeService", remap = false)
abstract class WonderTradeStartMixin {
    @Inject(method = "onServerStarted", require = 0, at = @At("TAIL"))
    private static void pokeverieAjustes$renewPool(MinecraftServer server, CallbackInfo callback) {
        TrocaSurpresa.renewPoolOnce(server);
    }
}
