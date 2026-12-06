package dev.pokeverie.ajustes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

/**
 * Draws Cobblemon's own move cards in the "swap move" list of the Pokémon summary, in place of
 * Cobblemon Party Extras' tiles.
 *
 * <p>Party Extras cancels {@code MoveSwapScreen$MoveSlot.render} at HEAD and draws its tile, unless
 * the slot's {@code move} field is null. The list hides the move right before calling the entry's
 * render, and the slot puts it back where Cobblemon first reads it, after Party Extras' handler has
 * returned. Party Extras' extras (dimmed future moves with their level, and the move tooltip) are
 * then drawn over Cobblemon's card.
 *
 * <p>Cobblemon, Party Extras and the client classes are not on the add-on's compile classpath, so
 * everything is reached by reflection. Any failure turns the feature off and leaves the slot as is.
 */
public final class MoveSwapTiles {
    private static final System.Logger LOGGER = System.getLogger("pokeverie_ajustes");
    private static final String SCREEN = "com.cobblemon.mod.common.client.gui.summary.widgets.screens.moves.MoveSwapScreen";
    private static final String SLOT = SCREEN + "$MoveSlot";
    private static final String TRACKER = "party.extras.cobblemon.client.MoveSwapCategoryTracker";
    private static final String TOOLTIP = "party.extras.cobblemon.client.tooltip.MoveTooltipHelper";
    private static final int TILE_HEIGHT = 18;
    private static final int DISABLED_COLOR = 0x90000000;

    private static boolean lookedUp;
    private static boolean available;
    private static Method getEntry;
    private static Field moveField;
    private static Method isActive;
    private static Method isSeparator;
    private static Method isDisabledMove;
    private static Method getFutureMoveLevel;
    private static Method isMouseOverDropdown;
    private static Method getCurrentPokemon;
    private static Method setHoveredMove;
    private static Method moveName;
    private static Method fill;
    private static Method pose;
    private static Method pushPose;
    private static Method scale;
    private static Method popPose;
    private static Method drawString;
    private static Method minecraft;
    private static Field font;
    private static Method width;

    private static Object hiddenSlot;
    private static Object hiddenMove;

    private MoveSwapTiles() {
    }

    /** AbstractSelectionList.renderItem HEAD: hides the move of a swap-list slot from Party Extras. */
    public static void beforeItem(Object list, int index) {
        restore();
        if (!list.getClass().getName().equals(SCREEN) || !lookUp(list.getClass().getClassLoader())) {
            return;
        }
        try {
            Object slot = getEntry.invoke(list, index);
            if (slot == null || !slot.getClass().getName().equals(SLOT)) {
                return;
            }
            Object move = moveField.get(slot);
            if (move == null) {
                return;
            }
            moveField.set(slot, null);
            hiddenSlot = slot;
            hiddenMove = move;
        } catch (ReflectiveOperationException | RuntimeException e) {
            disable(e);
        }
    }

    /** MoveSlot.render, where Cobblemon first reads the move, and renderItem RETURN. */
    public static void restore() {
        if (hiddenSlot == null) {
            return;
        }
        try {
            moveField.set(hiddenSlot, hiddenMove);
        } catch (ReflectiveOperationException | RuntimeException e) {
            disable(e);
        } finally {
            hiddenSlot = null;
            hiddenMove = null;
        }
    }

