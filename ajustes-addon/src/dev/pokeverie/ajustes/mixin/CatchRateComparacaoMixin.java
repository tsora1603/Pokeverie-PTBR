package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.battle.ClientBattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import dev.pokeverie.ajustes.CapturaHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Catch Rate Display fora de batalha (Pokémon na mira) e na comparação de bolas (G):
 * diz ao CapturaHud qual Pokémon está sendo calculado.
 */
@Pseudo
@Mixin(targets = "com.catchrate.client.BallComparisonCalculator", remap = false)
abstract class CatchRateComparacaoMixin {
    @Inject(method = "calculateForWorldPokemonInternal", at = @At("HEAD"))
    private void pokeverieAjustes$alvoMira(PokemonEntity entity, String ballId, CallbackInfoReturnable<?> cir) {
        CapturaHud.alvoMundo(entity.getId());
    }

    @Inject(method = "calculateAllBallsForWorldInternal", at = @At("HEAD"))
    private void pokeverieAjustes$alvoMiraBolas(PokemonEntity entity, CallbackInfoReturnable<?> cir) {
        CapturaHud.alvoMundo(entity.getId());
    }

    @Inject(method = "calculateAllBallsInternal", at = @At("HEAD"))
    private void pokeverieAjustes$alvoBatalhaBolas(ClientBattlePokemon pokemon, int turnCount, ClientBattle battle, CallbackInfoReturnable<?> cir) {
        CapturaHud.alvoBatalha(pokemon.getUuid());
    }
}
