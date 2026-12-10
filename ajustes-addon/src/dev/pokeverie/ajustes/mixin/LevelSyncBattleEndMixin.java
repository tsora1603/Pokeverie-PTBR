package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.IaSelvagem;
import dev.pokeverie.ajustes.LevelSyncCopies;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fim da batalha com sincronização de nível: o progresso de evoluções por derrota e os EVs vão para
 * o Pokémon de verdade, não para a cópia da batalha, e o HP e os PP gastos passam para ele. Também
 * esquece a IA do Difícil dos selvagens da batalha (IaSelvagem).
 */
@Mixin(targets = "com.cobblemon.mod.common.api.battles.model.PokemonBattle", remap = false)
abstract class LevelSyncBattleEndMixin {
    // Primeiro getEffectedPokemon do end: o Pokémon que ganha progresso de evolução e EVs
    @Redirect(method = "end", require = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcom/cobblemon/mod/common/battles/pokemon/BattlePokemon;getEffectedPokemon()Lcom/cobblemon/mod/common/pokemon/Pokemon;"))
    private Pokemon pokeverieAjustes$receiver(BattlePokemon pokemon) {
        return LevelSyncCopies.receiver(pokemon);
    }

    // A IA do Difícil escolhida para os selvagens desta batalha deixa de ser guardada (IaSelvagem)
    @Inject(method = "end", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$forgetWildAi(CallbackInfo callback) {
        IaSelvagem.fimDaBatalha((PokemonBattle) (Object) this);
    }

    @Inject(method = "end", require = 0, at = @At("TAIL"))
    private void pokeverieAjustes$keepDamage(CallbackInfo callback) {
        LevelSyncCopies.endBattle((PokemonBattle) (Object) this);
    }
}
