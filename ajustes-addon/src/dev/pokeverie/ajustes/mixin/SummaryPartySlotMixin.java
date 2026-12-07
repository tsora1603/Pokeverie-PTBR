package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.cobblemon.mod.common.pokemon.Pokemon;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lista do time no resumo: com sprites 2D, o Pokémon ganha atrás de si o mesmo
 * quadro escuro do retrato da barra lateral do time. O quadro entra logo depois
 * da moldura do espaço, embaixo da Poké Ball, do status e do sprite, que é
 * encaixado no quadro (PokemonSprites.prepare). O Pokémon aberto no resumo pula
 * como nos jogos de GBA.
 */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.PartySlotWidget", remap = false)
abstract class SummaryPartySlotMixin {
    @Unique
    private static final int pokeverieAjustes$DARK = 0xFF2F2F2F;
    @Unique
    private static final String pokeverieAjustes$BLITK = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk$default(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/ResourceLocation;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZFILjava/lang/Object;)V";

    @Unique
    private boolean pokeverieAjustes$occupied;

    @Shadow
    @Final
    private Summary summary;

    @Shadow
    @Final
    private Pokemon pokemon;

    @Inject(method = "renderWidget", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$enter(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        PokemonSprites.enterSummarySlot();
        try {
            Pokemon open = summary.getSelectedPokemon$common();
            boolean selected = pokemon != null && open != null && Objects.equals(open.getUuid(), pokemon.getUuid());
            PokemonSprites.selected(selected, PokemonSprites.SUMMARY_PX_PER_UNIT);
        } catch (RuntimeException ignored) {
            // sem resumo aberto: sem pulo
        }
    }

    @Inject(method = "renderWidget", require = 0, at = @At("RETURN"))
    private void pokeverieAjustes$exit(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        PokemonSprites.exitSummarySlot();
    }

    // A primeira textura desenhada é a moldura do espaço: a "empty" quando não há Pokémon
    @ModifyArg(method = "renderWidget", require = 0, index = 1,
        at = @At(value = "INVOKE", ordinal = 0, target = pokeverieAjustes$BLITK))
    private ResourceLocation pokeverieAjustes$slotTexture(ResourceLocation texture) {
        pokeverieAjustes$occupied = !texture.getPath().endsWith("_empty.png");
        return texture;
    }

    @Inject(method = "renderWidget", require = 0,
        at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER, target = pokeverieAjustes$BLITK))
    private void pokeverieAjustes$portrait(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        if (!pokeverieAjustes$occupied || !PokemonSprites.active()) {
            return;
        }
        AbstractWidget slot = (AbstractWidget) (Object) this;
        int x = slot.getX();
        int y = slot.getY();
        context.fill(x + 4, y + 3, x + 21, y + 17, pokeverieAjustes$DARK);
        context.fill(x + 3, y + 4, x + 22, y + 16, pokeverieAjustes$DARK);
    }
}
