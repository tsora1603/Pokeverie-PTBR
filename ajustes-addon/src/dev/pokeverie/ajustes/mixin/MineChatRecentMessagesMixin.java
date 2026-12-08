package dev.pokeverie.ajustes.mixin;

import com.mojang.blaze3d.platform.Window;
import dev.pokeverie.ajustes.QuestTrackerBounds;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Mensagens recentes do MineChat: do lado direito, começam logo abaixo do quadro
 * de missões do Arc Quest em vez de ficar atrás dele, e só entram as que couberem
 * até o fim da tela. O balão de fala vai para baixo da última mensagem (a altura
 * da lista é medida no quadro anterior).
 */
@Mixin(targets = "net.shelmarow.mine_chat.chat.hud.MineChatHudRenderer", remap = false)
abstract class MineChatRecentMessagesMixin {
    /** Respiro entre o quadro de missões e a primeira mensagem. */
    @Unique
    private static final float pokeverieAjustes$GAP = 3F;
    /** O MineChat desenha o balão de y + 16 a y + 32 e começa as mensagens em y + 32. */
    @Unique
    private static final float pokeverieAjustes$ICON_TOP = 16F;
    @Unique
    private static final float pokeverieAjustes$ICON_HEIGHT = 16F;
    /** Respiro entre a última mensagem e o balão. */
    @Unique
    private static final float pokeverieAjustes$ICON_GAP = 2F;
    @Unique
    private static final float pokeverieAjustes$MESSAGE_HEIGHT = 35F;

    /** Opções do MineChat já procuradas: o Supplier da opção, ou Boolean.FALSE se ela não existe. */
    @Unique
    private static final Map<String, Object> pokeverieAjustes$options = new HashMap<>();
    @Unique
    private static float pokeverieAjustes$listTop = Float.NaN;
    @Unique
    private static boolean pokeverieAjustes$listed;
    @Unique
    private static float pokeverieAjustes$messageY;
    @Unique
    private static float pokeverieAjustes$height;

    // Primeiro translate do render: o balão de fala, em (x, y). Decide onde a lista começa
    // e põe o balão logo abaixo da última mensagem.
    @ModifyArg(method = "render", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
    private float pokeverieAjustes$icon(float y) {
        float listHeight = pokeverieAjustes$listed ? pokeverieAjustes$height * pokeverieAjustes$size() : 0F;
        pokeverieAjustes$listed = false;
        float top = y + pokeverieAjustes$ICON_TOP + pokeverieAjustes$ICON_HEIGHT;
        if (pokeverieAjustes$mirrored()) {
            // Com o MineChat espelhado, a lista ocupa 128 de largura a 4 da borda direita
            int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            double bottom = QuestTrackerBounds.bottomOver(width - 132.0, width - 4.0);
            if (!Double.isNaN(bottom)) {
                top = Math.max(top, (float) bottom + pokeverieAjustes$GAP);
            }
        }
        pokeverieAjustes$listTop = top;
        float gap = listHeight > 0F ? pokeverieAjustes$ICON_GAP : 0F;
        return top + listHeight + gap - pokeverieAjustes$ICON_TOP;
    }

    // Terceiro translate do render: o início da lista de mensagens, em (x, y + 32)
    @ModifyArg(method = "render", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 2))
    private float pokeverieAjustes$list(float y) {
        pokeverieAjustes$listed = true;
        pokeverieAjustes$height = 0F;
        return Float.isNaN(pokeverieAjustes$listTop) ? y : pokeverieAjustes$listTop;
    }

    // Posição de cada mensagem na lista (espelhada e normal)
    @ModifyArg(method = "render", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 3))
    private float pokeverieAjustes$messageMirrored(float messageY) {
        pokeverieAjustes$messageY = messageY;
        return messageY;
    }

    @ModifyArg(method = "render", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 5))
    private float pokeverieAjustes$message(float messageY) {
        pokeverieAjustes$messageY = messageY;
        return messageY;
    }

    // Tamanho de cada mensagem enquanto aparece (espelhada e normal)
    @ModifyArg(method = "render", require = 0, index = 0, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 1))
    private float pokeverieAjustes$fadeMirrored(float fadeIn) {
        pokeverieAjustes$grow(fadeIn);
        return fadeIn;
    }

    @ModifyArg(method = "render", require = 0, index = 0, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 2))
    private float pokeverieAjustes$fade(float fadeIn) {
        pokeverieAjustes$grow(fadeIn);
        return fadeIn;
    }

    // A lista para antes de passar de 80% da altura; com o balão embaixo, para antes do
    // fim da tela, guardando lugar para ele
    @Redirect(method = "render", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/platform/Window;getGuiScaledHeight()I"))
    private int pokeverieAjustes$room(Window window) {
        int height = window.getGuiScaledHeight();
        if (Float.isNaN(pokeverieAjustes$listTop)) {
            return height;
        }
        float room = (height - 2F - pokeverieAjustes$ICON_GAP - pokeverieAjustes$ICON_HEIGHT - pokeverieAjustes$listTop)
            / pokeverieAjustes$size();
        return Math.max(1, (int) Math.floor(room / 0.8F));
    }

    @Unique
    private static void pokeverieAjustes$grow(float fadeIn) {
        pokeverieAjustes$height = Math.max(pokeverieAjustes$height,
            pokeverieAjustes$messageY + fadeIn * pokeverieAjustes$MESSAGE_HEIGHT);
    }

    @Unique
    private static boolean pokeverieAjustes$mirrored() {
        Object value = pokeverieAjustes$config("MIRRORED");
        return value instanceof Boolean mirrored && mirrored;
    }

    @Unique
    private static float pokeverieAjustes$size() {
        Object value = pokeverieAjustes$config("RECENT_MESSAGES_SIZE");
        return value instanceof Number size && size.floatValue() > 0F ? size.floatValue() : 1F;
    }

    /** Valor de uma opção do MineChat (campo de MineChatClientConfig, procurado uma vez só), ou null. */
    @Unique
    private static Object pokeverieAjustes$config(String name) {
        Object option = pokeverieAjustes$options.get(name);
        if (option == null) {
            try {
                option = Class.forName("net.shelmarow.mine_chat.config.MineChatClientConfig").getField(name).get(null);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                option = null;
            }
            option = option instanceof Supplier<?> ? option : Boolean.FALSE;
            pokeverieAjustes$options.put(name, option);
        }
        try {
            return option instanceof Supplier<?> supplier ? supplier.get() : null;
        } catch (RuntimeException error) {
            return null;
        }
    }
}
