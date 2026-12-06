package dev.pokeverie.ptbr.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// The Cobblemon Pokédex pads its numbers to four digits (0025); show them without leading zeros.
@Mixin(targets = {
    "com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI",
    "com.cobblemon.mod.common.client.gui.pokedex.widgets.MovesLearnsetWidget",
    "com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonSlotWidget$Companion",
    "com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonNameWidget"
}, remap = false)
abstract class CobblemonDexNumberMixin {
    @ModifyArg(method = {"updatePokemonCounts", "setLearnset", "render", "update"}, require = 0, index = 1,
        at = @At(value = "INVOKE", target = "Lkotlin/text/StringsKt;padStart(Ljava/lang/String;IC)Ljava/lang/String;"))
    private static int pokeveriePtBr$noPadding(int length) {
        return 0;
    }
}
