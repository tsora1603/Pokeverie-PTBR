package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.gui.pc.StorageWidget;
import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * PC: o sprite do Pokémon sob o mouse pula como o selecionado no time; o
 * Pokémon pego para mover não pula. A setinha sobre o espaço fica alinhada aos
 * pixels da tela: no sobe-desce ela anda meio pixel da interface, e com a escala
 * ímpar a borda de baixo caía no meio de um pixel e repetia a primeira linha da
 * textura (a linha branca embaixo da seta).
 */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pc.StorageSlot", remap = false)
abstract class PcSlotBobMixin {
    @Unique
    private static final String pokeverieAjustes$BLITK = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;blitk$default(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/ResourceLocation;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;Ljava/lang/Number;ZFILjava/lang/Object;)V";
    /** A setinha é desenhada em escala 0,5. */
    @Unique
    private static final double pokeverieAjustes$POINTER_SCALE = 0.5;

    @Shadow
    @Final
    private StorageWidget parent;

    @Shadow
    public abstract boolean isHovered(int mouseX, int mouseY);

    @Shadow
    protected abstract boolean isSlotSelected();

    // O espaço pego para mover (GrabbedStorageSlot) desenha por conta própria e não passa por aqui
    @Inject(method = "renderWidget", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$enter(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        boolean bob = false;
        try {
            bob = !isSlotSelected() && parent.getGrabbedSlot() == null && isHovered(mouseX, mouseY);
        } catch (RuntimeException | LinkageError ignored) {
            // outra versão do PC: sem pulo
        }
        PokemonSprites.hovered(bob);
    }

    @Inject(method = "renderWidget", require = 0, at = @At("RETURN"))
    private void pokeverieAjustes$exit(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        PokemonSprites.hovered(false);
    }

    // Sexto desenho do renderSlot: a setinha (selectPointerResource)
    @ModifyArg(method = "renderSlot", require = 0, index = 3,
        at = @At(value = "INVOKE", ordinal = 5, target = pokeverieAjustes$BLITK))
    private Number pokeverieAjustes$pointerY(Number y) {
        double scale = Minecraft.getInstance().getWindow().getGuiScale();
        if (!(scale > 0)) {
            return y;
        }
        double pixels = y.doubleValue() * pokeverieAjustes$POINTER_SCALE * scale;
        return (float) (Math.round(pixels) / scale / pokeverieAjustes$POINTER_SCALE);
    }
}
