package dev.pokeverie.ajustes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import kotlin.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Modelos 3D dos Pokémon (e de NPCs, Poké Bolas, fósseis) sob demanda. O Cobblemon monta na
 * abertura o modelo de todas as espécies; aqui a abertura só anota onde está cada arquivo, e o
 * modelo é montado na primeira vez que for desenhado. Só no cliente.
 */
public final class LazyModels {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final Map<ResourceLocation, Entry> INDEX = new LinkedHashMap<>();

    private record Entry(BiFunction<ResourceLocation, Resource, ?> factory, ResourceLocation file, Resource resource) {
    }

    private LazyModels() {
    }

    public static synchronized void clear() {
        INDEX.clear();
    }

    /** Anota um arquivo de modelo com o nome que o Cobblemon daria a ele; o último com o mesmo nome vale. */
    public static synchronized void index(BiFunction<ResourceLocation, Resource, ?> factory, ResourceLocation file, Resource resource) {
        String path = file.getPath();
        String name = path.substring(path.lastIndexOf('/') + 1);
        int dot = name.lastIndexOf('.');
        INDEX.put(ResourceLocation.fromNamespaceAndPath(file.getNamespace(), dot < 0 ? name : name.substring(0, dot)),
            new Entry(factory, file, resource));
    }

    public static synchronized boolean has(ResourceLocation name) {
        return INDEX.containsKey(name);
    }

    public static synchronized void logIndexed() {
        LOGGER.info("Modelos do Cobblemon: {} indexados, montados sob demanda", INDEX.size());
    }

    /** O modelo já montado (guardado em built), ou montado agora a partir do índice; null se não der. */
    public static synchronized Object get(Map<ResourceLocation, Object> built, ResourceLocation name) {
        Object model = built.get(name);
        if (model != null) {
            return model;
        }
        Entry entry = INDEX.get(name);
        if (entry == null) {
            return null;
        }
        try {
            if (entry.factory().apply(entry.file(), entry.resource()) instanceof Pair<?, ?> pair) {
                model = pair.getSecond();
            }
        } catch (Exception error) {
            LOGGER.error("Falha ao montar o modelo {}", entry.file(), error);
        }
        if (model == null) {
            return null;
        }
        built.put(name, model);
        return model;
    }
}
