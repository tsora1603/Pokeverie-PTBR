package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Pokénav (Cobblenav): o sprite fica preto só enquanto a espécie não foi vista em batalha (sem
// registro na Pokédex), em vez de depender da opção de esconder os não capturados.
@Mixin(targets = "com.metacontent.cobblenav.spawndata.resultdata.PokemonSpawnResultRenderer$Companion", remap = false)
abstract class UnknownPokemonNavMixin {
    @Inject(method = "shouldObscure", at = @At("HEAD"), cancellable = true, require = 0)
    private void pokeverieAjustes$obscureUnknown(PokedexEntryProgress knowledge, CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(knowledge == null || knowledge == PokedexEntryProgress.UNREGISTERED);
    }
}
