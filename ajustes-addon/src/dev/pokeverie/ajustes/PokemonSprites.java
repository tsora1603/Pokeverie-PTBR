package dev.pokeverie.ajustes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    // Os ícones do E19 ocupam o meio de uma tela de 64x64 com muita borda vazia; nos
    // menus só uma janela de 44x44 (ou maior, se o Pokémon não couber) é desenhada,
    // centrada no desenho de cada ícone.
    private static final int WINDOW = 44;
    // Lista do time no resumo: o sprite fica dentro do quadro escuro de 19x14 px,
    // com 1 px de folga. Ali o Cobblemon desenha o sprite em 11,25 px por unidade,
    // com o centro do quadro 1,156 unidade abaixo do topo do sprite.
    private static final float SLOT_PX_PER_UNIT = 2.5F * 4.5F;
    private static final float SLOT_MAX_WIDTH = 17F / SLOT_PX_PER_UNIT;
    private static final float SLOT_MAX_HEIGHT = 12F / SLOT_PX_PER_UNIT;
    private static final float SLOT_CENTER_Y = 13F / SLOT_PX_PER_UNIT;
    public static final float SUMMARY_PX_PER_UNIT = SLOT_PX_PER_UNIT;
    // Retratos (time da lateral, batalha): o Cobblemon corta o desenho num quadro de
    // uns 80% do sprite; o desenho fica dentro de 75% do sprite, centrado.
    private static final float PORTRAIT_MAX = 1.5F;
    // Pokémon selecionado (time da lateral e lista do resumo): pula 1 px para cima e
    // para baixo, em dois passos, como os ícones do time nos jogos de GBA.
    private static final long BOB_STEP_MILLIS = 167L;
    public static final float PARTY_PX_PER_UNIT = 13F;
    // O time da lateral põe o retrato 1 px à esquerda do centro do quadro; o sprite volta ao centro
    private static final float PARTY_SHIFT_X = 1F / PARTY_PX_PER_UNIT;
    // Escolha do inicial: o Cobblemon desenha o sprite a 3,5 × 4,5 px por unidade, com o topo 6 px
    // acima do quadro de 25 px; o centro do desenho vai para o centro do quadro (18,5 px abaixo do topo)
    private static final float STARTER_PX_PER_UNIT = 3.5F * 4.5F;
    private static final float STARTER_CENTER_Y = 18.5F / STARTER_PX_PER_UNIT;
    private static final float[] DEFAULT_WINDOW = {10F / 64F, 11F / 64F, 44F / 64F, 1F, 1F};

    private static volatile ResourceManager resourceManager;
    private static final Map<ResourceLocation, float[]> windows = new ConcurrentHashMap<>();
    private static float[] window = DEFAULT_WINDOW;
    /** Resultado de prepare, reaproveitado a cada desenho. */
    private static final float[] FIT = new float[4];
    private static boolean summarySlot;
    private static int portraits;
    private static float bobPxPerUnit;
    private static float shiftX;
    // Pokédex e PC: o Pokémon sob o mouse (e o aberto na Pokédex) pula no lugar
    private static boolean hovered;
    private static ResourceLocation pokedexSelected;
    // Há outro Pokémon da grade da Pokédex sob o mouse (no quadro anterior / neste quadro)
    private static boolean pokedexOtherHoveredBefore;
    private static boolean pokedexOtherHovered;
    // Pokénav: Pokémon do menu aberto (desenhado ampliado), que pula o tempo todo
    private static boolean navDetail;
    private static boolean starterSlot;

    private static volatile Map<ResourceLocation, ResourceLocation> sprites = Map.of();
    // Ícone da forma comum de cada espécie (nome da espécie -> ícone), de reserva
    private static volatile Map<String, ResourceLocation> bySpecies = Map.of();
    private static final Pattern COMMON_TEXTURE = Pattern.compile("textures/pokemon/\\d+_([a-z0-9_]+)/\\1(_shiny)?\\.png");
    private static final Map<ResourceLocation, ResourceLocation> resolved = new ConcurrentHashMap<>();

    // Visualizações grandes (resumo, prévia do PC, Pokédex, trocas, escolha do inicial) mantêm o modelo 3D
    private static int largeViews;

    private PokemonSprites() {
    }

    public static void reload(ResourceManager resources) {
        resolved.clear();
        windows.clear();
        resourceManager = resources;
        if (resources.getResource(MODELS_3D).isPresent()) {
            sprites = Map.of();
            bySpecies = Map.of();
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
        Map<String, ResourceLocation> common = new HashMap<>();
        for (Map.Entry<ResourceLocation, ResourceLocation> entry : table.entrySet()) {
            Matcher matcher = COMMON_TEXTURE.matcher(entry.getKey().getPath());
            if ("cobblemon".equals(entry.getKey().getNamespace()) && matcher.matches()) {
                common.put(matcher.group(1) + (matcher.group(2) == null ? "" : "_shiny"), entry.getValue());
            }
        }
        bySpecies = common;
        sprites = table;
        LOGGER.info("Sprites 2D dos Pokémon nos menus: {} texturas", table.size());
    }

    /**
     * Sprite para a textura escolhida pelo Cobblemon. Sem um exato, o da forma comum
     * da espécie: primeiro na mesma pasta da textura, depois o ícone comum da espécie,
     * qualquer que seja a textura (ou sem textura, se o Cobblemon não a informou).
     */
    public static ResourceLocation sprite(ResourceLocation species, ResourceLocation texture, Set<String> aspects) {
        Map<ResourceLocation, ResourceLocation> table = sprites;
        if (table.isEmpty() || species == null || largeViews > 0) {
            return null;
        }
        boolean shiny = aspects != null && aspects.contains("shiny");
        ResourceLocation key = texture != null ? texture
            : ResourceLocation.tryBuild("pokeverie_ajustes", "species/" + species.getPath() + (shiny ? "_shiny" : ""));
        if (key == null) {
            return null;
        }
        ResourceLocation sprite = resolved.computeIfAbsent(key, ignored -> {
            ResourceLocation exact = texture == null ? null : table.get(texture);
            if (exact != null) {
                return plain(exact);
            }
            ResourceLocation fallback = null;
            if (texture != null) {
                // Cosméticos e roupas sem ícone próprio: usa o da espécie, na mesma pasta
                String path = texture.getPath();
                int slash = path.lastIndexOf('/');
                ResourceLocation common = ResourceLocation.tryBuild(texture.getNamespace(),
                    path.substring(0, slash + 1) + species.getPath() + (shiny ? "_shiny" : "") + ".png");
                fallback = common == null ? null : table.get(common);
            }
            if (fallback == null) {
                Map<String, ResourceLocation> common = bySpecies;
                fallback = common.get(species.getPath() + (shiny ? "_shiny" : ""));
                if (fallback == null && shiny) {
                    fallback = common.get(species.getPath());
                }
                LOGGER.info("Textura {} de {} sem ícone no E19: {}", texture, species,
                    fallback == null ? "fica o modelo 3D" : "usa o ícone comum da espécie");
            }
            return fallback == null ? NONE : plain(fallback);
        });
        return sprite == NONE ? null : sprite;
    }

    /**
     * Versão do ícone sem os enfeites do minimapa: o E19 marca os shiny com
     * estrelinhas, os Alpha com uma chama e algumas variantes com um "!", e traz a
     * mesma arte sem eles nas pastas *_raw. Sem a versão limpa, fica a original.
     */
    private static ResourceLocation plain(ResourceLocation sprite) {
        ResourceManager resources = resourceManager;
        String path = sprite.getPath();
        String prefix = "entity/icon/sprite/";
        if (resources == null || !path.startsWith(prefix)) {
            return sprite;
        }
        String rest = path.substring(prefix.length());
        if (rest.startsWith("alpha/")) {
            rest = rest.substring("alpha/".length());
        }
        // regular/X ou shiny/X, também dentro de addon/<pacote>/
        int file = rest.lastIndexOf('/');
        String kind = file < 0 ? "" : rest.substring(rest.lastIndexOf('/', file - 1) + 1, file);
        if (kind.equals("regular") || kind.equals("shiny")) {
            ResourceLocation raw = ResourceLocation.tryBuild(sprite.getNamespace(),
                prefix + rest.substring(0, file) + "_raw" + rest.substring(file));
            if (raw != null && resources.getResource(raw).isPresent()) {
                return raw;
            }
        }
        ResourceLocation unmarked = ResourceLocation.tryBuild(sprite.getNamespace(), prefix + rest);
        return unmarked != null && resources.getResource(unmarked).isPresent() ? unmarked : sprite;
    }

    public static boolean isSprite(ResourceLocation texture) {
        return texture != null && "xaerominimap".equals(texture.getNamespace())
            && texture.getPath().startsWith("entity/icon/sprite/");
    }

    /**
     * Escolhe a janela do ícone para o próximo desenho. Na lista do time do resumo e
     * nos retratos, onde o espaço é menor que o sprite, devolve o encolhimento
     * (1 = tamanho normal) e a altura do centro do desenho; na Pokédex e no PC, só o
     * pulo do Pokémon sob o mouse; nos outros, null. O array devolvido é sempre o
     * mesmo (só a thread de desenho chama), válido até o próximo prepare.
     */
    public static float[] prepare(ResourceLocation sprite) {
        float[] chosen = windows.computeIfAbsent(sprite, PokemonSprites::measure);
        window = chosen;
        float width = chosen[3] * 2F;
        float height = chosen[4] * 2F;
        if (summarySlot) {
            return fitted(fit(SLOT_MAX_WIDTH / width, SLOT_MAX_HEIGHT / height), SLOT_CENTER_Y, bob(), 0F);
        }
        if (portraits > 0) {
            return fitted(fit(PORTRAIT_MAX / width, PORTRAIT_MAX / height), 1F, bob(), shiftX);
        }
        if (hovered) {
            return fitted(1F, 1F, bob(SLOT_PX_PER_UNIT), 0F);
        }
        if (starterSlot) {
            return fitted(1F, STARTER_CENTER_Y, 0F, 0F);
        }
        if (navDetail) {
            // Ampliado, o pulo é de 1 pixel do sprite em vez de 2
            return fitted(1F, 1F, bob(2F * SLOT_PX_PER_UNIT), 0F);
        }
        return null;
    }

    private static float[] fitted(float scale, float centerY, float bob, float shift) {
        FIT[0] = scale;
        FIT[1] = centerY;
        FIT[2] = bob;
        FIT[3] = shift;
        return FIT;
    }

    /** Deslocamento vertical do pulo, em unidades do sprite (0 se não está selecionado). */
    private static float bob() {
        return bobPxPerUnit == 0F ? 0F : bob(bobPxPerUnit);
    }

    private static float bob(float pxPerUnit) {
        boolean up = (System.currentTimeMillis() / BOB_STEP_MILLIS) % 2L == 0L;
        return (up ? -1F : 1F) / pxPerUnit;
    }

    /**
     * O próximo sprite da Pokédex ou do PC (desenhados a 11,25 px por unidade) é do
     * Pokémon sob o mouse ou aberto na Pokédex.
     */
    public static void hovered(boolean bob) {
        hovered = bob;
    }

    /** Os próximos sprites são do Pokémon do menu aberto do Pokénav. */
    public static void navDetail(boolean open) {
        navDetail = open;
    }

    /** Os próximos sprites são dos quadros da escolha do inicial. */
    public static void starterSlot(boolean inside) {
        starterSlot = inside;
    }

    /** Espécie aberta na Pokédex. */
    public static void pokedexSelected(ResourceLocation species) {
        pokedexSelected = species;
    }

    public static boolean isPokedexSelected(ResourceLocation species) {
        return species != null && species.equals(pokedexSelected);
    }

    /** Começo de um quadro da Pokédex. */
    public static void pokedexFrame() {
        pokedexOtherHoveredBefore = pokedexOtherHovered;
        pokedexOtherHovered = false;
    }

    /**
     * Se o Pokémon de um espaço da grade da Pokédex pula: o que está sob o mouse ou, quando o mouse
     * não está sobre outro, o da espécie aberta. Assim só um pula de cada vez.
     */
    public static boolean pokedexSlotBobs(boolean hovered, ResourceLocation species) {
        boolean selected = isPokedexSelected(species);
        if (hovered && !selected) {
            pokedexOtherHovered = true;
        }
        return hovered || selected && !pokedexOtherHoveredBefore && !pokedexOtherHovered;
    }

    /** O próximo sprite é do Pokémon selecionado, desenhado a pxPerUnit pixels por unidade. */
    public static void selected(boolean selected, float pxPerUnit) {
        bobPxPerUnit = selected ? pxPerUnit : 0F;
    }

    public static void clearSelected() {
        bobPxPerUnit = 0F;
        shiftX = 0F;
    }

    /** O próximo sprite é de um espaço do time da lateral. */
    public static void partySlot() {
        shiftX = PARTY_SHIFT_X;
    }

    private static float fit(float byWidth, float byHeight) {
        return Math.min(1F, Math.min(byWidth, byHeight));
    }

    public static void enterPortrait() {
        portraits++;
    }

    public static void exitPortrait() {
        portraits = Math.max(0, portraits - 1);
        if (portraits == 0 && !summarySlot) {
            bobPxPerUnit = 0F;
            shiftX = 0F;
        }
    }

    public static void finish() {
        window = DEFAULT_WINDOW;
    }

    public static float cropU(float u) {
        return window[0] + u * window[2];
    }

    public static float cropV(float v) {
        return window[1] + v * window[2];
    }

    public static void enterSummarySlot() {
        summarySlot = true;
    }

    public static void exitSummarySlot() {
        summarySlot = false;
        bobPxPerUnit = 0F;
    }

    /** {u0, v0, lado, largura do desenho, altura do desenho}, em frações do ícone e da janela. */
    private static float[] measure(ResourceLocation sprite) {
        ResourceManager resources = resourceManager;
        Resource resource = resources == null ? null : resources.getResource(sprite).orElse(null);
        if (resource == null) {
            return DEFAULT_WINDOW;
        }
        try (InputStream input = resource.open(); NativeImage image = NativeImage.read(input)) {
            int width = image.getWidth();
            int height = image.getHeight();
            int minX = width;
            int minY = height;
            int maxX = -1;
            int maxY = -1;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if ((image.getPixelRGBA(x, y) >>> 24) != 0) {
                        minX = Math.min(minX, x);
                        minY = Math.min(minY, y);
                        maxX = Math.max(maxX, x);
                        maxY = Math.max(maxY, y);
                    }
                }
            }
            if (maxX < 0 || width != height) {
                return DEFAULT_WINDOW;
            }
            int drawnWidth = maxX - minX + 1;
            int drawnHeight = maxY - minY + 1;
            int side = Math.min(width, Math.max(WINDOW * width / 64, Math.max(drawnWidth, drawnHeight) + 2));
            float centerX = (minX + maxX + 1) / 2F;
            float centerY = (minY + maxY + 1) / 2F;
            float u0 = Math.max(0F, Math.min(width - side, centerX - side / 2F));
            float v0 = Math.max(0F, Math.min(height - side, centerY - side / 2F));
            return new float[] {u0 / width, v0 / height, (float) side / width,
                (float) drawnWidth / side, (float) drawnHeight / side};
        } catch (Exception exception) {
            return DEFAULT_WINDOW;
        }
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
