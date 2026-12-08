package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Loja do CobbleDollars: o nome da categoria fica 3 px abaixo do topo da linha de 13 px, mas o estilo ORE do
// Pokéverie Core desenha a linha com só 10 px (de top - 1 a top + 9), e o nome passava 2 px da caixa. O
// conteúdo da linha sobe 2 px.
@Mixin(targets = "fr.harmex.cobbledollars.common.client.gui.screen.widget.CategoryListWidget$CategoryEntry", remap = false)
abstract class ShopCategoryRowMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private int pokeverieAjustes$textTop(int top) {
        return top - 2;
    }
}
