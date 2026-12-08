package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.pokemon.RenderablePokemon;
import com.metacontent.cobblenav.spawndata.SpawnData;
import com.metacontent.cobblenav.spawndata.resultdata.PokemonHerdSpawnResultData;
import com.metacontent.cobblenav.spawndata.resultdata.PokemonSpawnResultData;
import com.metacontent.cobblenav.spawndata.resultdata.SpawnResultData;
import dev.pokeverie.ajustes.UnknownPokemon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Pokénav (Cobblenav): o painel de detalhes mostra no canto o ID do spawn ("solosis-1"), que
// entrega a espécie. Some enquanto algum Pokémon do resultado ainda não foi visto em batalha.
@Mixin(targets = "com.metacontent.cobblenav.client.gui.widget.spawndata.OpenedSpawnDataDetail", remap = false)
abstract class UnknownPokemonNavIdMixin {
    @Redirect(method = "renderWidget$lambda$2", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/metacontent/cobblenav/spawndata/SpawnData;getId()Ljava/lang/String;"))
    private static String pokeverieAjustes$hiddenId(SpawnData data) {
        return pokeverieAjustes$unknown(data.getResult()) ? "" : data.getId();
    }

    @Unique
    private static boolean pokeverieAjustes$unknown(SpawnResultData result) {
        if (result instanceof PokemonSpawnResultData pokemon) {
            return pokemon.getPokemon() != null && UnknownPokemon.unknown(pokemon.getPokemon().getSpecies());
        }
        if (result instanceof PokemonHerdSpawnResultData herd && herd.getAllPokemon() != null) {
            for (RenderablePokemon member : herd.getAllPokemon().keySet()) {
                if (UnknownPokemon.unknown(member.getSpecies())) {
                    return true;
                }
            }
        }
        return false;
    }
}
