package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.MoveSwapTiles;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Lista de troca de golpes do Cobblemon: esconde do Cobblemon Party Extras o golpe de cada espaço logo
// antes de desenhá-lo, para o Cobblemon desenhar o próprio cartão (MoveSwapTiles).
@Mixin(targets = "net.minecraft.client.gui.components.AbstractSelectionList", remap = false)
abstract class MoveSwapListMixin {
    @Inject(method = "renderItem(Lnet/minecraft/client/gui/GuiGraphics;IIFIIIII)V", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$hideMove(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, int index,
                                        int left, int top, int width, int height, CallbackInfo callback) {
        MoveSwapTiles.beforeItem(this, index);
    }

    @Inject(method = "renderItem(Lnet/minecraft/client/gui/GuiGraphics;IIFIIIII)V", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$restoreMove(CallbackInfo callback) {
        MoveSwapTiles.restore();
    }
}
