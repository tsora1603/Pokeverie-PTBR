package dev.pokeverie.ajustes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/**
 * Perfil leve (PCs com 8 GB): o anexo Perfil-Leve-8GB.zip traz configs de mods prontas e o aviso
 * config/pokeverie_ajustes/perfil-leve.txt. Na abertura seguinte, aplica as opções de vídeo que
 * ficam no options.txt (já lido a esta altura) e renomeia o aviso, para valer uma vez só.
 */
final class PerfilLeve {
    private static final System.Logger LOGGER = System.getLogger(PerfilLeve.class.getName());

    private PerfilLeve() {
    }

    static void applyIfRequested(Path game) {
        Path marker = game.resolve("config/pokeverie_ajustes/perfil-leve.txt");
        if (!Files.isRegularFile(marker)) {
            return;
        }
        try {
            Options options = Minecraft.getInstance().options;
            set(() -> options.renderDistance().set(6));
            set(() -> options.mipmapLevels().set(2));
            set(() -> options.entityShadows().set(false));
            options.save();
            Files.move(marker, marker.resolveSibling("perfil-leve-aplicado.txt"), StandardCopyOption.REPLACE_EXISTING);
            LOGGER.log(System.Logger.Level.INFO, "Perfil leve aplicado: distância 6, mipmap 2, sem sombras de entidades");
        } catch (IOException | RuntimeException error) {
            LOGGER.log(System.Logger.Level.WARNING, "Não deu para aplicar o perfil leve", error);
        }
    }

    // O valor muda antes do aviso de mudança, que pode falhar com o jogo ainda abrindo
    private static void set(Runnable change) {
        try {
            change.run();
        } catch (RuntimeException ignored) {
        }
    }
}
