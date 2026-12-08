package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.VillageTrainers;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// TrainerSpawner.canSpawnFor(player, noOrigin, globalChance, globalChanceMin) do RCT decide se um
// treinador pode surgir para o jogador: abaixo do limite dele (maxCountPl) e por sorteio numa chance que
// cai de globalChance a globalChanceMin conforme o limite enche. Na vila, as duas chances sobem e vale
// o limite da vila; em qualquer lugar, recusa quando a área ao redor está cheia (VillageTrainers). Só
// na thread do servidor.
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
        // noOrigin: spawn por comando ou por outros mods, não pelo spawn do próprio RCT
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
