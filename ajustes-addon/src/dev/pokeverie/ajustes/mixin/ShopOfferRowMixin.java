package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Loja do CobbleDollars: o ícone de 16 px da oferta fica 1 px abaixo do topo da linha de 18 px, mas o estilo
// ORE do Pokéverie Core desenha a linha com só 15 px (de top a top + 15), e o ícone ficava baixo e passava da
// caixa. Sobe 1 px, centrado na caixa.
@Mixin(targets = "fr.harmex.cobbledollars.common.client.gui.screen.widget.OfferListWidget$OfferEntry", remap = false)
abstract class ShopOfferRowMixin {
    @ModifyArg(method = "render", index = 2, require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V"))
    private int pokeverieAjustes$iconY(int y) {
        return y - 1;
    }

    @ModifyArg(method = "render", index = 3, require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"))
    private int pokeverieAjustes$countY(int y) {
        return y - 1;
    }
}
