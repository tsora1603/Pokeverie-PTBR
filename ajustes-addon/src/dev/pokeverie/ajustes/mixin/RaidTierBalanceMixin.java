package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.RaidTiers;
import java.util.List;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sorteio das estrelas dos cristais de reide pelo grupo de jogadores (RaidTiers). */
@Mixin(targets = "com.necro.raid.dens.common.data.raid.RaidTier", remap = false)
abstract class RaidTierBalanceMixin {
    @Inject(method = "getWeightedRandom(Lnet/minecraft/util/RandomSource;Ljava/lang/String;Ljava/util/List;)Lcom/necro/raid/dens/common/data/raid/RaidTier;",
        require = 0, cancellable = true, at = @At("HEAD"))
    private static void pokeverieAjustes$byGroup(RandomSource random, String dimension, List<?> tiers,
            CallbackInfoReturnable<Object> callback) {
        Object tier = RaidTiers.choose(random, dimension, tiers);
        if (tier != null) {
            callback.setReturnValue(tier);
        }
    }
}
