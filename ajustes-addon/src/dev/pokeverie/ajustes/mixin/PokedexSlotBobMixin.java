package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import com.cobblemon.mod.common.pokemon.RenderablePokemon;
import com.cobblemon.mod.common.pokemon.Species;
import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Grade da Pokédex: o sprite do Pokémon sob o mouse pula como o selecionado no
 * time, e o da espécie aberta continua pulando.
 */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonSlotWidget$Companion", remap = false)
abstract class PokedexSlotBobMixin {
    @Inject(method = "render", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$enter(GuiGraphics context, int x, int y, boolean hovered, Species species,
            RenderablePokemon pokemon, PokedexEntryProgress progress, CallbackInfo callback) {
        PokemonSprites.hovered(hovered || species != null && PokemonSprites.isPokedexSelected(species.getResourceIdentifier()));
    }

    @Inject(method = "render", require = 0, at = @At("RETURN"))
    private void pokeverieAjustes$exit(GuiGraphics context, int x, int y, boolean hovered, Species species,
            RenderablePokemon pokemon, PokedexEntryProgress progress, CallbackInfo callback) {
        PokemonSprites.hovered(false);
    }
}
