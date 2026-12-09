package com.cobblemon.mod.common.api.pokemon.experience;

import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public interface ExperienceCalculator {
    int calculate(BattlePokemon battlePokemon, BattlePokemon opponentPokemon, double participationMultiplier);
}
