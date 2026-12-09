package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.Experiencia;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Exp All: parte igual para todo o time, e sem EVs na batalha automática (Experiencia). */
@Pseudo
@Mixin(targets = "net.axelwf.cobblemonexpall.service.ExpAllBattleShareService", remap = false)
abstract class ExpAllShareMixin {
    @Inject(method = "calculateSharedBattleExperience", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pokeverieAjustes$parte(BattlePokemon recipiente, BattlePokemon derrotado,
                                               CallbackInfoReturnable<Integer> callback) {
        callback.setReturnValue(Experiencia.compartilhada(recipiente, derrotado));
    }

    @Inject(method = "shareEffortValues", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pokeverieAjustes$evs(Pokemon recipiente, BattlePokemon recipienteBatalha, BattlePokemon derrotado,
                                             CallbackInfo callback) {
        if (Experiencia.automatica(recipienteBatalha.getActor())) {
            callback.cancel();
        }
    }
}
