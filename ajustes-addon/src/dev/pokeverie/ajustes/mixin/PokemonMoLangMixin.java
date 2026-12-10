package dev.pokeverie.ajustes.mixin;

import com.bedrockk.molang.runtime.struct.QueryStruct;
import com.cobblemon.mod.common.api.molang.MoLangFunctions;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.PokemonSobDemanda;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cobblemon: as ~150 funções de script (MoLang) de cada Pokémon só são montadas quando algum script as usa
 * (PokemonSobDemanda.Funcoes). Sem isso, os ~4 mil Pokémon dos times dos treinadores do RCT e os do PC ocupam
 * 8 KB cada só com essa tabela.
 */
@Mixin(value = Pokemon.class, remap = false)
abstract class PokemonMoLangMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/api/molang/MoLangFunctions;addPokemonFunctions(Lcom/bedrockk/molang/runtime/struct/QueryStruct;Lcom/cobblemon/mod/common/pokemon/Pokemon;)Lcom/bedrockk/molang/runtime/struct/QueryStruct;"), require = 0)
    private QueryStruct pokeverieAjustes$funcoesSobDemanda(MoLangFunctions funcoes, QueryStruct struct, Pokemon pokemon) {
        ((QueryStructAccessor) struct).pokeverieAjustes$setFunctions(
                new PokemonSobDemanda.Funcoes<>(struct.functions, () -> funcoes.addPokemonFunctions(struct, pokemon)));
        return struct;
    }
}
