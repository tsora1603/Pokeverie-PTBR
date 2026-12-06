package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// CobbleDollars writes a category name 3 px below the top of its 13 px row. Pokéverie Core's ORE
// style draws the row only 10 px tall (top - 1 to top + 9), so the name runs 2 px past the bottom of
// the box. Draw the row's contents 2 px higher.
@Mixin(targets = "fr.harmex.cobbledollars.common.client.gui.screen.widget.CategoryListWidget$CategoryEntry", remap = false)
abstract class ShopCategoryRowMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private int pokeverieAjustes$textTop(int top) {
        return top - 2;
    }
}
