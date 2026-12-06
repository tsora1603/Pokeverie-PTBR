package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// CobbleDollars draws an offer's 16 px icon 1 px below the top of its 18 px row. Pokéverie Core's
// ORE style draws the row only 15 px tall (top to top + 15), so the icon sat low and ran past the
// bottom of the box. Draw it 1 px higher, centered in the box.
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
