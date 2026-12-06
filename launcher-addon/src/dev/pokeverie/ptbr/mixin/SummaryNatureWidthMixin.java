package dev.pokeverie.ptbr.mixin;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.screens.info.InfoBlockWidget", remap = false)
abstract class SummaryNatureWidthMixin {
    // The info panel is 134 px wide; values start at x=53 and need a 5 px right margin.
    @Unique
    private static final int NATURE_VALUE_WIDTH = 134 - 53 - 5;

    @ModifyArgs(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/render/RenderHelperKt;drawScaledText$default(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/chat/MutableComponent;Ljava/lang/Number;Ljava/lang/Number;FLjava/lang/Number;IIZZLjava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Object;)V"))
    private void pokeveriePtBr$fitNatureText(Args args) {
        MutableComponent text = args.get(2);
        if (text.getContents() instanceof TranslatableContents translated
            && translated.getKey().startsWith("cobblemon.nature.")) {
            args.set(7, NATURE_VALUE_WIDTH);
            // The Kotlin default-argument mask would otherwise discard maxCharacterWidth.
            args.set(13, ((int) args.get(13)) & ~(1 << 7));
        }
    }
}
