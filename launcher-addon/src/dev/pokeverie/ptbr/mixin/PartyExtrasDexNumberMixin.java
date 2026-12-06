package dev.pokeverie.ptbr.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Cobblemon Party Extras shows the Pokédex number with leading zeros in the summary and in its tooltip.
@Mixin(targets = "party.extras.cobblemon.client.AbilityRenderContext", remap = false)
abstract class PartyExtrasDexNumberMixin {
    @ModifyVariable(method = "setDexNumber", require = 0, at = @At("HEAD"), argsOnly = true)
    private static String pokeveriePtBr$stripZeros(String number) {
        return number == null ? null : number.replaceFirst("^0+(?=\\d)", "");
    }
}

@Mixin(targets = "party.extras.cobblemon.client.tooltip.DexTooltipBuilder", remap = false)
abstract class PartyExtrasDexTooltipNumberMixin {
    @ModifyConstant(method = "buildDexTooltipUncached", require = 0, constant = @Constant(stringValue = "#%04d"))
    private static String pokeveriePtBr$plainNumber(String format) {
        return "#%d";
    }
}
