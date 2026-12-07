package dev.pokeverie.ajustes.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Loot Balls (Cobbleloots) fora do radar do Xaero: o minimapa e o mapa-múndi
// usam as mesmas listas, então nenhum dos dois mostra onde elas estão.
@Mixin(targets = "xaero.hud.minimap.radar.state.RadarList", remap = false)
abstract class LootBallRadarMixin {
    @Unique
    private static final ResourceLocation pokeverieAjustes$LOOT_BALL =
        ResourceLocation.fromNamespaceAndPath("cobbleloots", "loot_ball");

    @Inject(method = "add(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void pokeverieAjustes$hideLootBalls(Entity entity, CallbackInfoReturnable<Boolean> callback) {
        if (pokeverieAjustes$LOOT_BALL.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
            callback.setReturnValue(false);
        }
    }
}
