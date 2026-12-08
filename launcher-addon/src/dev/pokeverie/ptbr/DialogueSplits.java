package dev.pokeverie.ptbr;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Junta as partes das falas longas da história que o Pokéverie Core corta nas vírgulas do texto chinês,
 * para cada parte da fala em português terminar uma frase.
 *
 * <p>O Core mostra cada parte como um nó de diálogo, com o texto da chave {@code <fala>.split_N} e um tempo
 * contado a partir da parte em chinês. Com menos partes, ficam menos nós; cada parte juntada guarda o texto
 * chinês das que junta, então o tempo continua a soma dos delas. O resource pack põe o texto em português
 * já juntado em {@code split_1}, {@code split_2}... A tabela sai das traduções na montagem
 * (build_launcher_addon.dialogue_split_groups).
 */
public final class DialogueSplits {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ptbr");
    private static Map<String, int[]> groups;
    private static boolean disabled;

    private DialogueSplits() {
    }

    /** Fim de PokeverieLongDialogueSplits.parts: as partes juntadas, ou null para ficar com as do Core. */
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
            LOGGER.warn("Junção das partes das falas longas desligada", e);
            return null;
        }
    }

    private static synchronized Map<String, int[]> groups() {
        if (groups != null) {
            return groups;
        }
        Map<String, int[]> table = new HashMap<>();
        try {
            for (String[] row : Tables.read("dialogue_splits.tsv")) {
                String[] sizes = row[1].split(",");
                int[] values = new int[sizes.length];
                for (int i = 0; i < sizes.length; i++) {
                    values[i] = Integer.parseInt(sizes[i].trim());
                }
                table.put(row[0], values);
            }
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Junção das partes das falas longas desligada", error);
            table.clear();
        }
        groups = table;
        return groups;
    }
}
