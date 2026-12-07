package dev.pokeverie.ajustes.mixin;

import com.mojang.blaze3d.platform.Window;
import dev.pokeverie.ajustes.QuestTrackerBounds;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Mensagens recentes do MineChat do lado direito: começam logo abaixo do quadro
 * de missões do Arc Quest em vez de ficar atrás dele, e só cabem quantas
 * couberem até o fim da tela.
 */
@Mixin(targets = "net.shelmarow.mine_chat.chat.hud.MineChatHudRenderer", remap = false)
abstract class MineChatRecentMessagesMixin {
    /** Respiro entre o quadro de missões e a primeira mensagem. */
    @Unique
    private static final float pokeverieAjustes$GAP = 3F;
    @Unique
    private static float pokeverieAjustes$top = Float.NaN;

    // Terceiro translate do render: o início da lista de mensagens, em (x, y + 32)
    @ModifyArg(method = "render", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 2))
    private float pokeverieAjustes$belowTracker(float y) {
        pokeverieAjustes$top = Float.NaN;
        Minecraft minecraft = Minecraft.getInstance();
        if (!pokeverieAjustes$mirrored()) {
            return y;
        }
        // Com o MineChat espelhado, as mensagens ocupam 128 de largura a 4 da borda direita
        int width = minecraft.getWindow().getGuiScaledWidth();
        double bottom = QuestTrackerBounds.bottomOver(width - 132.0, width - 4.0);
        if (Double.isNaN(bottom) || bottom + pokeverieAjustes$GAP <= y) {
            return y;
        }
        pokeverieAjustes$top = (float) bottom + pokeverieAjustes$GAP;
        return pokeverieAjustes$top;
    }

    // A lista para antes de passar de 80% da altura; abaixo do quadro, para antes do fim da tela
    @Redirect(method = "render", require = 0, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/platform/Window;getGuiScaledHeight()I"))
    private int pokeverieAjustes$room(Window window) {
        int height = window.getGuiScaledHeight();
        if (Float.isNaN(pokeverieAjustes$top)) {
            return height;
        }
        float room = (height - 2F - pokeverieAjustes$top) / pokeverieAjustes$size();
        return Math.max(1, (int) Math.floor(room / 0.8F));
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

    @Unique
    private static Object pokeverieAjustes$config(String name) {
        try {
            Object field = Class.forName("net.shelmarow.mine_chat.config.MineChatClientConfig").getField(name).get(null);
            return field instanceof Supplier<?> supplier ? supplier.get() : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            return null;
        }
    }
}
