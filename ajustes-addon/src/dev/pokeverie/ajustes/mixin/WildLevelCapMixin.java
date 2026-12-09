package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnAction;
import dev.pokeverie.ajustes.NivelSelvagem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Nível dos selvagens até o próximo limite de nível do jogador (NivelSelvagem). */
@Mixin(targets = "com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnAction", remap = false)
abstract class WildLevelCapMixin {
    @ModifyArg(method = "createEntity()Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/cobblemon/mod/common/api/pokemon/PokemonProperties;setLevel(Ljava/lang/Integer;)V"))
    private Integer pokeverieAjustes$wildLevelCap(Integer level) {
        PokemonSpawnAction action = (PokemonSpawnAction) (Object) this;
        if (NivelSelvagem.exempt(action.getProps().getSpecies(), action.getSpawnablePosition().getWorld())) {
            return level;
        }
        return NivelSelvagem.limit(level, action.getLevelRange(), action.getSpawnablePosition().getCause().getEntity());
    }
}
