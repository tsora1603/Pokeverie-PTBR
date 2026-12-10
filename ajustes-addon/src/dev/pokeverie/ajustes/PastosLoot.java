package dev.pokeverie.ajustes;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;

/**
 * PastureLoot: os Pokémon de cada jogador só soltam itens em até MAXIMO pastos (PastureLootMixin). O
 * jogador ocupa um pasto quando um Pokémon dele solta algo ali; um pasto sem drops dele por LIBERA_MS
 * fica livre de novo, para outro pasto ocupar a vaga.
 */
public final class PastosLoot {
    static final int MAXIMO = 2;
    private static final long LIBERA_MS = 10 * 60 * 1000L;
    private static final Map<UUID, Map<GlobalPos, Long>> PASTOS = new HashMap<>();

    private PastosLoot() {
    }

    public static synchronized boolean permite(ServerLevel level, UUID jogador, BlockPos pasto) {
        if (jogador == null || pasto == null) {
            return true;
        }
        long agora = System.currentTimeMillis();
        Map<GlobalPos, Long> pastos = PASTOS.computeIfAbsent(jogador, ignored -> new LinkedHashMap<>());
        GlobalPos chave = GlobalPos.of(level.dimension(), pasto.immutable());
        if (!pastos.containsKey(chave)) {
            for (Iterator<Long> it = pastos.values().iterator(); it.hasNext();) {
                if (agora - it.next() > LIBERA_MS) {
                    it.remove();
                }
            }
            if (pastos.size() >= MAXIMO) {
                return false;
            }
        }
        pastos.put(chave, agora);
        return true;
    }
}
