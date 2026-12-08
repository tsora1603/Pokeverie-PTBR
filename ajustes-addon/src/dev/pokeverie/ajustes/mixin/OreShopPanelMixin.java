package dev.pokeverie.ajustes.mixin;

import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Fundo ORE do Pokéverie Core na loja do CobbleDollars:
// - a moldura do campo de quantidade começava dentro da do item selecionado (x 35 contra 2 + 36) e vai 4 px
//   para a direita, junto com o campo e as setas (ShopScreenLayoutMixin);
// - o rótulo "Inventário" ficava na altura do preço e do botão de comprar, que o escondiam, sem espaço
//   acima dos espaços do inventário, e deixa de ser desenhado.
@Mixin(targets = "com.p1nero.pokeverie.client.ui.ore.NativePanels", remap = false)
abstract class OreShopPanelMixin {
    // O mesmo deslocamento de ShopScreenLayoutMixin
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
