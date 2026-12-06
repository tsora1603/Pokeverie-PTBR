package dev.pokeverie.ajustes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

final class LauncherPacks {
    private static final System.Logger LOGGER = System.getLogger(LauncherPacks.class.getName());
    private static final Map<String, String> RESOURCE_PACKS = Map.of(
        "Cobblemon 3D Poké Rods 1.0.zip", "Cobblemon 3D Poké Rods 1.0.zip",
        "Cobblemon 3D Poke\u0301 Rods 1.0.zip", "Cobblemon 3D Poké Rods 1.0.zip",
        "E19-Cobblemon-Minimap-Icons.zip", "E19 Cobblemon Minimap Icons.zip",
        "HumanEraVillagersIllagers[3.91.6].zip", "HumanEraVillagersIllagers[3.91.6].zip",
        "[Chilli´s] punchy! cobblemon.zip", "[Chilli´s] punchy! cobblemon.zip",
        "[Chilli´s] punchy- cobblemon.zip", "[Chilli´s] punchy! cobblemon.zip",
        "CqsAnimation.zip", "CqsAnimation.zip",
        "RCT Trainers+ [1.7] v2.2.zip", "RCT Trainers+ [1.7] v2.2.zip",
        "curviercobblemon.zip", "curviercobblemon.zip"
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
        // Prism's CurseForge importer initially downloads ZIPs into mods/.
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
            LOGGER.log(System.Logger.Level.WARNING, "Could not place " + source, error);
        }
    }
}
