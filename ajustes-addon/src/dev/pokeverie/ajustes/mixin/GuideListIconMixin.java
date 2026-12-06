package dev.pokeverie.ajustes.mixin;

import java.lang.reflect.Method;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Arc Quest centres the 16 px guide icon in the whole 24 px list row (top + 4), while the title
// starts at top + 3, the summary ends around top + 18, and the hover/selected card is only 22 px
// tall (with the Pokémon style's darker lower edge it looks shorter still). The icon ends up about
// 2 px below the text and the card, so draw it 2 px higher. The ORE style lays rows out on its
// own content box and is left alone.
// Arc Quest is not on the add-on's compile classpath, so HudDraw is reached by reflection.
@Mixin(targets = "org.arcadia.arc_quest.client.hud.guide.GuideListPanel", remap = false)
abstract class GuideListIconMixin {
    @Unique
    private static final int ICON_SHIFT = 2;
    @Unique
    private static Method pokeverieAjustes$isOre;
    @Unique
    private static boolean pokeverieAjustes$lookedUp;

    @ModifyArg(method = "renderGuideRow", require = 0, index = 3, at = @At(value = "INVOKE",
        target = "Lorg/arcadia/arc_quest/client/hud/guide/GuideIconRenderer;draw(Lnet/minecraft/client/gui/GuiGraphics;Lorg/arcadia/arc_quest/guide/api/GuideVisualConfig;II)V"))
    private int pokeverieAjustes$iconY(int y) {
        return pokeverieAjustes$ore() ? y : y - ICON_SHIFT;
    }

    // Keeps JEI's hover area for the icon where the icon is drawn.
    @ModifyArg(method = "renderGuideRow", require = 0, index = 6, at = @At(value = "INVOKE",
        target = "Lorg/arcadia/arc_quest/client/compat/jei/screen/JeiScreenIngredients;guideIcon(Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/gui/GuiGraphics;Lorg/arcadia/arc_quest/guide/api/GuideDefinition;ILnet/minecraft/world/item/ItemStack;DDDD)V"))
    private double pokeverieAjustes$jeiIconY(double y) {
        return pokeverieAjustes$ore() ? y : y - ICON_SHIFT;
    }

    @Unique
    private static boolean pokeverieAjustes$ore() {
        if (!pokeverieAjustes$lookedUp) {
            pokeverieAjustes$lookedUp = true;
            try {
                pokeverieAjustes$isOre = Class.forName("org.arcadia.arc_quest.client.hud.style.HudDraw", false,
                    GuideListIconMixin.class.getClassLoader()).getMethod("isOre");
            } catch (ReflectiveOperationException | RuntimeException e) {
                pokeverieAjustes$isOre = null;
            }
        }
        if (pokeverieAjustes$isOre == null) {
            return false;
        }
        try {
            return (boolean) pokeverieAjustes$isOre.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }
}
