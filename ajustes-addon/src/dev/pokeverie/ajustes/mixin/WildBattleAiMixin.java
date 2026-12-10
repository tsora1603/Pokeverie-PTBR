package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import dev.pokeverie.ajustes.IaSelvagem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pokémon selvagens com a IA do Difícil (IaSelvagem), assim que a batalha é criada. */
@Mixin(targets = "com.cobblemon.mod.common.api.battles.model.PokemonBattle", remap = false)
abstract class WildBattleAiMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void pokeverieAjustes$iaSelvagem(CallbackInfo callback) {
        IaSelvagem.aplicar((PokemonBattle) (Object) this);
    }
}
