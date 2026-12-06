package dev.pokeverie.ptbr.mixin;

import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Pokéverie Core names its CobbleDollars shop categories in Chinese, and CobbleDollars draws
// the name as a literal string. Look the name up in the language files before drawing it.
@Mixin(targets = "fr.harmex.cobbledollars.common.client.gui.screen.widget.CategoryListWidget$CategoryEntry", remap = false)
abstract class ShopCategoryNameMixin {
    @Unique
    private static final String KEY_PREFIX = "pokeverie_ptbr.shop_category.";

    @Unique
    private static String pokeveriePtBr$translate(String name) {
        if (name == null) {
            return null;
        }
        return Language.getInstance().getOrDefault(KEY_PREFIX + name, name);
    }

    @ModifyArg(method = "render", index = 1, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I"))
    private String pokeveriePtBr$translateDrawnName(String name) {
        return pokeveriePtBr$translate(name);
    }

    @ModifyArg(method = "getNarration()Lnet/minecraft/network/chat/MutableComponent;", index = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private String pokeveriePtBr$translateNarratedName(String name) {
        return pokeveriePtBr$translate(name);
    }
}
