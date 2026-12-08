package dev.pokeverie.ajustes;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Falas dos treinadores do RCT compartilhadas entre os tipos de treinador (RctDialogShareMixin).
 * Os textos do RCT comparam pelo conteúdo (literal e chave de tradução); arrays e mapas iguais
 * viram o mesmo objeto. O mapa guardado é um HashMap, como o que o RCT cria.
 */
public final class SharedDialogs {
    private static final Map<Object, Object> TEXTS = new ConcurrentHashMap<>();
    private static final Map<List<Object>, Object[]> LINES = new ConcurrentHashMap<>();
    private static final Map<Map<String, Object[]>, Map<String, Object[]>> DIALOGS = new ConcurrentHashMap<>();

    private SharedDialogs() {
    }

    public static Map<String, Object[]> share(Map<String, Object[]> dialog) {
        if (dialog == null || dialog.isEmpty()) {
            return dialog;
        }
        try {
            Map<String, Object[]> shared = new HashMap<>(dialog.size() * 2);
            for (Map.Entry<String, Object[]> entry : dialog.entrySet()) {
                shared.put(entry.getKey().intern(), lines(entry.getValue()));
            }
            // Os arrays já são compartilhados, então mapas com as mesmas falas são iguais por equals
            return DIALOGS.computeIfAbsent(shared, key -> key);
        } catch (RuntimeException error) {
            return dialog;
        }
    }

    private static Object[] lines(Object[] lines) {
        if (lines == null) {
            return null;
        }
        Object[] texts = lines.clone();
        for (int i = 0; i < texts.length; i++) {
            if (texts[i] != null) {
                texts[i] = TEXTS.computeIfAbsent(texts[i], key -> key);
            }
        }
        // Guarda o array original (do tipo Text[] do RCT), já com os textos compartilhados
        System.arraycopy(texts, 0, lines, 0, texts.length);
        return LINES.computeIfAbsent(Arrays.asList(texts), key -> lines);
    }
}
