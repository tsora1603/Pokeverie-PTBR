package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.Economia;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lojas de Lapilaz (Pokéverie Core): todos os itens custam o dobro (Economia.LOJAS_LAPILAZ). Vale para
 * os vendedores da cidade, o mercado clandestino (e a tabela de chances dele), a creche e a pousada; o
 * Bilhete de Troca Surpresa do Centro Pokémon custa Economia.BILHETE_TROCA. A loja de Kitakami, que reaproveita as de remédios e de Poké Bolas, fica como era.
 * Fora o mercado clandestino, as lojas são montadas de novo sempre que o vendedor carrega, então os
 * preços novos valem também nos mundos que já existiam.
 */
@Pseudo
@Mixin(targets = "com.p1nero.pokeverie.entity.merchant.PokeverieMerchantShops", remap = false)
abstract class LojasLapilazMixin {
    private static final String OFERTA_ID =
        "Lcom/p1nero/pokeverie/entity/merchant/PokeverieMerchantShops;offer(Ljava/lang/String;I)Lfr/harmex/cobbledollars/common/api/shop/Offer;";
    private static final String OFERTA_ITEM =
        "Lcom/p1nero/pokeverie/entity/merchant/PokeverieMerchantShops;offer(Lnet/minecraft/world/item/Item;I)Lfr/harmex/cobbledollars/common/api/shop/Offer;";

    @ModifyArg(method = {"medicineShop", "pokeBallShop", "foodShop", "pokemonFoodShop", "smartphoneShop",
        "experienceShop", "safariShop", "hoopaShop", "berryShop", "blacksmithShop", "arcadeShop",
        "trainerHomeWaystoneShop"}, index = 1, require = 0,
        at = @At(value = "INVOKE", target = OFERTA_ID))
    private static int pokeverieAjustes$dobro(int preco) {
        return Economia.KITAKAMI.get() ? preco : preco * Economia.LOJAS_LAPILAZ;
    }

    /** Bilhete de Troca Surpresa do Centro Pokémon: preço fixo (era 2.000). */
    @ModifyArg(method = "wonderTradeTicketShop", index = 1, require = 0, at = @At(value = "INVOKE", target = OFERTA_ID))
    private static int pokeverieAjustes$bilheteTroca(int preco) {
        return Economia.BILHETE_TROCA;
    }

    @ModifyArg(method = "createDaycareSizeShop", index = 1, require = 0, at = @At(value = "INVOKE", target = OFERTA_ITEM))
    private static int pokeverieAjustes$dobroCreche(int preco) {
        return preco * Economia.LOJAS_LAPILAZ;
    }

    /** Itens do mercado clandestino e da tabela de chances: o preço já nasce dobrado. */
    @ModifyVariable(method = "item", at = @At("HEAD"), argsOnly = true, require = 0)
    private static int pokeverieAjustes$dobroMercado(int preco) {
        return preco * Economia.LOJAS_LAPILAZ;
    }

    @Inject(method = "kitakamiShop", at = @At("HEAD"), require = 0)
    private static void pokeverieAjustes$kitakamiInicio(CallbackInfoReturnable<Object> cir) {
        Economia.KITAKAMI.set(true);
    }

    @Inject(method = "kitakamiShop", at = @At("RETURN"), require = 0)
    private static void pokeverieAjustes$kitakamiFim(CallbackInfoReturnable<Object> cir) {
        Economia.KITAKAMI.remove();
    }
}
