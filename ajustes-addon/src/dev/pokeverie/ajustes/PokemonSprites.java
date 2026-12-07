package dev.pokeverie.ajustes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sprites 2D do E19 - Cobblemon Minimap Icons nos menus do Cobblemon (time, PC,
 * resumo, Pokédex, trocas, batalha...). O Cobblemon 1.8 já desenha um sprite no
 * lugar do modelo quando a variação tem um; aqui o sprite vem da tabela do E19,
 * que liga cada textura de Pokémon ao seu ícone. Sem o E19, ou com o pacote
 * "Pokémon em 3D nos menus" ativo, os menus continuam com os modelos 3D.
 */
public final class PokemonSprites {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final ResourceLocation DEFINITION =
        ResourceLocation.fromNamespaceAndPath("xaerominimap", "entity/icon/definition/cobblemon/pokemon.json");
    private static final ResourceLocation MODELS_3D =
        ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "modelos_3d.txt");
    private static final String SPRITE_PREFIX = "normal_sprite:";
    private static final ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "none");

    // Os ícones do E19 ficam no meio de uma tela de 64x64 com muita borda vazia (o
    // maior ocupa uns 43 px); nos menus só a janela central de 44x44 é desenhada.
    private static final float CROP_U = 10F / 64F;
    private static final float CROP_V = 11F / 64F;
    private static final float CROP_SIZE = 44F / 64F;

    private static volatile Map<ResourceLocation, ResourceLocation> sprites = Map.of();
    private static final Map<ResourceLocation, ResourceLocation> resolved = new ConcurrentHashMap<>();

    // Visualizações grandes (resumo, prévia do PC, Pokédex, trocas, escolha do inicial) mantêm o modelo 3D
    private static int largeViews;

    private PokemonSprites() {
    }

    public static void reload(ResourceManager resources) {
        resolved.clear();
        if (resources.getResource(MODELS_3D).isPresent()) {
            sprites = Map.of();
            return;
        }
        Map<ResourceLocation, ResourceLocation> table = new HashMap<>();
        for (Resource resource : resources.getResourceStack(DEFINITION)) {
            try (Reader reader = resource.openAsReader()) {
                JsonObject variants = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("variants");
                if (variants == null) {
                    continue;
                }
                for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                    String value = entry.getValue().getAsString();
                    ResourceLocation texture = ResourceLocation.tryParse(entry.getKey());
                    if (texture != null && value.startsWith(SPRITE_PREFIX)) {
                        ResourceLocation sprite = ResourceLocation.tryBuild("xaerominimap",
                            "entity/icon/sprite/" + value.substring(SPRITE_PREFIX.length()));
                        if (sprite != null) {
                            table.put(texture, sprite);
                        }
                    }
                }
            } catch (Exception exception) {
                LOGGER.warn("Tabela de sprites do E19 ilegível em {}", resource.sourcePackId(), exception);
            }
        }
        sprites = table;
        LOGGER.info("Sprites 2D dos Pokémon nos menus: {} texturas", table.size());
    }

    /** Sprite para a textura escolhida pelo Cobblemon; sem um exato, o da forma comum da espécie. */
    public static ResourceLocation sprite(ResourceLocation species, ResourceLocation texture, Set<String> aspects) {
        Map<ResourceLocation, ResourceLocation> table = sprites;
        if (table.isEmpty() || texture == null || largeViews > 0) {
            return null;
        }
        ResourceLocation sprite = resolved.computeIfAbsent(texture, key -> {
            ResourceLocation exact = table.get(key);
            if (exact != null) {
                return exact;
            }
            // Cosméticos e roupas sem ícone próprio: usa o da espécie, na mesma pasta
            String path = key.getPath();
            int slash = path.lastIndexOf('/');
            boolean shiny = aspects != null && aspects.contains("shiny");
            ResourceLocation common = ResourceLocation.tryBuild(key.getNamespace(),
                path.substring(0, slash + 1) + species.getPath() + (shiny ? "_shiny" : "") + ".png");
            ResourceLocation fallback = common == null ? null : table.get(common);
            return fallback == null ? NONE : fallback;
        });
        return sprite == NONE ? null : sprite;
    }

    public static boolean isSprite(ResourceLocation texture) {
        return texture != null && "xaerominimap".equals(texture.getNamespace())
            && texture.getPath().startsWith("entity/icon/sprite/");
    }

    public static float cropU(float u) {
        return CROP_U + u * CROP_SIZE;
    }

    public static float cropV(float v) {
        return CROP_V + v * CROP_SIZE;
    }

    /** Sprites 2D em uso: tabela do E19 carregada e pacote "Pokémon em 3D nos menus" desligado. */
    public static boolean active() {
        return !sprites.isEmpty();
    }

    public static void enterLargeView() {
        largeViews++;
    }

    public static void exitLargeView() {
        largeViews = Math.max(0, largeViews - 1);
    }
}
