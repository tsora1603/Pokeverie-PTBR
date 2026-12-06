package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.StructureTexts;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Translates the English books and item names of structures when an item is read from NBT (chests,
 * lecterns, item frames, inventories); see {@link StructureTexts}.
 */
@Mixin(value = ItemStack.class, remap = false)
abstract class StructureItemMixin {
    @Inject(method = "parse(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/Tag;)Ljava/util/Optional;",
        at = @At("RETURN"), require = 0)
    private static void pokeveriePtBr$translateItem(HolderLookup.Provider registries, Tag tag,
                                                    CallbackInfoReturnable<Optional<ItemStack>> callback) {
        Optional<ItemStack> stack = callback.getReturnValue();
        if (stack != null) {
            stack.ifPresent(StructureTexts::translateStack);
        }
    }
}
