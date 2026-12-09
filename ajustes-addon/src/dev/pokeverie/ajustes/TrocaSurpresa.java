package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.pokemon.Pokemon;
import java.nio.file.Files;
import java.nio.file.Path;
import maxigregrze.cobblesafari.data.WonderTradeSavedData;
import maxigregrze.cobblesafari.wondertrade.WonderTradeService;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Troca Surpresa do CobbleSafari. A raridade de lendários e pseudo-lendários e a troca grátis por dia vêm
 * da config (wondertrade_settings.json) e dos grupos do pacote de dados do complemento; aqui ficam:
 * <ul>
 * <li>o mesmo limite de nível dos selvagens (NivelSelvagem) no Pokémon recebido, para quem recebe. Os
 * gerados pelo sistema (sem treinador original) ganham os golpes por nível do nível novo; os depositados
 * por jogadores mantêm os golpes, tirando os da tabela antiga do Cobblemon (LimpezaGolpes);</li>
 * <li>uma renovação única da fila nos mundos que já existiam: tira os Pokémon gerados pelo sistema (os
 * depositados por jogadores ficam) e completa a fila com as chances novas.</li>
 * </ul>
 */
public final class TrocaSurpresa {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String MARKER = "pokeverie_troca_surpresa_v1";
    private static final int WONDER_TRADE_MIN_LEVEL = 5;

    private TrocaSurpresa() {
    }

    public static void adjustReceived(Pokemon received, ServerPlayer player) {
        try {
            if (received == null || player == null) {
                return;
            }
            int level = received.getLevel();
            boolean exempt = NivelSelvagem.exempt(received.getSpecies() == null ? null : received.getSpecies().getName(), null);
            int limited = exempt ? level : NivelSelvagem.limit(level, Math.min(WONDER_TRADE_MIN_LEVEL, level), level, player);
            if (limited < level) {
                received.setLevel(limited);
                if (received.getOriginalTrainer() == null) {
                    received.initializeMoveset(true);
                }
            }
            LimpezaGolpes.clean(received);
        } catch (RuntimeException error) {
            LOGGER.warn("Não deu para ajustar o Pokémon recebido na Troca Surpresa", error);
        }
    }

    public static void renewPoolOnce(MinecraftServer server) {
        try {
            Path marker = server.getWorldPath(LevelResource.ROOT).resolve(MARKER);
            if (Files.exists(marker)) {
                return;
            }
            WonderTradeService.PoolResetSummary summary = WonderTradeService.resetPoolAndRefill(server, true);
            WonderTradeSavedData data = WonderTradeSavedData.get(server);
            for (int i = 0; i < 8; i++) {
                int before = data.getPoolSize();
                WonderTradeService.runAutofillIfNeeded(server);
                if (data.getPoolSize() == before) {
                    break;
                }
            }
            data.setDirty();
            Files.writeString(marker, "Fila da Troca Surpresa renovada com as chances do Pokéverie PT-BR 1.2.3\n");
            LOGGER.info("Troca Surpresa: fila renovada ({} gerados pelo sistema trocados, {} na fila)", summary.removedEntries(), data.getPoolSize());
        } catch (Exception | LinkageError error) {
            LOGGER.warn("Não deu para renovar a fila da Troca Surpresa", error);
        }
    }
}
