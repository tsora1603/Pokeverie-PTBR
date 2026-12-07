package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lista do Pokénav (Cobblenav): o sprite do Pokémon sob o mouse pula como na Pokédex; o terreno
 * embaixo dele não. O "sob o mouse" é o mesmo que o Cobblenav passa para o desenho do terreno.
 */
@Mixin(targets = "com.metacontent.cobblenav.client.gui.widget.spawndata.SpawnDataWidget", remap = false)
abstract class PokenavSlotBobMixin {
    @Unique
    private static boolean pokeverieAjustes$hovered;

    @ModifyArg(method = "renderWidget", require = 0, index = 5, at = @At(value = "INVOKE",
        target = "Lcom/metacontent/cobblenav/api/platform/BiomePlatformRenderData;renderPlatform(Lcom/mojang/blaze3d/vertex/PoseStack;IIIIZ)V"))
    private boolean pokeverieAjustes$hovered(boolean hovered) {
        pokeverieAjustes$hovered = hovered;
        return hovered;
    }

    @Inject(method = "renderWidget", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/metacontent/cobblenav/spawndata/resultdata/SpawnResultData;drawResult(Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V"))
    private void pokeverieAjustes$enter(CallbackInfo callback) {
        PokemonSprites.hovered(pokeverieAjustes$hovered);
    }

    @Inject(method = "renderWidget", require = 0, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lcom/metacontent/cobblenav/spawndata/resultdata/SpawnResultData;drawResult(Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V"))
    private void pokeverieAjustes$exit(CallbackInfo callback) {
        PokemonSprites.hovered(false);
        pokeverieAjustes$hovered = false;
    }
}
