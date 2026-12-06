package dev.pokeverie.ptbr;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Joins the parts of the long story lines that Pokéverie Core cuts at the commas of the Chinese
 * text, so that each part of the Portuguese line ends a sentence.
 *
 * <p>The Core shows each part as its own dialogue node, with the text of key {@code <line>.split_N}
 * and a delay counted from the Chinese part. Giving it fewer parts leaves fewer nodes; each joined
 * part keeps the Chinese text of the parts it joins, so the delay stays the sum of theirs. The
 * resource pack puts the joined Portuguese text under {@code split_1}, {@code split_2}... The table
 * comes from the translations at build time (build_launcher_addon.dialogue_split_groups).
 */
public final class DialogueSplits {
    private static final System.Logger LOGGER = System.getLogger("pokeverie_ptbr");
    private static final String TABLE = "/pokeverie_ptbr/dialogue_splits.tsv";
    private static Map<String, int[]> groups;
    private static boolean disabled;

    private DialogueSplits() {
    }

    /** PokeverieLongDialogueSplits.parts RETURN: the joined parts, or null to keep the Core's. */
    public static List<Object> join(String key, List<?> parts) {
        int[] sizes = key == null || disabled ? null : groups().get(key);
        if (sizes == null || parts == null || parts.isEmpty()) {
            return null;
        }
        int total = 0;
        for (int size : sizes) {
            total += size;
        }
        if (total != parts.size()) {
            return null;
        }
        try {
            Class<?> part = parts.get(0).getClass();
            Method zhText = part.getMethod("zhText");
            Method enText = part.getMethod("enText");
            Constructor<?> create = part.getDeclaredConstructor(String.class, String.class);
            create.setAccessible(true);
            List<Object> joined = new ArrayList<>(sizes.length);
            int index = 0;
            for (int size : sizes) {
                StringBuilder zh = new StringBuilder();
                StringBuilder en = new StringBuilder();
                for (int end = index + size; index < end; index++) {
                    Object original = parts.get(index);
                    zh.append((String) zhText.invoke(original));
                    en.append(en.length() == 0 ? "" : " ").append((String) enText.invoke(original));
                }
                joined.add(create.newInstance(zh.toString(), en.toString()));
            }
            return List.copyOf(joined);
        } catch (ReflectiveOperationException | RuntimeException e) {
            disabled = true;
            LOGGER.log(System.Logger.Level.WARNING, "Joining the parts of long dialogue lines is off", e);
            return null;
        }
    }

    private static synchronized Map<String, int[]> groups() {
        if (groups != null) {
            return groups;
        }
        Map<String, int[]> table = new HashMap<>();
        try (InputStream input = DialogueSplits.class.getResourceAsStream(TABLE)) {
            if (input == null) {
                throw new IOException(TABLE + " is missing");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                int tab = line.indexOf('\t');
                if (tab > 0) {
                    String[] sizes = line.substring(tab + 1).split(",");
                    int[] values = new int[sizes.length];
                    for (int i = 0; i < sizes.length; i++) {
                        values[i] = Integer.parseInt(sizes[i].trim());
                    }
                    table.put(line.substring(0, tab), values);
                }
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.log(System.Logger.Level.WARNING, "Joining the parts of long dialogue lines is off", e);
            table.clear();
        }
        groups = table;
        return groups;
    }
}
