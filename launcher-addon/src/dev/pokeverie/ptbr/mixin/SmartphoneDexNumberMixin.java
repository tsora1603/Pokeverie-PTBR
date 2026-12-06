package dev.pokeverie.ptbr.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

// Cobblemon Smartphone formats Pokédex numbers with leading zeros (025, #0025).
@Mixin(targets = {
    "com.nbp.cobblemon_smartphone.client.gui.PokeInfoScreen",
    "com.nbp.cobblemon_smartphone.client.gui.PokeInfoDetailScreen"
}, remap = false)
abstract class SmartphoneDexNumberMixin {
    @ModifyConstant(method = "*", require = 0, constant = @Constant(stringValue = "%03d"))
    private static String pokeveriePtBr$plainNumber(String format) {
        return "%d";
    }
}

@Mixin(targets = "com.nbp.cobblemon_smartphone.client.RotomDialogueClientState", remap = false)
abstract class SmartphoneRotomDexNumberMixin {
    @ModifyConstant(method = "onScanComplete", require = 0, constant = @Constant(stringValue = "#%04d"))
    private static String pokeveriePtBr$plainNumber(String format) {
        return "#%d";
    }
}
