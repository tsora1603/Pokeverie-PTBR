package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import dev.pokeverie.ajustes.mixin.AIBattleActorAccessor;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pokémon selvagens no Difícil: lutam com a mesma IA dos treinadores da história no Difícil (RunBunAI
 * dentro do PokeverieRunBunBattleAI do Pokéverie, sem Teracristalização), em vez da IA padrão do
 * Cobblemon. Vale quando algum jogador da batalha está no Difícil. Reides do Raid Dens têm IA própria e
 * ficam como estão. Chamado na criação da batalha (WildBattleAiMixin), antes de a IA ser usada.
 */
public final class IaSelvagem {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String SELVAGEM = "com.cobblemon.mod.common.battles.actor.PokemonBattleActor";
    private static Method dificil;
    private static Constructor<?> runBun;
    private static Constructor<?> configuracao;
    private static Constructor<?> envoltorio;
    private static boolean indisponivel;

    private IaSelvagem() {
    }

    public static void aplicar(PokemonBattle battle) {
        if (indisponivel) {
            return;
        }
        try {
            boolean temSelvagem = false;
            for (BattleActor actor : battle.getActors()) {
                temSelvagem |= actor.getClass().getName().equals(SELVAGEM);
            }
            if (!temSelvagem || !algumDificil(battle) || RaidLevelSync.isRaid(battle)) {
                return;
            }
            for (BattleActor actor : battle.getActors()) {
                if (actor.getClass().getName().equals(SELVAGEM)) {
                    ((AIBattleActorAccessor) (Object) actor).pokeverieAjustes$setBattleAI(novaIa());
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            indisponivel = true;
            LOGGER.warn("IA do Difícil para Pokémon selvagens desativada", error);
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
