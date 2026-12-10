package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pokémon selvagens no Difícil: lutam com a mesma IA dos treinadores da história no Difícil (RunBunAI
 * dentro do PokeverieRunBunBattleAI do Pokéverie, sem Teracristalização). Os selvagens já passam pelo
 * WildDelegatingBattleAI do Wild Battle API, que pergunta a cada turno aos "providers" registrados qual
 * IA usar; este registra um com prioridade 150, abaixo das regras do config (300) e dos chefes da Battle
 * Tower (200) e de surtos (175), e acima da IA selvagem padrão do mod (-100). Vale quando algum jogador
 * da batalha está no Difícil; reides do Raid Dens ficam como estão. A escolha é feita uma vez por
 * Pokémon selvagem e guardada, para a RunBunAI manter o estado entre os turnos, e sai no fim da batalha
 * (LevelSyncBattleEndMixin): a RunBunAI guarda a batalha, que guarda o ator, então o mapa fraco sozinho
 * nunca soltaria a entrada.
 */
public final class IaSelvagem {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String API = "com.github.raguto.wildbattleapi.api.";
    private static final Object NENHUMA = new Object();
    private static final Map<Object, Object> ESCOLHAS = new WeakHashMap<>();
    private static Method dificil;
    private static Method batalha;
    private static Method ator;
    private static Constructor<?> runBun;
    private static Constructor<?> configuracao;
    private static Constructor<?> envoltorio;
    private static volatile boolean indisponivel;

    private IaSelvagem() {
    }

    public static void registrar() {
        try {
            Class<?> provider = Class.forName(API + "WildAIProvider");
            Class<?> contexto = Class.forName(API + "WildAIContext");
            batalha = contexto.getMethod("getBattle");
            ator = contexto.getMethod("getActor");
            Object instancia = Proxy.newProxyInstance(IaSelvagem.class.getClassLoader(), new Class<?>[]{provider},
                (proxy, method, args) -> switch (method.getName()) {
                    case "provide" -> escolher(args[0]);
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "pokeverie_ajustes:dificil";
                    default -> null;
                });
            Class.forName(API + "WildBattleAPI").getMethod("registerProvider", String.class, int.class, provider)
                .invoke(null, "pokeverie_ajustes:dificil", 150, instancia);
        } catch (ClassNotFoundException ausente) {
            LOGGER.info("Wild Battle API ausente: selvagens no Difícil ficam com a IA padrão");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            LOGGER.warn("IA do Difícil para Pokémon selvagens desativada", error);
        }
    }

    /** Fim da batalha: as IAs escolhidas para os atores dela saem do mapa. */
    public static void fimDaBatalha(PokemonBattle battle) {
        synchronized (ESCOLHAS) {
            if (ESCOLHAS.isEmpty()) {
                return;
            }
            for (Object actor : battle.getActors()) {
                ESCOLHAS.remove(actor);
            }
        }
    }

    private static Object escolher(Object contexto) {
        if (indisponivel) {
            return null;
        }
        try {
            Object actor = ator.invoke(contexto);
            synchronized (ESCOLHAS) {
                Object escolha = ESCOLHAS.get(actor);
                if (escolha == null) {
                    PokemonBattle battle = (PokemonBattle) batalha.invoke(contexto);
                    escolha = battle != null && algumDificil(battle) && !RaidLevelSync.isRaid(battle) ? novaIa() : NENHUMA;
                    ESCOLHAS.put(actor, escolha);
                }
                return escolha == NENHUMA ? null : escolha;
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            indisponivel = true;
            LOGGER.warn("IA do Difícil para Pokémon selvagens desativada", error);
            return null;
        }
    }

    private static boolean algumDificil(PokemonBattle battle) throws ReflectiveOperationException {
        if (dificil == null) {
            dificil = Class.forName("com.p1nero.pokeverie.integration.rct.PokeverieDifficultyService")
                .getMethod("isHard", Player.class);
        }
        for (ServerPlayer player : battle.getPlayers()) {
            if ((Boolean) dificil.invoke(null, player)) {
                return true;
            }
        }
        return false;
    }

    private static BattleAI novaIa() throws ReflectiveOperationException {
        if (envoltorio == null) {
            Class<?> config = Class.forName("com.gitlab.surilexa.rbrctai.api.ai.config.RunBunAIConfig");
            configuracao = config.getConstructor(Boolean.class, String.class, Boolean.class, String.class, Boolean.class);
            runBun = Class.forName("com.gitlab.surilexa.rbrctai.api.ai.RunBunAI").getConstructor(config);
            envoltorio = Class.forName("com.p1nero.pokeverie.integration.rct.PokeverieRunBunBattleAI")
                .getConstructor(BattleAI.class, boolean.class);
        }
        // Mesmos parâmetros do Pokéverie, sem Teracristalização
        Object ia = runBun.newInstance(configuracao.newInstance(false, "", false, "", false));
        return (BattleAI) envoltorio.newInstance(ia, false);
    }
}
