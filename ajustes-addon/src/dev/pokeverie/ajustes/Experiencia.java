package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Experiência de batalha com o Exp All: com ele equipado e a divisão de experiência ligada, cada
 * Pokémon do time que não desmaiou recebe a mesma fração (1/n) da experiência que ganharia lutando,
 * em vez de quem lutou ganhar tudo e os outros ganharem uma parte a mais (PlayerBattleActorMixin e
 * ExpAllShareMixin). Batalha automática (Auto-Battle, que monta uma batalha que nunca começa): a parte
 * do Exp All também sai pela metade, como a do Pokémon que lutou (xpMultiplier 0.5 em autobattle.json),
 * e o Exp All não reparte EVs.
 */
public final class Experiencia {
    /** Igual ao xpMultiplier de config/autobattle.json. */
    static final double AUTOMATICA = 0.5;
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String SERVICOS = "net.axelwf.cobblemonexpall.service.";
    private static Method equipado;
    private static Method compartilhando;
    private static boolean indisponivel;

    private Experiencia() {
    }

    /** Experiência que o Cobblemon dá a quem lutou (ou segura o Compartilhar Experiência). */
    public static int nativa(BattleActor actor, BattlePokemon pokemon, int experiencia) {
        // O Exp All não reparte com cópias da sincronização de nível; aí ninguém divide
        if (experiencia <= 0 || pokemon.getEffectedPokemon() != pokemon.getOriginalPokemon() || !expAll(actor)) {
            return experiencia;
        }
        return dividir(experiencia, partes(actor));
    }

    /** Parte do Exp All para quem não lutou (substitui o cálculo com shareMultiplier). */
    public static int compartilhada(BattlePokemon recipiente, BattlePokemon derrotado) {
        BattleActor actor = recipiente.getActor();
        double base = Cobblemon.INSTANCE.getExperienceCalculator().calculate(recipiente, derrotado, 1.0);
        if (automatica(actor)) {
            base *= AUTOMATICA;
        }
        return dividir(base, partes(actor));
    }

    /** Batalha do Auto-Battle: montada só para calcular recompensas, nunca começa. */
    public static boolean automatica(BattleActor actor) {
        if (actor == null) {
            return false;
        }
        PokemonBattle battle = actor.getBattle();
        return battle != null && !battle.getStarted();
    }

    private static int partes(BattleActor actor) {
        int vivos = 0;
        for (BattlePokemon pokemon : actor.getPokemonList()) {
            if (!pokemon.getEffectedPokemon().isFainted()) {
                vivos++;
            }
        }
        return Math.max(1, vivos);
    }

    private static int dividir(double experiencia, int partes) {
        return experiencia <= 0 ? 0 : Math.max(1, (int) Math.round(experiencia / partes));
    }

    private static boolean expAll(BattleActor actor) {
        if (indisponivel) {
            return false;
        }
        try {
            if (!actor.getClass().getName().equals("com.cobblemon.mod.common.battles.actor.PlayerBattleActor")) {
                return false;
            }
            Object player = actor.getClass().getMethod("getEntity").invoke(actor);
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return false;
            }
            if (equipado == null) {
                equipado = Class.forName(SERVICOS + "ExpAllEquipResolver").getMethod("isExpAllEquipped", ServerPlayer.class);
                compartilhando = Class.forName(SERVICOS + "ExpAllToggleService")
                    .getMethod("isExperienceSharingEnabled", ServerPlayer.class);
            }
            return (Boolean) compartilhando.invoke(null, serverPlayer) && (Boolean) equipado.invoke(null, serverPlayer);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            indisponivel = true;
            LOGGER.warn("Divisão de experiência do Exp All desativada", error);
            return false;
        }
    }
}
