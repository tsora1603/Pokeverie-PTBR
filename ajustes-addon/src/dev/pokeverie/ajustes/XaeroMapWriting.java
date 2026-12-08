package dev.pokeverie.ajustes;

import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ritmo de escrita do mapa-múndi da Xaero (XaeroMapWriteRateMixin). A Xaero reescreve os chunks ao
 * redor do jogador a 1.500 por segundo, o que refaz a área visível várias vezes por segundo. No perfil
 * leve (aviso do Perfil-Leve-8GB.zip presente, aplicado ou não) passa a 500 por segundo: mudanças em
 * áreas já mapeadas aparecem no mapa em menos de um segundo, em vez de ~0,2 s.
 */
public final class XaeroMapWriting {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final int LIGHT_TILES_PER_SECOND = 500;
    private static Boolean light;

    private XaeroMapWriting() {
    }

    public static int tilesPerSecond(int original) {
        if (light == null) {
            Path dir = FMLPaths.GAMEDIR.get().resolve("config/pokeverie_ajustes");
            light = Files.isRegularFile(dir.resolve("perfil-leve.txt"))
                || Files.isRegularFile(dir.resolve("perfil-leve-aplicado.txt"));
            if (light) {
                LOGGER.info("Perfil leve: mapa-múndi da Xaero escrito a {} chunks por segundo", LIGHT_TILES_PER_SECOND);
            }
        }
        return light ? LIGHT_TILES_PER_SECOND : original;
    }
}
