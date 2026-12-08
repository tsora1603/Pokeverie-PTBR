package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.MoveSwapTiles;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Espaço da lista de troca de golpes: devolve o golpe onde o Cobblemon o lê pela primeira vez (depois de o
// Cobblemon Party Extras o ver escondido) e desenha os extras do Party Extras sobre o cartão (MoveSwapTiles).
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveSwapScreen$MoveSlot", remap = false)
abstract class MoveSwapSlotMixin {
    @Unique
    private static final String RENDER = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIZF)V";

    @Inject(method = RENDER, require = 0, at = @At(value = "FIELD", opcode = 180, ordinal = 0,
        target = "Lcom/cobblemon/mod/common/client/gui/summary/widgets/screens/moves/MoveSwapScreen$MoveSlot;move:Lcom/cobblemon/mod/common/api/moves/MoveTemplate;"))
    private void pokeverieAjustes$restoreMove(CallbackInfo callback) {
        MoveSwapTiles.restore();
    }

    @Inject(method = RENDER, at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$partyExtras(GuiGraphics graphics, int index, int top, int left, int width, int height,
                                           int mouseX, int mouseY, boolean hovered, float partialTick, CallbackInfo callback) {
        MoveSwapTiles.afterSlot(this, graphics, index, top, left, width, mouseX, mouseY, hovered);
    }
}
