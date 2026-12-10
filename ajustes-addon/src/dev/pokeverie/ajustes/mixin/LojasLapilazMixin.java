package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.Economia;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Lojas de experiência e de celulares de Lapilaz (Pokéverie Core): todos os itens custam o triplo
 * (Economia.LOJAS_LAPILAZ). Essas lojas são montadas de novo sempre que o vendedor carrega, então os
 * preços novos valem também nos mundos que já existiam.
 */
@Pseudo
@Mixin(targets = "com.p1nero.pokeverie.entity.merchant.PokeverieMerchantShops", remap = false)
abstract class LojasLapilazMixin {
    @ModifyArg(method = {"experienceShop", "smartphoneShop"}, index = 1, require = 0, at = @At(value = "INVOKE",
        target = "Lcom/p1nero/pokeverie/entity/merchant/PokeverieMerchantShops;offer(Ljava/lang/String;I)Lfr/harmex/cobbledollars/common/api/shop/Offer;"))
    private static int pokeverieAjustes$triplo(int preco) {
        return preco * Economia.LOJAS_LAPILAZ;
    }
}
