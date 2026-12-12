package dev.pokeverie.ajustes.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// O minimapa e o mapa-múndi do Xaero compartilham as listas do radar.
@Mixin(targets = "xaero.hud.minimap.radar.state.RadarList", remap = false)
abstract class RadarEntityFilterMixin {
    @Unique
    private static final ResourceLocation pokeverieAjustes$LOOT_BALL =
        ResourceLocation.fromNamespaceAndPath("cobbleloots", "loot_ball");

    @Inject(method = "add(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void pokeverieAjustes$hideDecorationAndLootBalls(Entity entity, CallbackInfoReturnable<Boolean> callback) {
        // HangingEntity inclui quadros e molduras, inclusive as molduras com saque do Lootr.
        if (entity instanceof HangingEntity || entity instanceof ArmorStand || entity instanceof Display
            || entity instanceof FallingBlockEntity
            || pokeverieAjustes$LOOT_BALL.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
            callback.setReturnValue(false);
        }
    }
}
