package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

// Cabeçalho da Pokédex: o número fica em x + 3 e o nome da espécie em x + 26. Com a fonte TrueType do Modern UI,
// os quatro dígitos em negrito passam desse espaço e invadem o nome; o número encolhe só quando não cabe.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonNameWidget", remap = false)
abstract class PokedexNumberWidthMixin {
    @Unique
    private static final int NUMBER_WIDTH = 26 - 3 - 2;

    @ModifyArgs(method = "renderWidget", require = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcom/cobblemon/mod/common/client/render/RenderHelperKt;drawScaledText$default(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/chat/MutableComponent;Ljava/lang/Number;Ljava/lang/Number;FLjava/lang/Number;IIZZLjava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Object;)V"))
    private void pokeverieAjustes$fitNumber(Args args) {
        args.set(7, NUMBER_WIDTH);
        // Sem isso, a máscara de argumentos padrão do Kotlin descartaria o maxCharacterWidth
        args.set(13, ((int) args.get(13)) & ~(1 << 7));
    }
}
