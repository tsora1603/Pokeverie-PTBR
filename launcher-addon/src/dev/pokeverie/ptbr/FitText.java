package dev.pokeverie.ptbr;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;

/** Rótulo centrado de botão mais largo que o botão: encolhe para caber, em vez de ser cortado. */
public final class FitText {
    private static final int PADDING = 4;
    private static boolean pushed;

    private FitText() {
    }

    /** Antes do rótulo, centrado em (x + w / 2, y + (h - 8) / 2): encolhe-o para caber em w - 4. */
    @SuppressWarnings("resource") // Minecraft é AutoCloseable, mas a instância é a do jogo
    public static void begin(GuiGraphics graphics, FormattedText label, int x, int y, int w, int h) {
        pushed = false;
        if (label == null) {
            return;
        }
        int textWidth = Minecraft.getInstance().font.width(label);
        int room = Math.max(1, w - PADDING);
        if (textWidth <= room) {
            return;
        }
        float factor = (float) room / textWidth;
        float centerX = x + w / 2;
        float centerY = y + (h - 8) / 2 + 4;
        graphics.pose().pushPose();
        pushed = true;
        graphics.pose().translate(centerX, centerY, 0.0F);
        graphics.pose().scale(factor, factor, 1.0F);
        graphics.pose().translate(-centerX, -centerY, 0.0F);
    }

    /** Depois do rótulo. */
    public static void end(GuiGraphics graphics) {
        if (pushed) {
            pushed = false;
            graphics.pose().popPose();
        }
    }
}
