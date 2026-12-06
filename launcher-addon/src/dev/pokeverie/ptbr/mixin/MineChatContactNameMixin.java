package dev.pokeverie.ptbr.mixin;

import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// The MineChat contact list fits about 57 px of name, so long Portuguese names ("Recepcionista da
// Associação de Treinadores") scroll and show cut off. The list uses a short name when the
// language files have one; the conversation header keeps the full name.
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
