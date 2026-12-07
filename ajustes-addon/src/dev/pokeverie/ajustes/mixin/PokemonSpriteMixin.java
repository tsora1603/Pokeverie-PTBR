package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.render.SpriteType;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository;
import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Os menus do Cobblemon pedem um sprite antes de desenhar o modelo 3D
// (drawProfilePokemon e drawPosablePortrait): devolve o do E19 quando houver.
@Mixin(targets = "com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository", remap = false)
abstract class PokemonSpriteMixin {
    @Inject(method = "getSprite", at = @At("RETURN"), cancellable = true, require = 0)
    private void pokeverieAjustes$sprite2d(ResourceLocation species, PosableState state, SpriteType type,
                                           CallbackInfoReturnable<ResourceLocation> callback) {
        if (callback.getReturnValue() != null) {
            return;
        }
        try {
            ResourceLocation texture = ((VaryingModelRepository) (Object) this).getTexture(species, state);
            ResourceLocation sprite = PokemonSprites.sprite(species, texture, state.getCurrentAspects());
            if (sprite != null) {
                callback.setReturnValue(sprite);
            }
        } catch (RuntimeException ignored) {
            // sem variação para esse estado: fica o modelo 3D
        }
    }
}
