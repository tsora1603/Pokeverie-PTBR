package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.PokemonSobDemanda;
import kotlin.Lazy;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cobblemon: cada regra de spawn cria um Pokémon de exemplo só para medir altura e largura ao carregar
 * (autoLabel) e o guarda para sempre (~4,3 mil Pokémon, ~80 MB). Depois da medição o exemplo é solto; se
 * alguém pedir de novo, ele é recriado.
 */
@Mixin(value = PokemonSpawnDetail.class, remap = false)
abstract class SpawnExampleMixin {
    @Shadow @Final @Mutable private Lazy<Pokemon> pokemonExample$delegate;

    @Inject(method = "autoLabel", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$soltarExemplo(CallbackInfo ci) {
        if (pokemonExample$delegate.isInitialized()) {
            PokemonSpawnDetail detalhe = (PokemonSpawnDetail) (Object) this;
            pokemonExample$delegate = new PokemonSobDemanda.Exemplo(() -> detalhe.getPokemon().create(null));
        }
    }
}
