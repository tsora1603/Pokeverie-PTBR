package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

// The Pokédex header draws the number at x+3 and the species name at x+26. With Modern UI's
// TrueType font the four bold digits are wider than that box and run into the name, so the
// number is shrunk only when it does not fit.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonNameWidget", remap = false)
abstract class PokedexNumberWidthMixin {
    @Unique
    private static final int NUMBER_WIDTH = 26 - 3 - 2;

    @ModifyArgs(method = "renderWidget", require = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcom/cobblemon/mod/common/client/render/RenderHelperKt;drawScaledText$default(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/chat/MutableComponent;Ljava/lang/Number;Ljava/lang/Number;FLjava/lang/Number;IIZZLjava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Object;)V"))
    private void pokeverieAjustes$fitNumber(Args args) {
        args.set(7, NUMBER_WIDTH);
        // The Kotlin default-argument mask would otherwise discard maxCharacterWidth.
        args.set(13, ((int) args.get(13)) & ~(1 << 7));
    }
}
