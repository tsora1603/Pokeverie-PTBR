package dev.pokeverie.ajustes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pacotes que o Prism, ao importar o ZIP do CurseForge, baixa para a pasta mods/: na primeira abertura,
 * os pacotes de recursos vão para resourcepacks/ (alguns com o nome que o options.txt do pack espera) e os
 * shaders para shaderpacks/. Não sobrescreve o que já estiver lá.
 */
final class LauncherPacks {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    /** Nome do arquivo baixado -> nome em resourcepacks/. */
    private static final Map<String, String> RESOURCE_PACKS = Map.ofEntries(
        Map.entry("Cobblemon 3D Poké Rods 1.0.zip", "Cobblemon 3D Poké Rods 1.0.zip"),
        Map.entry("Cobblemon 3D Poke\u0301 Rods 1.0.zip", "Cobblemon 3D Poké Rods 1.0.zip"),
        Map.entry("E19-Cobblemon-Minimap-Icons.zip", "E19 Cobblemon Minimap Icons.zip"),
        Map.entry("HumanEraVillagersIllagers[3.91.6].zip", "HumanEraVillagersIllagers[3.91.6].zip"),
        Map.entry("[Chilli´s] punchy! cobblemon.zip", "[Chilli´s] punchy! cobblemon.zip"),
        Map.entry("[Chilli´s] punchy- cobblemon.zip", "[Chilli´s] punchy! cobblemon.zip"),
        Map.entry("CqsAnimation.zip", "CqsAnimation.zip"),
        Map.entry("RCT Trainers+ [1.7] v2.2.zip", "RCT Trainers+ [1.7] v2.2.zip"),
        Map.entry("curviercobblemon.zip", "curviercobblemon.zip"),
        Map.entry("Cobblemon Grass Classic PC.zip", "Cobblemon Grass Classic PC.zip"),
        Map.entry("Cobblemon Classic Grass Pack v1.0 MC1.21.1.zip", "Cobblemon Classic Grass Pack v1.0 MC1.21.1.zip"),
        Map.entry("Cobblemon Cursor.zip", "Cobblemon Cursor.zip")
    );
    private static final List<String> SHADERS = List.of(
        "Bliss_v2.1.2_(Chocapic13_Shaders_edit).zip",
        "BSL_v10.1.1.zip",
        "Solas-Shader-V3.9.zip",
        "ComplementaryReimagined_r5.10.zip",
        "ComplementaryUnbound_r5.10.zip",
        "MakeUp-UltraFast-9.6b.zip"
    );

    private LauncherPacks() {
    }

    static void placeDownloadedPacks(Path game) {
        Path mods = game.resolve("mods");
        Path resources = game.resolve("resourcepacks");
        Path shaders = game.resolve("shaderpacks");
        RESOURCE_PACKS.forEach((download, filename) -> {
            Path destination = resources.resolve(filename);
            moveIfMissing(resources.resolve(download), destination);
            moveIfMissing(mods.resolve(download), destination);
        });
        SHADERS.forEach(name -> moveIfMissing(mods.resolve(name), shaders.resolve(name)));
    }

    private static void moveIfMissing(Path source, Path destination) {
        if (!Files.isRegularFile(source) || Files.exists(destination)) {
            return;
        }
        try {
            Files.createDirectories(destination.getParent());
            Files.move(source, destination);
        } catch (IOException error) {
            LOGGER.warn("Não deu para mover {} para {}", source, destination, error);
        }
    }
}
