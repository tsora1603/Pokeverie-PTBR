package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.Economia;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aldeões (CobbleDollars Villagers Overhaul): as trocas em que o aldeão compra itens por
 * esmeraldas pagavam 750 CobbleDollars por esmeralda, direto no saldo. Gravetos, papel ou
 * melancia viravam dinheiro sem limite. Essas ofertas saem da aba de venda; comprar dos
 * aldeões continua igual. O banco não passa por aqui.
 */
@Pseudo
@Mixin(targets = "nl.streats1.cobbledollarsvillagersoverhaul.network.ShopOfferAssembler", remap = false)
abstract class VillagerSellMixin {
    @Inject(method = "sellOffers", at = @At("RETURN"), cancellable = true)
    private static void pokeverieAjustes$semVenda(List<?> allOffers, CallbackInfoReturnable<List<?>> cir) {
        cir.setReturnValue(new ArrayList<>());
    }

    @Inject(method = {"buildOfferLists", "buildDatapackOffers"}, at = @At("HEAD"))
    private static void pokeverieAjustes$marca(List<?> allOffers, List<?> buyOut, List<?> sellOut, CallbackInfo ci) {
        Economia.VENDA_ANTES.set(sellOut.size());
    }

    @Inject(method = {"buildOfferLists", "buildDatapackOffers"}, at = @At("TAIL"))
    private static void pokeverieAjustes$tira(List<?> allOffers, List<?> buyOut, List<?> sellOut, CallbackInfo ci) {
        Integer antes = Economia.VENDA_ANTES.get();
        Economia.VENDA_ANTES.remove();
        if (antes != null && sellOut.size() > antes) {
            sellOut.subList(antes, sellOut.size()).clear();
        }
    }
}
