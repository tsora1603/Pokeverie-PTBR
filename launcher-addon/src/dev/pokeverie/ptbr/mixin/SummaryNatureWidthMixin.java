package dev.pokeverie.ptbr.mixin;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

// Aba de informações do resumo: em português, a natureza ("Ingênua (↑Spd ↓Sp.D)") passa do painel e o
// rótulo "Habilidade" invade o valor ao lado; os dois encolhem quando não cabem.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.screens.info.InfoBlockWidget", remap = false)
abstract class SummaryNatureWidthMixin {
    // O painel tem 134 px; os valores começam em x = 53, com 5 px de margem à direita
    @Unique
    private static final int NATURE_VALUE_WIDTH = 134 - 53 - 5;
    // Os rótulos começam em x = 8, com 2 px até o valor
    @Unique
    private static final int LABEL_WIDTH = 53 - 8 - 2;

    @ModifyArgs(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/client/render/RenderHelperKt;drawScaledText$default(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/chat/MutableComponent;Ljava/lang/Number;Ljava/lang/Number;FLjava/lang/Number;IIZZLjava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Object;)V"))
    private void pokeveriePtBr$fitText(Args args) {
        MutableComponent text = args.get(2);
        if (!(text.getContents() instanceof TranslatableContents translated)) {
            return;
        }
        String key = translated.getKey();
        int width;
        if (key.startsWith("cobblemon.nature.")) {
            width = NATURE_VALUE_WIDTH;
        } else if (key.startsWith("cobblemon.ui.info.")) {
            width = LABEL_WIDTH;
        } else {
            return;
        }
        args.set(7, width);
        // Sem isso, a máscara de argumentos padrão do Kotlin descartaria o maxCharacterWidth
        args.set(13, ((int) args.get(13)) & ~(1 << 7));
    }
}
