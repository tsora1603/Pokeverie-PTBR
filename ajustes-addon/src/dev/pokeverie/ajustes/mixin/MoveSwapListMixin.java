package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.MoveSwapTiles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Hides the move of each slot of Cobblemon's move swap list from Cobblemon Party Extras right before
// the slot is drawn, so Cobblemon draws its own card (see MoveSwapTiles).
@Mixin(targets = "net.minecraft.client.gui.components.AbstractSelectionList", remap = false)
abstract class MoveSwapListMixin {
    @Inject(method = "renderItem(Lnet/minecraft/client/gui/GuiGraphics;IIFIIIII)V", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$hideMove(@Coerce Object graphics, int mouseX, int mouseY, float partialTick, int index,
                                        int left, int top, int width, int height, CallbackInfo callback) {
        MoveSwapTiles.beforeItem(this, index);
    }

    @Inject(method = "renderItem(Lnet/minecraft/client/gui/GuiGraphics;IIFIIIII)V", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$restoreMove(CallbackInfo callback) {
        MoveSwapTiles.restore();
    }
}
