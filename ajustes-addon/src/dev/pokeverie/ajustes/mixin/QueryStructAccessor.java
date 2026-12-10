package dev.pokeverie.ajustes.mixin;

import com.bedrockk.molang.runtime.struct.QueryStruct;
import java.util.HashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Troca a tabela de funções de um QueryStruct do MoLang do Cobblemon (PokemonMoLangMixin). */
@Mixin(value = QueryStruct.class, remap = false)
public interface QueryStructAccessor {
    @Mutable
    @Accessor("functions")
    void pokeverieAjustes$setFunctions(HashMap<String, Object> functions);
}