    /** MoveSlot.render RETURN: Party Extras' dimmed future moves, level label and move tooltip. */
    public static void afterSlot(Object slot, Object graphics, int index, int top, int left, int width,
                                 int mouseX, int mouseY, boolean hovered) {
        if (!available || hiddenSlot != null) {
            return;
        }
        try {
            if (isSeparator != null && (boolean) isActive.invoke(null) && (boolean) isSeparator.invoke(null, index)) {
                return;
            }
            Object move = moveField.get(slot);
            if (move == null || isDisabledMove == null) {
                return;
            }
            if ((boolean) isDisabledMove.invoke(null, move)) {
                // The type icon sits 9 px left of the card.
                fill.invoke(graphics, left - 9, top, left + width, top + TILE_HEIGHT, DISABLED_COLOR);
                int level = (int) getFutureMoveLevel.invoke(null, (String) moveName.invoke(move));
                if (level > 0) {
                    drawLevel(graphics, level, left, top);
                }
            }
            if (hovered && setHoveredMove != null && !(boolean) isMouseOverDropdown.invoke(null, mouseX, mouseY)) {
                setHoveredMove.invoke(null, move, getCurrentPokemon.invoke(null), mouseX, mouseY, mouseX <= left + width / 2);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            disable(e);
        }
    }

    // Same size and style as the move name (Cobblemon draws it at half scale with a shadow), right
    // aligned just left of the damage category icon at left + 77.
    private static void drawLevel(Object graphics, int level, int left, int top) throws ReflectiveOperationException {
        String pattern = Language.getInstance().getOrDefault("pokeverie_ptbr.party_extras.future_level", "Lv. %s");
        Component text = Component.literal(String.format(pattern, level));
        Object gameFont = font.get(minecraft.invoke(null));
        int textWidth = (int) width.invoke(gameFont, text);
        Object stack = pose.invoke(graphics);
        pushPose.invoke(stack);
        scale.invoke(stack, 0.5F, 0.5F, 1.0F);
        drawString.invoke(graphics, gameFont, text, (left + 75) * 2 - textWidth, top * 2 + 7, 0xFFFFFF, true);
        popPose.invoke(stack);
    }

    private static boolean lookUp(ClassLoader loader) {
        if (lookedUp) {
            return available;
        }
        lookedUp = true;
        try {
            Class<?> list = Class.forName("net.minecraft.client.gui.components.AbstractSelectionList", false, loader);
            getEntry = list.getDeclaredMethod("getEntry", int.class);
            getEntry.setAccessible(true);
            Class<?> slot = Class.forName(SLOT, false, loader);
            moveField = slot.getDeclaredField("move");
            moveField.setAccessible(true);
            Class<?> moveTemplate = moveField.getType();
            moveName = moveTemplate.getMethod("getName");

            Class<?> graphics = Class.forName("net.minecraft.client.gui.GuiGraphics", false, loader);
            Class<?> poseStack = Class.forName("com.mojang.blaze3d.vertex.PoseStack", false, loader);
            Class<?> fontClass = Class.forName("net.minecraft.client.gui.Font", false, loader);
            Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft", false, loader);
            fill = graphics.getMethod("fill", int.class, int.class, int.class, int.class, int.class);
            pose = graphics.getMethod("pose");
            pushPose = poseStack.getMethod("pushPose");
            scale = poseStack.getMethod("scale", float.class, float.class, float.class);
            popPose = poseStack.getMethod("popPose");
            drawString = graphics.getMethod("drawString", fontClass, Component.class, int.class, int.class, int.class, boolean.class);
            minecraft = minecraftClass.getMethod("getInstance");
            font = minecraftClass.getField("font");
            width = fontClass.getMethod("width", FormattedText.class);
            available = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.log(System.Logger.Level.WARNING, "Cobblemon move cards in the move swap list are off", e);
            return false;
        }
        // Party Extras is optional: without it the slot keeps Cobblemon's card and nothing is added.
        try {
            Class<?> tracker = Class.forName(TRACKER, false, loader);
            Class<?> moveTemplate = moveField.getType();
            isActive = tracker.getMethod("isActive");
            isSeparator = tracker.getMethod("isSeparator", int.class);
            isDisabledMove = tracker.getMethod("isDisabledMove", moveTemplate);
            getFutureMoveLevel = tracker.getMethod("getFutureMoveLevel", String.class);
            isMouseOverDropdown = tracker.getMethod("isMouseOverDropdown", int.class, int.class);
            getCurrentPokemon = tracker.getMethod("getCurrentPokemon");
            setHoveredMove = Class.forName(TOOLTIP, false, loader).getMethod("setHoveredMove",
                moveTemplate, getCurrentPokemon.getReturnType(), int.class, int.class, boolean.class);
        } catch (ReflectiveOperationException | RuntimeException e) {
            isSeparator = null;
            isDisabledMove = null;
            setHoveredMove = null;
        }
        return true;
    }

    private static void disable(Throwable e) {
        if (available) {
            available = false;
            LOGGER.log(System.Logger.Level.WARNING, "Cobblemon move cards in the move swap list are off", e);
        }
    }
}
