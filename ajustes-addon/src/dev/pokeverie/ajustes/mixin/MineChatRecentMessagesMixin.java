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
 * Mensagens recentes do MineChat do lado direito: o balão de fala e as mensagens
 * descem juntos para logo abaixo do quadro de missões do Arc Quest em vez de
 * ficar atrás dele, e só entram as mensagens que couberem até o fim da tela.
 */
@Mixin(targets = "net.shelmarow.mine_chat.chat.hud.MineChatHudRenderer", remap = false)
abstract class MineChatRecentMessagesMixin {
    /** Respiro entre o quadro de missões e o balão de fala. */
    @Unique
    private static final float pokeverieAjustes$GAP = 3F;
    /** O balão ocupa de y + 16 a y + 32; as mensagens começam em y + 32. */
    @Unique
    private static final float pokeverieAjustes$ICON_TOP = 16F;
    @Unique
    private static float pokeverieAjustes$shift;
    @Unique
    private static float pokeverieAjustes$top = Float.NaN;

    // Primeiro translate do render: o balão de fala, em (x, y). Desce junto com as mensagens.
    @ModifyArg(method = "render", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
    private float pokeverieAjustes$iconBelowTracker(float y) {
        pokeverieAjustes$shift = 0F;
        if (!pokeverieAjustes$mirrored()) {
            return y;
        }
        // Com o MineChat espelhado, balão e mensagens ocupam 128 de largura a 4 da borda direita
        int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        double bottom = QuestTrackerBounds.bottomOver(width - 132.0, width - 4.0);
        float wanted = (float) bottom + pokeverieAjustes$GAP - pokeverieAjustes$ICON_TOP;
        if (Double.isNaN(bottom) || wanted <= y) {
            return y;
        }
        pokeverieAjustes$shift = wanted - y;
        return wanted;
    }

    // Terceiro translate do render: o início da lista de mensagens, em (x, y + 32)
    @ModifyArg(method = "render", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 2))
    private float pokeverieAjustes$belowTracker(float y) {
        if (pokeverieAjustes$shift == 0F) {
            pokeverieAjustes$top = Float.NaN;
            return y;
        }
        pokeverieAjustes$top = y + pokeverieAjustes$shift;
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
