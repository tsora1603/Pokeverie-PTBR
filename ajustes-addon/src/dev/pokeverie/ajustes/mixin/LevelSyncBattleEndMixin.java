package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.pokemon.experience.ExperienceCalculator;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.LevelSyncExperience;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fim da batalha com sincronização de nível: o XP sai com os níveis reais, e o
 * progresso de evoluções por derrota e os EVs vão para o Pokémon de verdade, não
 * para a cópia da batalha.
 */
@Mixin(targets = "com.cobblemon.mod.common.api.battles.model.PokemonBattle", remap = false)
abstract class LevelSyncBattleEndMixin {
    @Redirect(method = "end", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/api/pokemon/experience/ExperienceCalculator;calculate(Lcom/cobblemon/mod/common/battles/pokemon/BattlePokemon;Lcom/cobblemon/mod/common/battles/pokemon/BattlePokemon;D)I"))
    private int pokeverieAjustes$experience(ExperienceCalculator calculator, BattlePokemon victor,
                                           BattlePokemon fainted, double multiplier) {
        return LevelSyncExperience.experience(calculator, victor, fainted, multiplier);
    }

    // Primeiro getEffectedPokemon do end: o Pokémon que ganha progresso de evolução e EVs
    @Redirect(method = "end", require = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lcom/cobblemon/mod/common/battles/pokemon/BattlePokemon;getEffectedPokemon()Lcom/cobblemon/mod/common/pokemon/Pokemon;"))
    private Pokemon pokeverieAjustes$receiver(BattlePokemon pokemon) {
        return LevelSyncExperience.receiver(pokemon);
    }
}
