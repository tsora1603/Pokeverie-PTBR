package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.XaeroMapWriting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

// Xaero's World Map: ritmo de reescrita dos chunks ao redor do jogador (XaeroMapWriting).
@Mixin(targets = "xaero.map.MapWriter", remap = false)
abstract class XaeroMapWriteRateMixin {
    @ModifyConstant(method = "onRender", constant = @Constant(intValue = 1500), require = 0)
    private int pokeverieAjustes$tilesPerSecond(int original) {
        return XaeroMapWriting.tilesPerSecond(original);
    }
}
