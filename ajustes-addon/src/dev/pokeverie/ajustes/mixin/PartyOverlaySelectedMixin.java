package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.CobblemonClient;
import dev.pokeverie.ajustes.PokemonSprites;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Time da lateral: o Pokémon selecionado pula como nos jogos de GBA, e os sprites
 * ficam no centro do quadro. O Cobblemon
 * pede o estado de cada espaço (getPokemonState) logo antes de desenhá-lo.
 */
@Mixin(targets = "com.cobblemon.mod.common.client.gui.PartyOverlay", remap = false)
abstract class PartyOverlaySelectedMixin {
    @Inject(method = "getPokemonState", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$slot(int index, UUID pokemon, CallbackInfoReturnable<?> callback) {
        int selected = CobblemonClient.INSTANCE.getStorage().getSelectedSlot();
        PokemonSprites.selected(index == selected, PokemonSprites.PARTY_PX_PER_UNIT);
        PokemonSprites.partySlot();
    }

    @Inject(method = "render", require = 0, at = @At("RETURN"))
    private void pokeverieAjustes$done(CallbackInfo callback) {
        PokemonSprites.clearSelected();
    }
}
