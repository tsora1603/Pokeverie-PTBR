package dev.pokeverie.ptbr;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.entity.SignText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Troca por português os textos em inglês das estruturas: linhas de placas, livros escritos (título e
 * páginas) e nomes e descrições de itens.
 *
 * <p>As placas são traduzidas quando carregam e os itens quando são lidos do NBT, então vale para o que as
 * estruturas novas colocam e para o que já está no mundo ou no inventário de alguém. Só troca o texto em
 * inglês idêntico. A tabela vem de translation/pt_br/_structure_texts.json
 * (build_launcher_addon.structure_texts), com as páginas dos livros já divididas para caber na página.
 */
public final class StructureTexts {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ptbr");
    private static final int SIGN_LINES = 4;

    private static Map<String, String[]> signs;
    private static Map<String, String> names;
    private static Map<String, String[]> books;

    private StructureTexts() {
    }

    /** Fim de SignBlockEntity.loadAdditional. */
    public static SignText translateSign(SignText text) {
        if (text == null) {
            return null;
        }
        StringBuilder key = new StringBuilder();
        for (int line = 0; line < SIGN_LINES; line++) {
            key.append(line == 0 ? "" : "\n").append(text.getMessage(line, false).getString());
        }
        if (key.toString().isBlank()) {
            return text;
        }
        load();
        String[] translated = signs.get(key.toString());
        if (translated == null) {
            return text;
        }
        SignText result = text;
        for (int line = 0; line < SIGN_LINES; line++) {
            Style style = text.getMessage(line, false).getStyle();
            result = result.setMessage(line, Component.literal(translated[line]).setStyle(style));
        }
        return result;
    }

    /** Fim de ItemStack.parse. */
    public static void translateStack(ItemStack stack) {
        WrittenBookContent book = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        Component itemName = stack.get(DataComponents.ITEM_NAME);
        ItemLore lore = stack.get(DataComponents.LORE);
        if (book == null && customName == null && itemName == null && (lore == null || lore.lines().isEmpty())) {
            return;
        }
        load();
        if (book != null && !book.pages().isEmpty()) {
            String[] translated = books.get(bookKey(book.title().raw(), book.pages().get(0).raw().getString()));
            if (translated != null) {
                List<Filterable<Component>> pages = new ArrayList<>(translated.length - 1);
                for (int page = 1; page < translated.length; page++) {
                    pages.add(Filterable.passThrough(Component.literal(translated[page])));
                }
                stack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                    Filterable.passThrough(translated[0]), book.author(), book.generation(), pages, book.resolved()));
            }
        }
        Component name = translateName(customName);
        if (name != null) {
            stack.set(DataComponents.CUSTOM_NAME, name);
        }
        name = translateName(itemName);
        if (name != null) {
            stack.set(DataComponents.ITEM_NAME, name);
        }
        if (lore != null && !lore.lines().isEmpty()) {
            List<Component> lines = new ArrayList<>(lore.lines().size());
            boolean changed = false;
            for (Component line : lore.lines()) {
                Component translated = translateName(line);
                changed |= translated != null;
                lines.add(translated != null ? translated : line);
            }
            if (changed) {
                stack.set(DataComponents.LORE, new ItemLore(lines));
            }
        }
    }

    private static Component translateName(Component name) {
        String translated = name == null ? null : names.get(name.getString());
        if (translated == null) {
            return null;
        }
        // A descrição costuma ser um texto vazio com a linha estilizada como único filho
        Style style = name.getStyle();
        if (style.isEmpty() && !name.getSiblings().isEmpty()) {
            style = name.getSiblings().get(0).getStyle();
        }
        return Component.literal(translated).setStyle(style);
    }

    /** Título e primeira página, sem os códigos § e com os espaços em sequência juntados (build_launcher_addon.book_key). */
    static String bookKey(String title, String firstPage) {
        String text = firstPage.replaceAll("§.", "").replaceAll("[ \\t\\n\\r\\f]+", " ").trim();
        return title + "\n" + text;
    }

    private static synchronized void load() {
        if (names != null) {
            return;
        }
        Map<String, String[]> signTable = new HashMap<>();
        Map<String, String> nameTable = new HashMap<>();
        Map<String, String[]> bookTable = new HashMap<>();
        try {
            for (String[] fields : Tables.read("structure_texts.tsv")) {
                for (int i = 0; i < fields.length; i++) {
                    fields[i] = unescape(fields[i]);
                }
                if (fields[0].equals("S") && fields.length == 3) {
                    String[] lines = fields[2].split("\n", -1);
                    if (lines.length == SIGN_LINES) {
                        signTable.put(fields[1], lines);
                    }
                } else if (fields[0].equals("N") && fields.length == 3) {
                    nameTable.put(fields[1], fields[2]);
                } else if (fields[0].equals("B") && fields.length >= 4) {
                    String[] book = new String[fields.length - 2];
                    System.arraycopy(fields, 2, book, 0, book.length);
                    bookTable.put(fields[1], book);
                }
            }
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Textos em português de placas e livros das estruturas desligados", error);
            signTable.clear();
            nameTable.clear();
            bookTable.clear();
        }
        signs = signTable;
        books = bookTable;
        names = nameTable;
    }

    private static String unescape(String field) {
        if (field.indexOf('\\') < 0) {
            return field;
        }
        StringBuilder text = new StringBuilder(field.length());
        for (int i = 0; i < field.length(); i++) {
            char c = field.charAt(i);
            if (c == '\\' && i + 1 < field.length()) {
                char next = field.charAt(++i);
                text.append(next == 'n' ? '\n' : next == 't' ? '\t' : next);
            } else {
                text.append(c);
            }
        }
        return text.toString();
    }
}
