package dev.pokeverie.ptbr.mixin;

import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Lista de contatos do MineChat: cabem uns 57 px de nome, e nomes longos em português ("Recepcionista da
// Associação de Treinadores") rolavam e apareciam cortados. A lista usa o nome curto, quando os arquivos de
// idioma têm um; o cabeçalho da conversa continua com o nome completo.
@Mixin(targets = "net.shelmarow.mine_chat.chat.screen.button.NPCButton", remap = false)
abstract class MineChatContactNameMixin {
    @Unique
    private static final String SHORT_PREFIX = "pokeverie_ptbr.minechat_contact.";

    @ModifyArg(method = "renderWidget", index = 0, require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private String pokeveriePtBr$shortName(String key) {
        String shortKey = SHORT_PREFIX + key;
        return key != null && Language.getInstance().has(shortKey) ? shortKey : key;
    }
}
