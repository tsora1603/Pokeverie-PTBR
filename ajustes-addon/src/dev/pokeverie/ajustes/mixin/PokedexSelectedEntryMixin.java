package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import dev.pokeverie.ajustes.PokemonSprites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Guarda a espécie aberta na Pokédex, para o sprite dela pular na grade. */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI", remap = false)
abstract class PokedexSelectedEntryMixin {
    @Inject(method = "setSelectedEntry", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$select(PokedexEntry entry, CallbackInfo callback) {
        PokemonSprites.pokedexSelected(entry == null ? null : entry.getSpeciesId());
    }
}
