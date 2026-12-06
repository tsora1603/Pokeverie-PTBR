package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.StructureTexts;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Translates the English signs of structures when they load; see {@link StructureTexts}. */
@Mixin(value = SignBlockEntity.class, remap = false)
abstract class StructureSignMixin {
    @Shadow
    private SignText frontText;
    @Shadow
    private SignText backText;

    @Inject(method = "loadAdditional(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V",
        at = @At("RETURN"), require = 0)
    private void pokeveriePtBr$translateSign(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo callback) {
        frontText = StructureTexts.translateSign(frontText);
        backText = StructureTexts.translateSign(backText);
    }
}
