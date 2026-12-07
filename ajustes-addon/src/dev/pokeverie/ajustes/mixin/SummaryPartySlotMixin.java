package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lista do time no resumo: com sprites 2D, o Pokémon ganha atrás de si o mesmo
 * quadro escuro do retrato da barra lateral do time.
 */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.PartySlotWidget", remap = false)
abstract class SummaryPartySlotMixin {
    @Unique
    private static final int pokeverieAjustes$DARK = 0xFF2F2F2F;

    // O primeiro pushPose só acontece quando o espaço tem um Pokémon, logo antes de desenhá-lo
    @Inject(method = "renderWidget", require = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
    private void pokeverieAjustes$portrait(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        if (!PokemonSprites.active()) {
            return;
        }
        AbstractWidget slot = (AbstractWidget) (Object) this;
        int x = slot.getX();
        int y = slot.getY();
        context.fill(x + 4, y + 3, x + 21, y + 17, pokeverieAjustes$DARK);
        context.fill(x + 3, y + 4, x + 22, y + 16, pokeverieAjustes$DARK);
    }
}
