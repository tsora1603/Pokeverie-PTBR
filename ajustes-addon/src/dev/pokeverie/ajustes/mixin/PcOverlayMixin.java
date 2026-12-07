package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PcOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Grade do PC com borda (pacotes antigos): a borda vai para fora da área dos espaços. */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pc.StorageWidget", remap = false)
abstract class PcOverlayMixin {
    @ModifyArgs(method = "renderWidget", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk$default(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/ResourceLocation;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZFILjava/lang/Object;)V"))
    private void pokeverieAjustes$overlayBorder(Args args) {
        int border = PcOverlay.border();
        if (border == 0 || !PcOverlay.TEXTURE.equals(args.get(1))) {
            return;
        }
        Number x = args.get(2);
        Number y = args.get(3);
        Number height = args.get(4);
        Number width = args.get(5);
        args.set(2, x.intValue() - border);
        args.set(3, y.intValue() - border);
        args.set(4, height.intValue() + 2 * border);
        args.set(5, width.intValue() + 2 * border);
    }
}
