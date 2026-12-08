package dev.pokeverie.ptbr.mixin;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

// Aba de informações do resumo: a natureza em português ("Ingênua (↑Spd ↓Sp.D)") passa do painel; o texto
// encolhe quando não cabe.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.screens.info.InfoBlockWidget", remap = false)
abstract class SummaryNatureWidthMixin {
    // O painel tem 134 px; os valores começam em x = 53, com 5 px de margem à direita
    @Unique
    private static final int NATURE_VALUE_WIDTH = 134 - 53 - 5;

    @ModifyArgs(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/render/RenderHelperKt;drawScaledText$default(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/chat/MutableComponent;Ljava/lang/Number;Ljava/lang/Number;FLjava/lang/Number;IIZZLjava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Object;)V"))
    private void pokeveriePtBr$fitNatureText(Args args) {
        MutableComponent text = args.get(2);
        if (text.getContents() instanceof TranslatableContents translated
            && translated.getKey().startsWith("cobblemon.nature.")) {
            args.set(7, NATURE_VALUE_WIDTH);
            // Sem isso, a máscara de argumentos padrão do Kotlin descartaria o maxCharacterWidth
            args.set(13, ((int) args.get(13)) & ~(1 << 7));
        }
    }
}
