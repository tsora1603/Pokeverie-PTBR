package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.battle.ClientBattlePokemon;
import com.cobblemon.mod.common.pokeball.PokeBall;
import dev.pokeverie.ajustes.CapturaHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Catch Rate Display em batalha: diz ao CapturaHud qual Pokémon está sendo calculado. */
@Pseudo
@Mixin(targets = "com.catchrate.CatchRateCalculator", remap = false)
abstract class CatchRateCalculoMixin {
    @Inject(method = "calculateCatchRateInternal", at = @At("HEAD"))
    private void pokeverieAjustes$alvo(ClientBattlePokemon pokemon, PokeBall pokeBall, String ballName, int turnCount,
                                       Integer playerHighestLevel, boolean inBattle, CallbackInfoReturnable<?> cir) {
        CapturaHud.alvoBatalha(pokemon.getUuid());
    }

    @Inject(method = "buildFallbackResult", at = @At("HEAD"))
    private void pokeverieAjustes$semAlvo(ClientBattlePokemon pokemon, String ballName, int turnCount, CallbackInfoReturnable<?> cir) {
        CapturaHud.limpar();
    }
}
