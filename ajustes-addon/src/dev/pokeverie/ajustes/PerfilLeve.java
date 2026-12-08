package dev.pokeverie.ajustes;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Perfil leve (PCs com 8 GB): o ZIP Lite (tools/perfil_leve.py) traz configs de mods prontas e o aviso
 * config/pokeverie_ajustes/perfil-leve.txt. Na abertura seguinte, aplica as opções de vídeo que
 * ficam no options.txt (já lido a esta altura), desativa o Distant Horizons na lista de mods e
 * renomeia o aviso, para valer uma vez só.
 */
final class PerfilLeve {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");

    private PerfilLeve() {
    }

    @SuppressWarnings("resource") // Minecraft é AutoCloseable, mas a instância é a do jogo
    static void applyIfRequested(Path game) {
        Path marker = game.resolve("config/pokeverie_ajustes/perfil-leve.txt");
        if (!Files.isRegularFile(marker)) {
            return;
        }
        try {
            Options options = Minecraft.getInstance().options;
            set(() -> options.renderDistance().set(6));
            set(() -> options.mipmapLevels().set(2));
            set(() -> options.simulationDistance().set(5));
            set(() -> options.biomeBlendRadius().set(1));
            options.save();
            disableDistantHorizons(game.resolve("mods"));
            Files.move(marker, marker.resolveSibling("perfil-leve-aplicado.txt"), StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Perfil leve aplicado: distância 6, simulação 5, mistura de biomas 1, mipmap 2, sem Distant Horizons");
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Não deu para aplicar o perfil leve", error);
        }
    }

    /**
     * Renomeia o jar do Distant Horizons para .jar.disabled, como o Prism faz ao desmarcar um mod;
     * vale a partir da próxima abertura (nesta, a config do perfil já deixa o DH sem renderizar).
     * Se o sistema não deixar renomear o jar em uso, tenta de novo ao fechar o jogo.
     */
    private static void disableDistantHorizons(Path mods) {
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(mods, "DistantHorizons*.jar")) {
            for (Path jar : jars) {
                Path disabled = jar.resolveSibling(jar.getFileName() + ".disabled");
                try {
                    Files.move(jar, disabled, StandardCopyOption.REPLACE_EXISTING);
                    LOGGER.info("Perfil leve: Distant Horizons desativado ({})", disabled.getFileName());
                } catch (IOException inUse) {
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                        try {
                            Files.move(jar, disabled, StandardCopyOption.REPLACE_EXISTING);
                        } catch (IOException ignored) {
                            // Fica ligado na lista; a config do perfil mantém o DH sem renderizar
                        }
                    }, "Perfil leve: desativa o Distant Horizons"));
                    LOGGER.info("Perfil leve: o Distant Horizons será desativado ao fechar o jogo");
                }
            }
        } catch (IOException error) {
            LOGGER.warn("Perfil leve: não deu para procurar o Distant Horizons em {}", mods);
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
