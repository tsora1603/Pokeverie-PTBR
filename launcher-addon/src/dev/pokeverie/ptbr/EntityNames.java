package dev.pokeverie.ptbr;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Nomes em português para os lojistas e NPCs que as estruturas criam com nome fixo em inglês (Nurse Joy,
 * "Pokemart Clerk"...).
 *
 * <p>O nome vira texto simples no servidor, porque os diálogos do Cobblemon o leem ali como texto do
 * interlocutor: um nome traduzível continuaria em inglês num servidor dedicado. Vale sempre que uma entidade
 * é carregada, então cobre as das estruturas novas e as que já estavam no mundo. A tabela vem de
 * translation/pt_br/_entity_names.json.
 */
public final class EntityNames {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ptbr");
    private static Map<String, String> names;

    private EntityNames() {
    }

    /** Fim de Entity.load. */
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
        // Algumas estruturas usam o próprio nome em inglês como chave de tradução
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
        try {
            for (String[] row : Tables.read("entity_names.tsv")) {
                table.put(row[0], row[1]);
            }
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Nomes em português dos NPCs das estruturas desligados", error);
        }
        names = table;
        return names;
    }
}
