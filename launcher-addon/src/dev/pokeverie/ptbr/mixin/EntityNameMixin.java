package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.EntityNames;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nomes fixos em inglês que as estruturas dão aos NPCs, traduzidos ao carregar (EntityNames). */
@Mixin(value = Entity.class, remap = false)
abstract class EntityNameMixin {
    @Inject(method = "load(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"), require = 0)
    private void pokeveriePtBr$translateName(CompoundTag tag, CallbackInfo callback) {
        EntityNames.translate((Entity) (Object) this);
    }
}
