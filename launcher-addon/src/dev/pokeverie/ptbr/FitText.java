package dev.pokeverie.ptbr;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.network.chat.FormattedText;

/**
 * Shrinks a centered button label that is wider than its button, instead of cutting it.
 * The client classes are not on the add-on's compile classpath, so they are reached by reflection.
 */
public final class FitText {
    private static final System.Logger LOGGER = System.getLogger("pokeverie_ptbr");
    private static final int PADDING = 4;

    private static boolean lookedUp;
    private static boolean available;
    private static Method pose;
    private static Method pushPose;
    private static Method translate;
    private static Method scale;
    private static Method popPose;
    private static Method minecraft;
    private static Field font;
    private static Method width;
    private static boolean pushed;
    private static boolean warned;

    private FitText() {
    }

    /** Before the label is drawn centered on (x + w / 2, y + (h - 8) / 2): scales it down to fit w - 4. */
    public static void begin(Object graphics, FormattedText label, int x, int y, int w, int h) {
        pushed = false;
        if (label == null || !lookUp(graphics.getClass().getClassLoader())) {
            return;
        }
        try {
            int textWidth = (int) width.invoke(font.get(minecraft.invoke(null)), label);
            int room = Math.max(1, w - PADDING);
            if (textWidth <= room) {
                return;
            }
            float factor = (float) room / textWidth;
            float centerX = x + w / 2;
            float centerY = y + (h - 8) / 2 + 4;
            Object stack = pose.invoke(graphics);
            pushPose.invoke(stack);
            pushed = true;
            translate.invoke(stack, centerX, centerY, 0.0F);
            scale.invoke(stack, factor, factor, 1.0F);
            translate.invoke(stack, -centerX, -centerY, 0.0F);
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
        }
    }

    /** After the label is drawn. */
    public static void end(Object graphics) {
        if (!pushed) {
            return;
        }
        pushed = false;
        try {
            popPose.invoke(pose.invoke(graphics));
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
        }
    }

    /** The label is cut to this width only when the fitting is off. */
    public static int cutWidth(int width) {
        return available || !lookedUp ? Integer.MAX_VALUE : width;
    }

    private static boolean lookUp(ClassLoader loader) {
        if (lookedUp) {
            return available;
        }
        lookedUp = true;
        try {
            Class<?> graphics = Class.forName("net.minecraft.client.gui.GuiGraphics", false, loader);
            Class<?> poseStack = Class.forName("com.mojang.blaze3d.vertex.PoseStack", false, loader);
            Class<?> fontClass = Class.forName("net.minecraft.client.gui.Font", false, loader);
            Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft", false, loader);
            pose = graphics.getMethod("pose");
            pushPose = poseStack.getMethod("pushPose");
            translate = poseStack.getMethod("translate", float.class, float.class, float.class);
            scale = poseStack.getMethod("scale", float.class, float.class, float.class);
            popPose = poseStack.getMethod("popPose");
            minecraft = minecraftClass.getMethod("getInstance");
            font = minecraftClass.getField("font");
            width = fontClass.getMethod("width", FormattedText.class);
            available = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
        }
        return available;
    }

    private static void fail(Throwable e) {
        if (!warned) {
            warned = true;
            LOGGER.log(System.Logger.Level.WARNING, "Could not fit a button label; labels are cut instead", e);
        }
        lookedUp = true;
        available = false;
    }
}
