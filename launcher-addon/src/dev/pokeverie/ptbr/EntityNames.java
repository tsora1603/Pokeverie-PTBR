package dev.pokeverie.ptbr;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Gives Portuguese names to the shopkeepers and NPCs that structures place with a fixed English
 * name (Nurse Joy, "Pokemart Clerk"...).
 *
 * <p>The name is set as plain text on the server, because Cobblemon's dialogues read it there as a
 * string for the speaker: a translatable name would still show in English on a dedicated server.
 * It runs whenever an entity is loaded, so it covers both entities placed by new structures and
 * those already in the world. The table is built from translation/pt_br/_entity_names.json.
 */
public final class EntityNames {
    private static final System.Logger LOGGER = System.getLogger("pokeverie_ptbr");
    private static final String TABLE = "/pokeverie_ptbr/entity_names.tsv";
    private static Map<String, String> names;

    private EntityNames() {
    }

    /** Entity.load RETURN. */
    public static void translate(Entity entity) {
        Component name = entity.getCustomName();
        if (name == null || entity instanceof Player || !name.getSiblings().isEmpty()) {
            return;
        }
        String text = plainText(name.getContents());
        String translated = text == null ? null : names().get(text);
        if (translated != null) {
            entity.setCustomName(Component.literal(translated).setStyle(name.getStyle()));
        }
    }

    private static String plainText(ComponentContents contents) {
        if (contents instanceof PlainTextContents plain) {
            return plain.text();
        }
        // Some structures use the English name itself as a translation key.
        if (contents instanceof TranslatableContents translatable && translatable.getArgs().length == 0) {
            return translatable.getKey();
        }
        return null;
    }

    private static synchronized Map<String, String> names() {
        if (names != null) {
            return names;
        }
        Map<String, String> table = new HashMap<>();
        try (InputStream input = EntityNames.class.getResourceAsStream(TABLE)) {
            if (input == null) {
                throw new IOException(TABLE + " is missing");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                int tab = line.indexOf('\t');
                if (tab > 0) {
                    table.put(line.substring(0, tab), line.substring(tab + 1));
                }
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.log(System.Logger.Level.WARNING, "Portuguese names for structure NPCs are off", e);
        }
        names = table;
        return names;
    }
}
