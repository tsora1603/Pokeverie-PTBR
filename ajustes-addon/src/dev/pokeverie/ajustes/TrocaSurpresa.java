package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.pokemon.Pokemon;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import maxigregrze.cobblesafari.data.WonderTradeSavedData;
import maxigregrze.cobblesafari.wondertrade.WonderTradeService;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Troca Surpresa do CobbleSafari. A raridade de lendários e pseudo-lendários e a troca grátis por dia vêm
 * da config (wondertrade_settings.json) e dos grupos do pacote de dados do complemento; aqui ficam:
 * <ul>
 * <li>o limite de nível da Troca Surpresa considera a próxima etapa da progressão do jogador. Os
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
    private static final String CAP_SERVICE = "com.p1nero.pokeverie.integration.rct.PokeverieLevelCapService";
    private static final int[] PROGRESSION_CAPS = {16, 23, 27, 36, 42, 49, 57, 63, 75, 80, 100};
    private static Method progressionCap;
    private static boolean missingProgressionCap;

    private TrocaSurpresa() {
    }

    public static void adjustReceived(Pokemon received, ServerPlayer player) {
        try {
            if (received == null || player == null) {
                return;
            }
            int level = received.getLevel();
            boolean exempt = NivelSelvagem.exempt(received.getSpecies() == null ? null : received.getSpecies().getName(), null);
            int limited = exempt ? level : NivelSelvagem.limit(
                level, Math.min(WONDER_TRADE_MIN_LEVEL, level), level, maxReceivedLevel(player));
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

    private static int maxReceivedLevel(Player player) {
        int cap = RaidTiers.levelCap(player);
        int progression = progressionCap(player);
        if (cap >= 100 || progression <= 0) {
            return 100;
        }
        for (int next : PROGRESSION_CAPS) {
            if (next > progression) {
                return Math.min(100, next + Math.max(0, cap - progression));
            }
        }
        return 100;
    }

    private static int progressionCap(Player player) {
        if (missingProgressionCap) {
            return -1;
        }
        try {
            if (progressionCap == null) {
                progressionCap = Class.forName(CAP_SERVICE).getMethod("getProgressionLevelCap", Player.class);
            }
            return (int) progressionCap.invoke(null, player);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            missingProgressionCap = true;
            return -1;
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
