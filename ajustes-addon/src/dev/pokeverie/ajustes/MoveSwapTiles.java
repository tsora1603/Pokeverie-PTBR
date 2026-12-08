package dev.pokeverie.ajustes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cartões de golpe do próprio Cobblemon na lista de troca de golpes do resumo, no lugar dos do
 * Cobblemon Party Extras.
 *
 * <p>O Party Extras cancela {@code MoveSwapScreen$MoveSlot.render} no início e desenha o cartão dele,
 * a não ser que o campo {@code move} do espaço esteja nulo. A lista esconde o golpe logo antes de
 * desenhar o espaço (MoveSwapListMixin), e o espaço o devolve onde o Cobblemon o lê pela primeira vez,
 * depois que o Party Extras já passou (MoveSwapSlotMixin). Os extras do Party Extras (golpes futuros
 * escurecidos, com o nível, e o tooltip do golpe) são desenhados por cima do cartão do Cobblemon.
 *
 * <p>O Cobblemon e o Party Extras não estão no classpath de compilação, então são acessados por
 * reflexão. Qualquer falha desliga o recurso e deixa o espaço como está.
 */
public final class MoveSwapTiles {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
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
    private static Method moveName;
    // Party Extras (opcional)
    private static Method isActive;
    private static Method isSeparator;
    private static Method isDisabledMove;
    private static Method getFutureMoveLevel;
    private static Method isMouseOverDropdown;
    private static Method getCurrentPokemon;
    private static Method setHoveredMove;
    private static Object hiddenSlot;
    private static Object hiddenMove;

    private MoveSwapTiles() {
    }

    /** Início de AbstractSelectionList.renderItem: esconde do Party Extras o golpe do espaço da lista de troca. */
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
        } catch (ReflectiveOperationException | RuntimeException error) {
            disable(error);
        }
    }

    /** Devolve o golpe escondido: onde o Cobblemon o lê em MoveSlot.render e no fim de renderItem. */
    public static void restore() {
        if (hiddenSlot == null) {
            return;
        }
        try {
            moveField.set(hiddenSlot, hiddenMove);
        } catch (ReflectiveOperationException | RuntimeException error) {
            disable(error);
        } finally {
            hiddenSlot = null;
            hiddenMove = null;
        }
    }

    /** Fim de MoveSlot.render: golpes futuros escurecidos com o nível e o tooltip do golpe, do Party Extras. */
    public static void afterSlot(Object slot, GuiGraphics graphics, int index, int top, int left, int width,
                                 int mouseX, int mouseY, boolean hovered) {
        if (!available || hiddenSlot != null || isDisabledMove == null) {
            return;
        }
        try {
            if ((boolean) isActive.invoke(null) && (boolean) isSeparator.invoke(null, index)) {
                return;
            }
            Object move = moveField.get(slot);
            if (move == null) {
                return;
            }
            if ((boolean) isDisabledMove.invoke(null, move)) {
                // O ícone do tipo fica 9 px à esquerda do cartão
                graphics.fill(left - 9, top, left + width, top + TILE_HEIGHT, DISABLED_COLOR);
                int level = (int) getFutureMoveLevel.invoke(null, (String) moveName.invoke(move));
                if (level > 0) {
                    drawLevel(graphics, level, left, top);
                }
            }
            if (hovered && !(boolean) isMouseOverDropdown.invoke(null, mouseX, mouseY)) {
                setHoveredMove.invoke(null, move, getCurrentPokemon.invoke(null), mouseX, mouseY, mouseX <= left + width / 2);
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            disable(error);
        }
    }

    // Mesmo tamanho e estilo do nome do golpe (o Cobblemon o desenha em meia escala, com sombra),
    // alinhado à direita, logo à esquerda do ícone da categoria de dano, em left + 77
    @SuppressWarnings("resource") // Minecraft é AutoCloseable, mas a instância é a do jogo
    private static void drawLevel(GuiGraphics graphics, int level, int left, int top) {
        String pattern = Language.getInstance().getOrDefault("pokeverie_ptbr.party_extras.future_level", "Lv. %s");
        Component text = Component.literal(String.format(pattern, level));
        Font font = Minecraft.getInstance().font;
        graphics.pose().pushPose();
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, text, (left + 75) * 2 - font.width(text), top * 2 + 7, 0xFFFFFF, true);
        graphics.pose().popPose();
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
            moveField = Class.forName(SLOT, false, loader).getDeclaredField("move");
            moveField.setAccessible(true);
            moveName = moveField.getType().getMethod("getName");
            available = true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            LOGGER.warn("Cartões de golpe do Cobblemon na lista de troca desligados", error);
            return false;
        }
        // Sem o Party Extras, o espaço fica só com o cartão do Cobblemon
        try {
            Class<?> tracker = Class.forName(TRACKER, false, loader);
            Class<?> moveTemplate = moveField.getType();
            isActive = tracker.getMethod("isActive");
            isSeparator = tracker.getMethod("isSeparator", int.class);
            getFutureMoveLevel = tracker.getMethod("getFutureMoveLevel", String.class);
            isMouseOverDropdown = tracker.getMethod("isMouseOverDropdown", int.class, int.class);
            getCurrentPokemon = tracker.getMethod("getCurrentPokemon");
            setHoveredMove = Class.forName(TOOLTIP, false, loader).getMethod("setHoveredMove",
                moveTemplate, getCurrentPokemon.getReturnType(), int.class, int.class, boolean.class);
            isDisabledMove = tracker.getMethod("isDisabledMove", moveTemplate);
        } catch (ReflectiveOperationException | RuntimeException error) {
            isDisabledMove = null;
        }
        return true;
    }

    private static void disable(Throwable error) {
        if (available) {
            available = false;
            LOGGER.warn("Cartões de golpe do Cobblemon na lista de troca desligados", error);
        }
    }
}
