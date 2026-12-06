package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Moves the amount field of the CobbleDollars shop and its two arrows 4 px right, out of the frame
// of the selected item that Pokéverie Core draws (see OreShopPanelMixin).
@Mixin(targets = "fr.harmex.cobbledollars.common.client.gui.screen.ShopScreen", remap = false)
abstract class ShopScreenLayoutMixin {
    @Unique
    private static final int AMOUNT_SHIFT = 4;

    // init() builds six EditBoxes; the sixth is the amount to buy.
    @ModifyArg(method = "init", index = 1, require = 0, at = @At(value = "INVOKE", ordinal = 5,
        target = "Lnet/minecraft/client/gui/components/EditBox;<init>(Lnet/minecraft/client/gui/Font;IIIILnet/minecraft/network/chat/Component;)V"))
    private int pokeverieAjustes$amountBoxX(int x) {
        return x + AMOUNT_SHIFT;
    }

    @ModifyArg(method = "init", index = 0, require = 0, at = @At(value = "INVOKE",
        target = "Lfr/harmex/cobbledollars/common/client/gui/screen/widget/AmountButton;<init>(IIZLnet/minecraft/client/gui/components/Button$OnPress;)V"))
    private int pokeverieAjustes$amountArrowX(int x) {
        return x + AMOUNT_SHIFT;
    }
}
