package dev.pokeverie.ajustes;

import java.io.DataInputStream;
import java.io.InputStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Grade do PC (pc_screen_overlay.png). O Cobblemon 1.8 a desenha com 174x155;
 * pacotes feitos para versões anteriores, como o Cobblemon Grass Classic PC, trazem
 * a textura com uma borda brilhante em volta (208x189). Nesse caso a borda fica
 * do lado de fora, em vez de a grade ser espremida e sair do lugar dos espaços.
 */
public final class PcOverlay {
    public static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/pc/pc_screen_overlay.png");
    private static final int WIDTH = 174;
    private static final int HEIGHT = 155;

    private static volatile int border;

    private PcOverlay() {
    }

    public static void reload(ResourceManager resources) {
        int found = 0;
        Resource resource = resources.getResource(TEXTURE).orElse(null);
        if (resource != null) {
            try (InputStream input = resource.open(); DataInputStream data = new DataInputStream(input)) {
                data.skipNBytes(16); // assinatura do PNG e cabeçalho do bloco IHDR
                int width = data.readInt();
                int height = data.readInt();
                int extra = width - WIDTH;
                if (extra > 0 && extra == height - HEIGHT && extra % 2 == 0 && width < 2 * WIDTH) {
                    found = extra / 2;
                }
            } catch (Exception ignored) {
                // textura ilegível: desenha como o Cobblemon
            }
        }
        border = found;
    }

    public static int border() {
        return border;
    }
}
