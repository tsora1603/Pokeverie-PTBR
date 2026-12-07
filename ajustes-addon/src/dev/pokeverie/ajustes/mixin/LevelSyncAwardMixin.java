package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.LevelSyncExperience;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * O Cobblemon só dá XP quando o Pokémon que lutou é o próprio Pokémon do jogador.
 * Para as cópias da sincronização de nível, o XP vai para o Pokémon de verdade (o
 * limite de nível do RCT continua valendo).
 */
@Mixin(targets = "com.cobblemon.mod.common.battles.actor.PlayerBattleActor", remap = false)
abstract class LevelSyncAwardMixin {
    @Redirect(method = "awardExperience", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/battles/pokemon/BattlePokemon;getEffectedPokemon()Lcom/cobblemon/mod/common/pokemon/Pokemon;"))
    private Pokemon pokeverieAjustes$receiver(BattlePokemon pokemon) {
        return LevelSyncExperience.receiver(pokemon);
    }
}
