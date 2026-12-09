package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.spawning.detail.SpawnPool;
import dev.pokeverie.ajustes.SpawnsEvoluidos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Evoluídos raros na natureza: ajusta os grupos antes do precalculate() da recarga. */
@Mixin(targets = "com.cobblemon.mod.common.api.spawning.detail.SpawnPool", remap = false)
abstract class EvolvedSpawnRarityMixin {
    @Inject(method = "reload(Ljava/util/Map;)V", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/cobblemon/mod/common/api/spawning/detail/SpawnPool;precalculate()V"))
    private void pokeverieAjustes$rareEvolved(CallbackInfo callback) {
        SpawnsEvoluidos.apply((SpawnPool) (Object) this);
    }
}
