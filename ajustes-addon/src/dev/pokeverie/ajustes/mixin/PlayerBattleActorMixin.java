package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import dev.pokeverie.ajustes.Experiencia;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Com o Exp All, quem lutou também recebe só a sua fração da experiência (Experiencia). */
@Mixin(targets = "com.cobblemon.mod.common.battles.actor.PlayerBattleActor", remap = false)
abstract class PlayerBattleActorMixin {
    @ModifyVariable(method = "awardExperience", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int pokeverieAjustes$dividir(int experiencia, BattlePokemon pokemon) {
        return Experiencia.nativa((BattleActor) (Object) this, pokemon, experiencia);
    }
}
