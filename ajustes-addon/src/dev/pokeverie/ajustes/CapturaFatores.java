package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Pesos da captura que só o servidor conhece, para o Catch Rate Display (CapturaHud):
 * taxa de captura e tentativas extras das insígnias (CobbleBadges), Poder de Captura do
 * CobbleSafari, penalidade de nível em batalha (Cobblemon) e captura garantida pelo
 * pingente (Terapagos do Pokéverie) ou pelas correntes vermelhas (CobbleSafari).
 * O cliente pede os pesos do Pokémon na mira; o servidor responde com o que valeria
 * se a bola fosse jogada agora pelo próprio jogador.
 */
public final class CapturaFatores {
    public static final int GARANTIA_NENHUMA = 0;
    public static final int GARANTIA_PINGENTE = 1;
    public static final int GARANTIA_CORRENTES = 2;

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("pokeverie_ajustes");

    private CapturaFatores() {
    }

    /** Pedido do cliente: o Pokémon da mira (entityId) ou o da batalha (uuid do Pokémon). */
    public record Pedido(int entityId, UUID uuid) implements CustomPacketPayload {
        public static final Type<Pedido> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "captura_pedido"));
        public static final StreamCodec<FriendlyByteBuf, Pedido> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Pedido::entityId,
            UUIDUtil.STREAM_CODEC, Pedido::uuid,
            Pedido::new);

        @Override
        public Type<Pedido> type() {
            return TYPE;
        }
    }

    /**
     * Resposta do servidor. insignias e safari multiplicam a taxa de captura da espécie;
     * penalidadeNivel multiplica a taxa modificada; tentativas são as extras das insígnias.
     */
    public record Fatores(int entityId, UUID uuid, float insignias, int tentativas, float safari,
                          String safariNome, float penalidadeNivel, int garantia) implements CustomPacketPayload {
        public static final Type<Fatores> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("pokeverie_ajustes", "captura_fatores"));
        public static final StreamCodec<FriendlyByteBuf, Fatores> CODEC = StreamCodec.of(
            (buf, f) -> {
                buf.writeVarInt(f.entityId);
                buf.writeUUID(f.uuid);
                buf.writeFloat(f.insignias);
                buf.writeVarInt(f.tentativas);
                buf.writeFloat(f.safari);
                buf.writeUtf(f.safariNome);
                buf.writeFloat(f.penalidadeNivel);
                buf.writeVarInt(f.garantia);
            },
            buf -> new Fatores(buf.readVarInt(), buf.readUUID(), buf.readFloat(), buf.readVarInt(),
                buf.readFloat(), buf.readUtf(), buf.readFloat(), buf.readVarInt()));

        @Override
        public Type<Fatores> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToServer(Pedido.TYPE, Pedido.CODEC, CapturaFatores::responder);
        registrar.playToClient(Fatores.TYPE, Fatores.CODEC, (fatores, context) -> guardar(fatores));
    }

    // ------------------------------------------------------------------ servidor

    private static void responder(Pedido pedido, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        PokemonEntity alvo = alvo(player, pedido);
        if (alvo == null) {
            return;
        }
        try {
            context.reply(calcular(player, alvo, pedido));
        } catch (Throwable e) {
            LOGGER.debug("Pesos da captura: {}", e.toString());
        }
    }

    private static PokemonEntity alvo(ServerPlayer player, Pedido pedido) {
        if (pedido.entityId() >= 0) {
            Entity entity = player.serverLevel().getEntity(pedido.entityId());
            return entity instanceof PokemonEntity pokemon && entity.distanceToSqr(player) < 96 * 96 ? pokemon : null;
        }
        List<PokemonEntity> perto = player.serverLevel().getEntitiesOfClass(PokemonEntity.class,
            player.getBoundingBox().inflate(96), e -> e.getPokemon() != null && pedido.uuid().equals(e.getPokemon().getUuid()));
        return perto.isEmpty() ? null : perto.get(0);
    }

    static Fatores calcular(ServerPlayer player, PokemonEntity alvo, Pedido pedido) {
        Pokemon pokemon = alvo.getPokemon();
        boolean selvagem = pokemon.isWild();

        float insignias = 1F;
        int tentativas = 0;
        try {
            Object attributes = Class.forName("fr.harmex.cobblebadges.common.world.entity.ai.attributes.CobbleBadgesAttributes")
                .getField("INSTANCE").get(null);
            @SuppressWarnings("unchecked")
            Holder<Attribute> holder = (Holder<Attribute>) attributes.getClass().getMethod("getCATCH_RATE_HOLDER").invoke(attributes);
            insignias = (float) player.getAttributes().getValue(holder);
        } catch (Throwable ignored) {
        }
        try {
            tentativas = (Integer) Class.forName("fr.harmex.cobblebadges.common.utils.extensions.PlayerExtensionKt")
                .getMethod("getCaptureRetryAmount", Player.class).invoke(null, player);
        } catch (Throwable ignored) {
        }

        float safari = 1F;
        String safariNome = "";
        if (selvagem) {
            try {
                Class<?> efeitos = Class.forName("maxigregrze.cobblesafari.init.ModPowerEffects");
                Method capture = efeitos.getMethod("capture", int.class, int.class);
                Method temTipo = Class.forName("maxigregrze.cobblesafari.power.PowerVariantRegistry")
                    .getMethod("pokemonHasVariantType", Pokemon.class, int.class);
                busca:
                for (int nivel = 3; nivel >= 1; nivel--) {
                    for (int tipo = 0; tipo <= 18; tipo++) {
                        @SuppressWarnings("unchecked")
                        Holder<MobEffect> efeito = (Holder<MobEffect>) capture.invoke(null, tipo, nivel);
                        if (player.hasEffect(efeito) && (Boolean) temTipo.invoke(null, pokemon, tipo)) {
                            Object data = Class.forName("maxigregrze.cobblesafari.config.SpawnBoostConfig").getField("data").get(null);
                            Object ajustes = data.getClass().getField("effectSettings").get(data);
                            safari = ajustes.getClass().getField("capturePowerLevel" + nivel + "Multiplier").getFloat(ajustes);
                            safariNome = efeito.value().getDescriptionId();
                            break busca;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        float penalidade = 1F;
        try {
            Class<?> calculadora = Class.forName("com.cobblemon.mod.common.pokeball.catching.calculators.CobblemonCaptureCalculator");
            Method maior = calculadora.getDeclaredMethod("findHighestThrowerLevel", ServerPlayer.class, Pokemon.class);
            maior.setAccessible(true);
            Integer nivelEquipe = (Integer) maior.invoke(calculadora.getField("INSTANCE").get(null), player, pokemon);
            if (nivelEquipe != null && nivelEquipe < pokemon.getLevel()) {
                Object cobblemon = Class.forName("com.cobblemon.mod.common.Cobblemon").getField("INSTANCE").get(null);
                Object config = cobblemon.getClass().getMethod("getConfig").invoke(cobblemon);
                int maxNivel = (Integer) config.getClass().getMethod("getMaxPokemonLevel").invoke(config);
                int metade = Math.max(1, maxNivel / 2);
                penalidade = Math.max(0.1F, Math.min(1F, 1F - (float) ((pokemon.getLevel() - nivelEquipe) / metade)));
            }
        } catch (Throwable ignored) {
        }

        int garantia = GARANTIA_NENHUMA;
        try {
            if ((Boolean) Class.forName("com.p1nero.pokeverie.integration.PokeverieMayPendant")
                .getMethod("guaranteesCapture", PokemonEntity.class).invoke(null, alvo)) {
                garantia = GARANTIA_PINGENTE;
            }
        } catch (Throwable ignored) {
        }
        try {
            if (garantia == GARANTIA_NENHUMA && selvagem && (Boolean) Class.forName("maxigregrze.cobblesafari.effect.RedShackledEffects")
                .getMethod("isShackled", LivingEntity.class).invoke(null, alvo)) {
                garantia = GARANTIA_CORRENTES;
            }
        } catch (Throwable ignored) {
        }

        return new Fatores(pedido.entityId(), pedido.uuid(), insignias, tentativas, safari, safariNome, penalidade, garantia);
    }

    // ------------------------------------------------------------------ cliente

    /** Pesos recebidos, por "e<entityId>" (mira) ou "u<uuid>" (batalha). */
    private static final Map<String, Fatores> RECEBIDOS = new ConcurrentHashMap<>();
    /** Quando cada alvo foi pedido pela última vez. */
    private static final Map<String, Long> PEDIDOS = new ConcurrentHashMap<>();
    /** Os pesos mudam com efeitos e batalha: pede de novo a cada meio segundo enquanto a mira estiver no alvo. */
    private static final long INTERVALO_MS = 500L;

    private static String chave(int entityId, UUID uuid) {
        return entityId >= 0 ? "e" + entityId : "u" + uuid;
    }

    private static void guardar(Fatores fatores) {
        RECEBIDOS.put(chave(fatores.entityId(), fatores.uuid()), fatores);
    }

    /** Últimos pesos conhecidos do alvo (null se o servidor ainda não respondeu); pede atualização se for a hora. */
    public static Fatores doAlvo(int entityId, UUID uuid) {
        String chave = chave(entityId, uuid);
        long agora = System.currentTimeMillis();
        Long ultimo = PEDIDOS.get(chave);
        if (ultimo == null || agora - ultimo >= INTERVALO_MS) {
            PEDIDOS.put(chave, agora);
            if (PEDIDOS.size() > 256) {
                PEDIDOS.clear();
                RECEBIDOS.clear();
            }
            try {
                PacketDistributor.sendToServer(new Pedido(entityId, uuid == null ? new UUID(0L, 0L) : uuid));
            } catch (Throwable ignored) {
                // servidor sem o complemento: fica só o cálculo do próprio Catch Rate Display
            }
        }
        return RECEBIDOS.get(chave);
    }
}
