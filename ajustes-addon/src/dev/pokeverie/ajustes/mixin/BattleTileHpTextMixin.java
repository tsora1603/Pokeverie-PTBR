package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Quadro de batalha do Battle Extras: o HP do seu Pokémon aparece como
// "124/124.0" porque o máximo vem como número com casa decimal. Tira o ".0".
@Mixin(targets = "name.modid.client.CustomBattleTileRenderer", remap = false)
abstract class BattleTileHpTextMixin {
    @ModifyVariable(method = "renderHealthBar", at = @At("STORE"), require = 0)
    private static String pokeverieAjustes$hpText(String text) {
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }
}
