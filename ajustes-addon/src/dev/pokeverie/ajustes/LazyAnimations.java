package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.client.render.models.blockbench.bedrock.animation.BedrockAnimation;
import com.cobblemon.mod.common.client.render.models.blockbench.bedrock.animation.BedrockAnimationGroup;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Animações dos Pokémon sob demanda. O Cobblemon lê na abertura os arquivos de animação de todas as
 * espécies (centenas de MB com os addons); aqui a abertura só anota onde está cada arquivo, e o
 * grupo é lido na primeira vez que algum modelo pede uma animação dele. Só no cliente.
 */
public final class LazyAnimations {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final Map<String, Resource> INDEX = new LinkedHashMap<>();

    private LazyAnimations() {
    }

    public static synchronized void clear() {
        INDEX.clear();
    }

    /** Anota os arquivos da pasta; o último com o mesmo nome vale, como no Cobblemon. */
    public static synchronized void index(Map<ResourceLocation, Resource> found) {
        for (Map.Entry<ResourceLocation, Resource> entry : found.entrySet()) {
            String path = entry.getKey().getPath();
            String name = path.substring(path.lastIndexOf('/') + 1).replace(".animation.json", "");
            INDEX.put(name, entry.getValue());
        }
    }

    public static synchronized void logIndexed() {
        LOGGER.info("Animações dos Pokémon: {} grupos indexados, lidos sob demanda", INDEX.size());
    }

    /** O grupo já lido, ou lido agora a partir do índice; null se não existir. */
    public static synchronized BedrockAnimationGroup get(Map<String, BedrockAnimationGroup> groups, Gson gson, Object key) {
        BedrockAnimationGroup group = groups.get(key);
        if (group != null || !(key instanceof String name)) {
            return group;
        }
        Resource resource = INDEX.remove(name);
        if (resource == null) {
            return null;
        }
        try (Reader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
            group = gson.fromJson(reader, BedrockAnimationGroup.class);
        } catch (Exception error) {
            LOGGER.error("Falha ao ler o grupo de animações {}", name, error);
            return null;
        }
        if (group == null) {
            return null;
        }
        for (Map.Entry<String, BedrockAnimation> entry : group.getAnimations().entrySet()) {
            entry.getValue().setName(entry.getKey());
            try {
                entry.getValue().checkForErrors();
            } catch (Throwable error) {
                LOGGER.error("Animação {} do grupo {} com erro: {}", entry.getKey(), name, error.getMessage());
            }
        }
        groups.put(name, group);
        return group;
    }
}
