package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.cobblemon.mod.common.api.types.ElementalType;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Tooltip clássico de golpe do Battle Extras: a descrição fica num painel à direita, acima das 3
// listras de efetividade (uma por alvo). Em PT-BR ela costuma passar de 8 linhas e invadir as
// listras. Quando não cabe, a descrição é desenhada aqui com uma fonte menor, rearrumada na mesma
// largura, até caber acima da primeira listra.
@Mixin(targets = "name.modid.client.CustomTooltipRenderer", remap = false)
abstract class MoveTooltipDescriptionMixin {
    /** Posição, largura (em pixels do tooltip) e escala originais da descrição. */
    @Unique
    private static final int pokeverieAjustes$X = 106;
    @Unique
    private static final float pokeverieAjustes$TOP = 7;
    @Unique
    private static final float pokeverieAjustes$WIDTH = 104 * 0.78f;
    @Unique
    private static final float pokeverieAjustes$SCALE = 0.78f;
    @Unique
    private static final float pokeverieAjustes$LINE = 10;
    /** Topo da primeira listra de efetividade. */
    @Unique
    private static final float pokeverieAjustes$BOTTOM = 84;
    @Unique
    private static final float pokeverieAjustes$MIN_SCALE = 0.4f;
    @Unique
    private static Field pokeverieAjustes$cache;
    @Unique
    private static Field pokeverieAjustes$description;
    @Unique
    private static boolean pokeverieAjustes$broken;
    /** A descrição deste quadro já foi desenhada aqui: o laço original não desenha nada. */
    @Unique
    private static boolean pokeverieAjustes$drawn;
    /** Última descrição rearrumada e o resultado, para não refazer a cada quadro com o tooltip aberto. */
    @Unique
    private static List<String> pokeverieAjustes$lastWrapped = List.of();
    @Unique
    private static List<String> pokeverieAjustes$lastLayout = List.of();
    @Unique
    private static float pokeverieAjustes$lastScale;

    @Inject(method = "renderVanillaStyleMoveTooltip(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;IIILcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;I[I)V",
        require = 0, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lname/modid/client/CustomTooltipRenderer;getVanillaTooltipData(Ljava/util/List;Lnet/minecraft/client/gui/Font;)Lname/modid/client/CustomTooltipRenderer$VanillaTooltipData;"))
    private static void pokeverieAjustes$drawDescription(GuiGraphics graphics, List<Component> lines, int mouseX, int mouseY,
                                                        int typeHue, ElementalType type, DamageCategory category,
                                                        int anchorBottomY, int[] tileBounds, CallbackInfo callback) {
        pokeverieAjustes$drawn = false;
        List<String> wrapped = pokeverieAjustes$descriptionLines();
        if (wrapped == null || pokeverieAjustes$fits(wrapped.size(), pokeverieAjustes$SCALE)) {
            return;
        }
        @SuppressWarnings("resource") Font font = Minecraft.getInstance().font;
        if (!wrapped.equals(pokeverieAjustes$lastWrapped)) {
            String text = String.join(" ", wrapped);
            float scale = pokeverieAjustes$SCALE;
            List<String> layout = wrapped;
            while (scale > pokeverieAjustes$MIN_SCALE) {
                scale -= 0.02f;
                layout = pokeverieAjustes$wrap(text, font, pokeverieAjustes$WIDTH / scale);
                if (pokeverieAjustes$fits(layout.size(), scale)) {
                    break;
                }
            }
            pokeverieAjustes$lastWrapped = List.copyOf(wrapped);
            pokeverieAjustes$lastLayout = layout;
            pokeverieAjustes$lastScale = scale;
        }
        List<String> layout = pokeverieAjustes$lastLayout;
        float scale = pokeverieAjustes$lastScale;
        float line = pokeverieAjustes$LINE * scale / pokeverieAjustes$SCALE;
        float y = pokeverieAjustes$TOP;
        for (String text1 : layout) {
            graphics.pose().pushPose();
            graphics.pose().translate(pokeverieAjustes$X, y, 0);
            graphics.pose().scale(scale, scale, 1);
            graphics.drawString(font, text1, 0, 0, -1, false);
            graphics.pose().popPose();
            y += line;
        }
        pokeverieAjustes$drawn = true;
    }

    @Redirect(method = "renderVanillaStyleMoveTooltip(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;IIILcom/cobblemon/mod/common/api/types/ElementalType;Lcom/cobblemon/mod/common/api/moves/categories/DamageCategory;I[I)V",
        require = 0, at = @At(value = "INVOKE",
        target = "Lname/modid/client/CustomTooltipRenderer;trimWrappedLinesForVanillaPanel(Ljava/util/List;Lnet/minecraft/client/gui/Font;)Ljava/util/List;"))
    private static List<String> pokeverieAjustes$skipDrawn(List<String> lines, Font font) {
        return pokeverieAjustes$drawn ? List.of() : lines;
    }

    /** Se n linhas na escala dada terminam acima da primeira listra. */
    @Unique
    private static boolean pokeverieAjustes$fits(int count, float scale) {
        float line = pokeverieAjustes$LINE * scale / pokeverieAjustes$SCALE;
        return pokeverieAjustes$TOP + (count - 1) * line + 8 * scale <= pokeverieAjustes$BOTTOM;
    }

    @Unique
    private static List<String> pokeverieAjustes$wrap(String text, Font font, float width) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            if (current.length() > 0 && font.width(current + " " + word) > width) {
                result.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(word);
        }
        if (current.length() > 0) {
            result.add(current.toString());
        }
        return result;
    }

    /** Linhas da descrição do tooltip atual (do cache do Battle Extras), ou null. */
    @Unique
    @SuppressWarnings("unchecked")
    private static List<String> pokeverieAjustes$descriptionLines() {
        if (pokeverieAjustes$broken) {
            return null;
        }
        try {
            if (pokeverieAjustes$cache == null) {
                Field cache = Class.forName("name.modid.client.CustomTooltipRenderer").getDeclaredField("cachedVanillaTooltipData");
                cache.setAccessible(true);
                Field description = cache.getType().getDeclaredField("descriptionLines");
                description.setAccessible(true);
                pokeverieAjustes$description = description;
                pokeverieAjustes$cache = cache;
            }
            Object data = pokeverieAjustes$cache.get(null);
            Object lines = data == null ? null : pokeverieAjustes$description.get(data);
            return lines instanceof List<?> list ? (List<String>) list : null;
        } catch (ReflectiveOperationException | RuntimeException error) {
            pokeverieAjustes$broken = true;
            return null;
        }
    }
}
