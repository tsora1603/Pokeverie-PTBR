package dev.pokeverie.ajustes.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.pokeverie.ajustes.UnknownPokemon;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Minimapa do Xaero: Pokémon de espécie ainda não vista em batalha aparecem só com o ícone, sem nome.
@Mixin(targets = "xaero.hud.minimap.radar.render.element.RadarRenderer", remap = false)
abstract class UnknownPokemonRadarMixin {
    @Inject(method = "renderLabel", at = @At("HEAD"), cancellable = true, require = 0)
    private void pokeverieAjustes$hideUnknownName(Entity entity, Entity renderEntity, boolean name,
            double optionalScale, PoseStack poseStack, CallbackInfo callback) {
        if (name && UnknownPokemon.unknown(entity)) {
            callback.cancel();
        }
    }
}
