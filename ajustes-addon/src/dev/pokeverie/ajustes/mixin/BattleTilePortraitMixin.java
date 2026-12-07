package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import com.cobblemon.mod.common.pokemon.Species;
import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Quadros da batalha do Battle Extras: o Pokémon do jogador (lado esquerdo) pula
 * como nos jogos de GBA, igual ao selecionado no time da lateral. O retrato é
 * desenhado a 18 px por unidade no quadro normal de 28 px.
 */
@Mixin(targets = "name.modid.client.CustomBattleTileRenderer", remap = false)
abstract class BattleTilePortraitMixin {
    @Inject(method = "renderSharedPosablePortrait", require = 0, at = @At("HEAD"))
    private static void pokeverieAjustes$bob(GuiGraphics gui, Species species, PosableState state, int portraitX, int portraitY,
                                             int portraitSize, boolean reversed, float partialTicks, CallbackInfo callback) {
        PokemonSprites.selected(!reversed, 18F * portraitSize / 28F);
    }

    @Inject(method = "renderSharedPosablePortrait", require = 0, at = @At("RETURN"))
    private static void pokeverieAjustes$done(CallbackInfo callback) {
        PokemonSprites.clearSelected();
    }
}
