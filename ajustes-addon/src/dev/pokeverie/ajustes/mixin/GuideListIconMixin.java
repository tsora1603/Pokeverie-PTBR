package dev.pokeverie.ajustes.mixin;

import java.lang.reflect.Method;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Lista de guias do Arc Quest: o ícone de 16 px é centrado na linha inteira de 24 px (top + 4), mas o título
// começa em top + 3, o resumo termina perto de top + 18 e o destaque da linha tem só 22 px (no estilo
// Pokémon, a borda de baixo mais escura o faz parecer ainda menor). O ícone ficava uns 2 px abaixo do texto e
// do destaque, então sobe 2 px. O estilo ORE monta as linhas na própria caixa e fica como está.
// O Arc Quest não está no classpath de compilação, então HudDraw é acessado por reflexão.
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

    // A área do JEI para o ícone acompanha o ícone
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
