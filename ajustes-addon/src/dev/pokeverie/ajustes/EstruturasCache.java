package dev.pokeverie.ajustes;

import java.util.concurrent.TimeUnit;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Uma vez por minuto, tira da memória os moldes de estruturas que ficaram 3 minutos sem uso
 * (StructureTemplateCacheMixin). Um molde volta a ser lido do arquivo quando alguma estrutura precisar dele.
 */
public final class EstruturasCache {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final long LIMITE = TimeUnit.MINUTES.toNanos(3);
    private static final int INTERVALO = 20 * 60;
    private static boolean indisponivel;

    /** Implementado pelo StructureTemplateManager via StructureTemplateCacheMixin. */
    public interface Gerenciador {
        int pokeverieAjustes$soltarSemUso(long agora, long limite);
    }

    private EstruturasCache() {
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (indisponivel || server.getTickCount() % INTERVALO != 0) {
            return;
        }
        try {
            int soltos = ((Gerenciador) server.getStructureManager()).pokeverieAjustes$soltarSemUso(System.nanoTime(), LIMITE);
            if (soltos > 0) {
                LOGGER.debug("Moldes de estruturas sem uso tirados da memória: {}", soltos);
            }
        } catch (RuntimeException | LinkageError error) {
            indisponivel = true;
            LOGGER.warn("Limpeza dos moldes de estruturas desativada", error);
        }
    }
}
