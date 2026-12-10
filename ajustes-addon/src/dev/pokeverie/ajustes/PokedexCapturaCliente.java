package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI;
import com.cobblemon.mod.common.client.pokedex.PokedexType;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Cliente da PokedexCaptura: abre a Pokédex assim que nenhuma outra tela estiver aberta. */
public final class PokedexCapturaCliente {
    /** Desiste se outra tela (diálogo, inventário...) ficar aberta por mais de 60 s. */
    private static final int LIMITE_TICKS = 1200;

    private static PokedexCaptura.Abrir pendente;
    private static int esperando;

    private PokedexCapturaCliente() {
    }

    static void receber(PokedexCaptura.Abrir abrir) {
        pendente = abrir;
        esperando = 0;
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        if (pendente == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || ++esperando > LIMITE_TICKS) {
            pendente = null;
            return;
        }
        if (minecraft.screen != null) {
            return;
        }
        PokedexCaptura.Abrir abrir = pendente;
        pendente = null;
        PokedexType[] tipos = PokedexType.values();
        PokedexType tipo = abrir.tipo() >= 0 && abrir.tipo() < tipos.length ? tipos[abrir.tipo()] : PokedexType.RED;
        try {
            PokedexGUI.Companion.open(CobblemonClient.INSTANCE.getClientPokedexData(), tipo, abrir.especie(), null);
        } catch (Throwable e) {
            org.slf4j.LoggerFactory.getLogger("pokeverie_ajustes").debug("Pokédex da captura: {}", e.toString());
        }
    }
}
