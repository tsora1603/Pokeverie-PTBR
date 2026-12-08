package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.FitText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Botões ORE do Pokéverie Core (loja e banco do CobbleDollars, entre outros): o rótulo mais largo que o botão
// era cortado ("Compr", "Vende"). Agora ele é desenhado inteiro, encolhido para caber (FitText).
@Mixin(targets = "com.p1nero.pokeverie.client.ui.ore.OreTheme", remap = false)
abstract class OreButtonTextMixin {
    @Unique
    private static final String BUTTON = "button(Lnet/minecraft/client/gui/GuiGraphics;IIIILnet/minecraft/network/chat/Component;ZZZ)V";
    @Unique
    private static final String DRAW = "Lnet/minecraft/client/gui/GuiGraphics;drawCenteredString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V";

    @ModifyArg(method = BUTTON, index = 1, require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/Font;substrByWidth(Lnet/minecraft/network/chat/FormattedText;I)Lnet/minecraft/network/chat/FormattedText;"))
    private static int pokeveriePtBr$keepWholeLabel(int width) {
        return Integer.MAX_VALUE;
    }

    @Inject(method = BUTTON, require = 0, at = @At(value = "INVOKE", target = DRAW))
    private static void pokeveriePtBr$fitLabel(GuiGraphics graphics, int x, int y, int width, int height, Component label,
                                               boolean active, boolean hovered, boolean primary, CallbackInfo callback) {
        FitText.begin(graphics, label, x, y, width, height);
    }

    @Inject(method = BUTTON, require = 0, at = @At(value = "INVOKE", target = DRAW, shift = At.Shift.AFTER))
    private static void pokeveriePtBr$restore(GuiGraphics graphics, int x, int y, int width, int height, Component label,
                                              boolean active, boolean hovered, boolean primary, CallbackInfo callback) {
        FitText.end(graphics);
    }
}
