package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.PokedexDataChangedEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import com.cobblemon.mod.common.api.pokedex.SpeciesDexRecord;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.client.pokedex.PokedexType;
import com.cobblemon.mod.common.item.PokedexItem;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Como nos jogos principais: ao capturar uma espécie pela primeira vez, a Pokédex do
 * Cobblemon abre na página dela logo depois da captura (fim da batalha). Presentes,
 * trocas, ovos e evoluções registram a espécie sem abrir nada.
 *
 * Ordem no Cobblemon 1.8: a bola põe o Pokémon na equipe (a Pokédex passa a OWNED,
 * POKEDEX_DATA_CHANGED_PRE) e só depois avisa POKEMON_CAPTURED.
 */
public final class PokedexCaptura {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("pokeverie_ajustes");

    /**
     * Espera depois da captura, ou do fim da batalha se ela continua (0,5 s). Quando o
     * capturado era o último selvagem, a batalha acaba, mas o Cobblemon só a tira do
     * BattleRegistry uns 2 s depois; nesse caso não espera por isso.
     */
    private static final int ESPERA_TICKS = 10;
    /** Entre a espécie virar OWNED e o aviso de captura (mesmo tick, na prática). */
    private static final long JANELA_MS = 2000L;

    private record Nova(ResourceLocation especie, long quando) {
    }

    /** Espécie que acabou de virar OWNED, por jogador (ainda sem saber se foi captura). */
    private static final Map<UUID, Nova> NOVAS = new HashMap<>();
    /** Pokédex a abrir, por jogador: espécie, ticks já esperados e se a batalha acaba com a captura. */
    private static final Map<UUID, Object[]> ABRIR = new HashMap<>();

    private PokedexCaptura() {
    }

    public record Abrir(ResourceLocation especie, int tipo) implements CustomPacketPayload {
        public static final Type<Abrir> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "pokedex_captura"));
        public static final StreamCodec<FriendlyByteBuf, Abrir> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, Abrir::especie,
            ByteBufCodecs.VAR_INT, Abrir::tipo,
            Abrir::new);

        @Override
        public Type<Abrir> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Abrir.TYPE, Abrir.CODEC,
            (abrir, context) -> PokedexCapturaCliente.receber(abrir));
    }

    public static void registrar() {
        try {
            CobblemonEvents.POKEDEX_DATA_CHANGED_PRE.subscribe(Priority.LOWEST, PokedexCaptura::mudou);
            CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.LOWEST, PokedexCaptura::capturou);
        } catch (Throwable e) {
            LOGGER.warn("Pokédex na primeira captura desativada: {}", e.toString());
        }
    }

    private static void mudou(PokedexDataChangedEvent.Pre event) {
        if (event.isCanceled() || event.getKnowledge() != PokedexEntryProgress.OWNED) {
            return;
        }
        SpeciesDexRecord especie = event.getRecord().getSpeciesDexRecord();
        if (especie.getKnowledge() != PokedexEntryProgress.OWNED) {
            NOVAS.put(event.getPlayerUUID(), new Nova(especie.getId(), System.currentTimeMillis()));
        }
    }

    private static void capturou(PokemonCapturedEvent event) {
        ServerPlayer player = event.getPlayer();
        Nova nova = NOVAS.remove(player.getUUID());
        if (nova != null && System.currentTimeMillis() - nova.quando() <= JANELA_MS
                && nova.especie().equals(event.getPokemon().getSpecies().getResourceIdentifier())) {
            boolean ultimo;
            try {
                ultimo = ultimoSelvagem(player);
            } catch (RuntimeException e) {
                ultimo = false;
            }
            ABRIR.put(player.getUUID(), new Object[] {nova.especie(), 0, ultimo});
        }
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (ABRIR.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Object[]>> it = ABRIR.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Object[]> entrada = it.next();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entrada.getKey());
            if (player == null) {
                it.remove();
                continue;
            }
            Object[] pendente = entrada.getValue();
            if (!(Boolean) pendente[2] && BattleRegistry.getBattleByParticipatingPlayer(player) != null) {
                pendente[1] = 0;
                continue;
            }
            int ticks = (Integer) pendente[1] + 1;
            pendente[1] = ticks;
            if (ticks >= ESPERA_TICKS) {
                it.remove();
                PacketDistributor.sendToPlayer(player, new Abrir((ResourceLocation) pendente[0], tipo(player).ordinal()));
            }
        }
    }

    /** Batalha contra selvagens em que o capturado era o único Pokémon do outro lado. */
    private static boolean ultimoSelvagem(ServerPlayer player) {
        PokemonBattle batalha = BattleRegistry.getBattleByParticipatingPlayer(player);
        if (batalha == null || !batalha.isPvW()) {
            return false;
        }
        java.util.Set<UUID> jogadores = new java.util.HashSet<>();
        for (ServerPlayer p : batalha.getPlayers()) {
            jogadores.add(p.getUUID());
        }
        int selvagens = 0;
        for (BattleActor ator : batalha.getActors()) {
            if (!jogadores.contains(ator.getUuid())) {
                selvagens += ator.getPokemonList().size();
            }
        }
        return selvagens <= 1;
    }

    /** A cor da Pokédex que o jogador carrega (a primeira do inventário); vermelha se não tiver. */
    private static PokedexType tipo(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof PokedexItem pokedex && pokedex.getType() != null) {
                return pokedex.getType();
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.getItem() instanceof PokedexItem pokedex && pokedex.getType() != null) {
                return pokedex.getType();
            }
        }
        return PokedexType.RED;
    }
}
