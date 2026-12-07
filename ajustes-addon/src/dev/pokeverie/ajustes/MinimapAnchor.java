package dev.pokeverie.ajustes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Onde termina o minimapa do Xaero, em unidades da interface do Minecraft.
 * O Xaero desenha com escala própria (2 em telas de até 1499 px de altura),
 * então a borda de baixo muda com a tela e com o tamanho escolhido no minimapa.
 */
public final class MinimapAnchor {
    /** Moldura, linha das coordenadas e o respiro até o quadro de missões, em pixels do Xaero. */
    private static final int BELOW_MAP = 36;

    private static boolean looked;
    private static Field hudMod;
    private static Method hudConfigs;
    private static Method clientConfigManager;
    private static Method minimapScale;
    private static Method minimapSize;

    private MinimapAnchor() {
    }

    /** Borda de baixo do minimapa mais o respiro, ou NaN sem o Xaero. */
    public static double bottom(double guiScale) {
        if (!looked) {
            looked = true;
            look();
        }
        if (minimapSize == null) {
            return Double.NaN;
        }
        try {
            Object mod = hudMod.get(null);
            if (mod == null) {
                return Double.NaN;
            }
            Object manager = clientConfigManager.invoke(hudConfigs.invoke(mod));
            float scale = (Float) minimapScale.invoke(null, manager);
            int size = (Integer) minimapSize.invoke(null);
            return (size + BELOW_MAP) * scale / Math.max(1.0, guiScale);
        } catch (Throwable error) {
            return Double.NaN;
        }
    }

    private static void look() {
        try {
            Class<?> mod = Class.forName("xaero.common.HudMod");
            hudMod = mod.getField("INSTANCE");
            hudConfigs = mod.getMethod("getHudConfigs");
            clientConfigManager = hudConfigs.getReturnType().getMethod("getClientConfigManager");
            Class<?> manager = Class.forName("xaero.lib.client.config.ClientConfigManager");
            minimapScale = Class.forName("xaero.hud.gui.util.GuiUtils").getMethod("getMinimapScale", manager);
            minimapSize = Class.forName("xaero.hud.minimap.config.util.MinimapConfigClientUtils").getMethod("getEffectiveMinimapSize");
        } catch (ReflectiveOperationException | LinkageError missing) {
            minimapSize = null;
        }
    }
}
