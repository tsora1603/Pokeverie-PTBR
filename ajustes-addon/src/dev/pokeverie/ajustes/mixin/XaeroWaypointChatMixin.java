package dev.pokeverie.ajustes.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Waypoint recebido no chat: o Xaero põe a mensagem com o botão de adicionar direto no chat do
 * Minecraft, que o MineChat esconde. Ela passa a ir como mensagem do sistema do jogador, que vai para
 * o mesmo chat e também para o MineChat (que acompanha as mensagens do sistema), com o botão clicável.
 */
@Mixin(targets = "xaero.hud.minimap.waypoint.WaypointSharingHandler", remap = false)
abstract class XaeroWaypointChatMixin {
    @Redirect(method = "onWaypointReceived", require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;)V"))
    @SuppressWarnings("resource") // Minecraft é AutoCloseable, mas a instância é a do jogo
    private void pokeverieAjustes$toMineChat(ChatComponent chat, Component message) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.sendSystemMessage(message);
        } else {
            chat.addMessage(message);
        }
    }
}
