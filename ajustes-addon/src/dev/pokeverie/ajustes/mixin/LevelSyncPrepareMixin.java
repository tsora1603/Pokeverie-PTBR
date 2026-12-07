package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import dev.pokeverie.ajustes.LevelSyncExperience;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registra as cópias que a sincronização de nível do Core cria no começo da batalha. */
@Mixin(targets = "com.p1nero.pokeverie.integration.rct.PokeverieLevelSyncService", remap = false)
abstract class LevelSyncPrepareMixin {
    @Inject(method = "prepareBattle", require = 0, at = @At("HEAD"))
    private static void pokeverieAjustes$before(PokemonBattle battle, CallbackInfo callback) {
        LevelSyncExperience.beforeSync(battle);
    }

    @Inject(method = "prepareBattle", require = 0, at = @At("RETURN"))
    private static void pokeverieAjustes$after(PokemonBattle battle, CallbackInfo callback) {
        LevelSyncExperience.afterSync(battle);
    }
}
