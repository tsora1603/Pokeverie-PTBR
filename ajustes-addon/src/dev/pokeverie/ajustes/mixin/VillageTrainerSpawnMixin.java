package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.VillageTrainers;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// RCT's TrainerSpawner.canSpawnFor(player, noOrigin, globalChance, globalChanceMin) decides whether a
// trainer may spawn for a player: below the player's cap (maxCountPl) and by a random roll on a chance
// that shrinks from globalChance to globalChanceMin as the player's trainers fill the cap. Near a
// village, raise both chances and set the village cap; anywhere, refuse once the area around the
// player is full (see VillageTrainers). Runs on the server thread only.
@Mixin(targets = "com.gitlab.srcmc.rctmod.api.service.TrainerSpawner", remap = false)
abstract class VillageTrainerSpawnMixin {
    @Unique
    private static final String CAN_SPAWN = "canSpawnFor(Lnet/minecraft/world/entity/player/Player;ZDD)Z";
    @Unique
    private static final String SPAWN_COUNT = "Lcom/gitlab/srcmc/rctmod/api/service/TrainerSpawner;getSpawnCount(Ljava/util/UUID;)I";
    @Unique
    private static boolean pokeverieAjustes$village;

    @Inject(method = CAN_SPAWN, at = @At("HEAD"), cancellable = true, require = 0)
    private void pokeverieAjustes$checkVillage(Player player, boolean noOrigin, double chance, double chanceMin,
                                              CallbackInfoReturnable<Boolean> callback) {
        pokeverieAjustes$village = VillageTrainers.inVillage(player);
        // noOrigin: spawns by command or by other mods, not RCT's own spawning
        if (!noOrigin && VillageTrainers.crowded(player, pokeverieAjustes$village)) {
            callback.setReturnValue(false);
        }
    }

    @ModifyVariable(method = CAN_SPAWN, argsOnly = true, ordinal = 0, require = 0,
        at = @At(value = "INVOKE", target = SPAWN_COUNT))
    private double pokeverieAjustes$chance(double chance) {
        return pokeverieAjustes$village ? Math.min(1.0, chance * VillageTrainers.CHANCE_FACTOR) : chance;
    }

    @ModifyVariable(method = CAN_SPAWN, argsOnly = true, ordinal = 1, require = 0,
        at = @At(value = "INVOKE", target = SPAWN_COUNT))
    private double pokeverieAjustes$chanceMin(double chanceMin) {
        return pokeverieAjustes$village ? Math.min(1.0, chanceMin * VillageTrainers.CHANCE_FACTOR) : chanceMin;
    }

    @ModifyVariable(method = CAN_SPAWN, name = "maxCountPl", require = 0, at = @At("STORE"))
    private int pokeverieAjustes$cap(int cap) {
        return pokeverieAjustes$village && cap > 0 ? VillageTrainers.VILLAGE_AREA_LIMIT : cap;
    }
}
