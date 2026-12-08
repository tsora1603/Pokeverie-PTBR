package dev.pokeverie.ptbr;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Tabelas TSV que tools/build_launcher_addon.py grava dentro do jar, em pokeverie_ptbr/. */
final class Tables {
    private Tables() {
    }

    /** As linhas da tabela, separadas em campos pelo tab (só as linhas com pelo menos um tab). */
    static List<String[]> read(String name) throws IOException {
        String path = "/pokeverie_ptbr/" + name;
        List<String[]> rows = new ArrayList<>();
        try (InputStream input = Tables.class.getResourceAsStream(path)) {
            if (input == null) {
                throw new IOException(path + " não está no jar");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (line.indexOf('\t') > 0) {
                    rows.add(line.split("\t", -1));
                }
            }
        }
        return rows;
    }
}
