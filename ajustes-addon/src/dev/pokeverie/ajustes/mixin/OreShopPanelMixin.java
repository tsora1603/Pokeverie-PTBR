package dev.pokeverie.ajustes.mixin;

import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Pokéverie Core's ORE background of the CobbleDollars shop:
// - the amount field's frame starts inside the frame of the selected item (x 35 against 2 + 36),
//   so it moves 4 px right, with the field and its arrows (ShopScreenLayoutMixin);
// - the "Inventory" label sits at the height of the price and the buy button, which hide it,
//   with no room left above the slots, so it is not drawn.
@Mixin(targets = "com.p1nero.pokeverie.client.ui.ore.NativePanels", remap = false)
abstract class OreShopPanelMixin {
    // Same shift as ShopScreenLayoutMixin.
    @Unique
    private static final int AMOUNT_SHIFT = 4;

    @ModifyArg(method = "shop", index = 1, require = 0, at = @At(value = "INVOKE", ordinal = 5,
        target = "Lcom/p1nero/pokeverie/client/ui/ore/OreTheme;well(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"))
    private static int pokeverieAjustes$amountFrameX(int x) {
        return x + AMOUNT_SHIFT;
    }

    @ModifyArg(method = "shop", index = 1, require = 0, at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"))
    private static Component pokeverieAjustes$hideInventoryLabel(Component label) {
        return Component.empty();
    }
}
