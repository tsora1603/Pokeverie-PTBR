package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.pokeverie.ajustes.TrocaSurpresa;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Troca Surpresa: ajusta o Pokémon recebido logo depois de carregado da fila (TrocaSurpresa). */
@Mixin(targets = "maxigregrze.cobblesafari.wondertrade.WonderTradeService", remap = false)
abstract class WonderTradeReceivedMixin {
    @Redirect(method = "tryTrade", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/cobblemon/mod/common/pokemon/Pokemon;setFriendship(IZ)Z"))
    private static boolean pokeverieAjustes$adjustReceived(Pokemon received, int friendship, boolean coerce, ServerPlayer player, int slot) {
        boolean result = received.setFriendship(friendship, coerce);
        TrocaSurpresa.adjustReceived(received, player);
        return result;
    }
}
