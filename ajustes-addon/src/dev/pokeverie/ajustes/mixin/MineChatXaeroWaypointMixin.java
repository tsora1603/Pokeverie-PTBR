package dev.pokeverie.ajustes.mixin;

import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Waypoints compartilhados do Xaero's Minimap no MineChat: o MineChat guardava a mensagem crua
 * ("xaero-waypoint:nome:...") antes de o Xaero trocá-la pela versão com o botão de adicionar. Agora
 * o MineChat deixa essa mensagem para o Xaero, e XaeroWaypointChatMixin põe a versão do Xaero no MineChat.
 */
@Mixin(targets = "net.shelmarow.mine_chat.chat.MineChatManager", remap = false)
abstract class MineChatXaeroWaypointMixin {
    @Inject(method = "onChatReceived", require = 0, cancellable = true, at = @At("HEAD"))
    private static void pokeverieAjustes$skipWaypoint(ClientChatReceivedEvent event, CallbackInfo info) {
        Component message = event.getMessage();
        if (message == null || !ModList.get().isLoaded("xaerominimap")) {
            return;
        }
        String text = message.getString();
        if (text.contains("xaero-waypoint:") || text.contains("xaero_waypoint:")) {
            info.cancel();
        }
    }
}
