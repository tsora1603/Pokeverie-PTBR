package dev.pokeverie.ptbr;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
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

/**
 * Swaps the English texts that structures carry for Portuguese ones: the lines of signs, written
 * books (title and pages) and item names and lore.
 *
 * <p>Signs are translated when their block entity loads and items when they are read from NBT, so
 * this covers what new structures place as well as what is already in the world or in someone's
 * inventory. Only an exact match of the English text is swapped. The table is built from
 * translation/pt_br/_structure_texts.json (build_launcher_addon.structure_texts), with the book
 * pages already split to fit a book page.
 */
public final class StructureTexts {
    private static final System.Logger LOGGER = System.getLogger("pokeverie_ptbr");
    private static final String TABLE = "/pokeverie_ptbr/structure_texts.tsv";
    private static final int SIGN_LINES = 4;

    private static Map<String, String[]> signs;
    private static Map<String, String> names;
    private static Map<String, String[]> books;

    private StructureTexts() {
    }

    /** SignBlockEntity.loadAdditional RETURN. */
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

    /** ItemStack.parse RETURN. */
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
        // Lore is often an empty text with the styled line as its only sibling.
        Style style = name.getStyle();
        if (style.isEmpty() && !name.getSiblings().isEmpty()) {
            style = name.getSiblings().get(0).getStyle();
        }
        return Component.literal(translated).setStyle(style);
    }

    /** Title and first page with § codes and runs of white space dropped (build_launcher_addon.book_key). */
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
        try (InputStream input = StructureTexts.class.getResourceAsStream(TABLE)) {
            if (input == null) {
                throw new IOException(TABLE + " is missing");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                String[] fields = line.split("\t", -1);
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
        } catch (IOException | RuntimeException e) {
            LOGGER.log(System.Logger.Level.WARNING, "Portuguese texts for structure signs and books are off", e);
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
