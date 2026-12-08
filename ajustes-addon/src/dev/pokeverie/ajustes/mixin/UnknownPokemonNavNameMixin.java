package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.pokemon.Species;
import dev.pokeverie.ajustes.UnknownPokemon;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Pokénav (Cobblenav): nome "???" para espécies ainda não vistas em batalha, e "Bando de ???"
// quando a espécie do líder do bando não é conhecida. Vale também para o painel de detalhes
// ("Pokémon: ???"), montado num lambda estático.
@Mixin(targets = {
    "com.metacontent.cobblenav.spawndata.resultdata.PokemonSpawnResultData",
    "com.metacontent.cobblenav.spawndata.resultdata.PokemonHerdSpawnResultData"
}, remap = false)
abstract class UnknownPokemonNavNameMixin {
    @Redirect(method = "getResultName", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent pokeverieAjustes$hiddenName(Species species) {
        return UnknownPokemon.name(species);
    }

    @Redirect(method = "dataWidgets_delegate$lambda$0", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName()Lnet/minecraft/network/chat/MutableComponent;"))
    private static MutableComponent pokeverieAjustes$hiddenDetailName(Species species) {
        return UnknownPokemon.name(species);
    }
}
