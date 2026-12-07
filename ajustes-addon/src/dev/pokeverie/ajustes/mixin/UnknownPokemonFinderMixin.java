package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.UnknownPokemon;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Radar do Pokéfinder (Cobblenav): "???" no lugar do nome de espécies ainda não vistas em batalha.
@Mixin(targets = "com.metacontent.cobblenav.client.gui.pokefinder.PokefinderOverlay", remap = false)
abstract class UnknownPokemonFinderMixin {
    @Redirect(method = "renderPokemonDots", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/pokemon/Pokemon;getDisplayName$default(Lcom/cobblemon/mod/common/pokemon/Pokemon;ZILjava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent pokeverieAjustes$hiddenName(Pokemon pokemon, boolean showGender, int mask, Object marker) {
        if (UnknownPokemon.unknown(pokemon.getSpecies())) {
            return Component.literal(UnknownPokemon.HIDDEN);
        }
        return pokemon.getDisplayName(showGender);
    }
}
