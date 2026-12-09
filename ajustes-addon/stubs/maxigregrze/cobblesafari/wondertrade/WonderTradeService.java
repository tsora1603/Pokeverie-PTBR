package maxigregrze.cobblesafari.wondertrade;

import net.minecraft.server.MinecraftServer;

/** Só para compilar: assinatura do CobbleSafari 0.4.1. */
public final class WonderTradeService {
    public static void runAutofillIfNeeded(MinecraftServer server) {
    }

    public static PoolResetSummary resetPoolAndRefill(MinecraftServer server, boolean onlyGenerated) {
        return null;
    }

    public record PoolResetSummary(int removedEntries, int poolSizeAfter) {
    }
}
