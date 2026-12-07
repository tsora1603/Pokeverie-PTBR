package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sincronização de nível nas reides do Raid Dens: no começo da batalha contra um chefe de reide, os
 * Pokémon do jogador acima do limite de nível dele lutam no limite, como nos ginásios, ligada ou não a
 * sincronização de nível do jogador (as estrelas dos cristais contam com isso). O Core troca cada um
 * por uma cópia no limite; o Pokémon de verdade não muda de nível, e LevelSyncCopies passa para ele os
 * EVs, o HP e os PP gastos. Roda dentro de prepareBattle (LevelSyncPrepareMixin), antes do registro das
 * cópias. Cada jogador tem a própria batalha contra o chefe, então cada um luta no próprio limite.
 */
public final class RaidLevelSync {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String SYNC_SERVICE = "com.p1nero.pokeverie.integration.rct.PokeverieLevelSyncService";
    private static final String PLAYER_ACTOR = "com.cobblemon.mod.common.battles.actor.PlayerBattleActor";
    private static Method setTeamLevel;
    private static boolean unavailable;

    private RaidLevelSync() {
    }

    public static void apply(PokemonBattle battle) {
        if (unavailable || !isRaid(battle)) {
            return;
        }
        try {
            for (BattleActor actor : battle.getActors()) {
                if (!actor.getClass().getName().equals(PLAYER_ACTOR)) {
                    continue;
                }
                Object player = actor.getClass().getMethod("getEntity").invoke(actor);
                if (!(player instanceof ServerPlayer serverPlayer)) {
                    continue;
                }
                int cap = RaidTiers.levelCap(serverPlayer);
                boolean above = false;
                for (BattlePokemon pokemon : actor.getPokemonList()) {
                    above |= pokemon.getEffectedPokemon().getLevel() > cap;
                }
                if (cap >= 100 || !above) {
                    continue;
                }
                if (setTeamLevel == null) {
                    setTeamLevel = Class.forName(SYNC_SERVICE)
                        .getDeclaredMethod("temporarilySetTeamLevel", BattleActor.class, int.class, boolean.class);
                    setTeamLevel.setAccessible(true);
                }
                // true: só os acima do limite
                setTeamLevel.invoke(null, actor, cap, true);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            unavailable = true;
            LOGGER.warn("Sincronização de nível nas reides desativada", error);
        }
    }

    /**
     * Batalha contra um chefe de reide do Raid Dens (ainda sem a sessão de reide, que vem depois): um
     * ator que não é jogador com o Pokémon marcado pelo Raid Dens (dado "raid") ou com a entidade de chefe.
     */
    static boolean isRaid(PokemonBattle battle) {
        for (BattleActor actor : battle.getActors()) {
            if (actor.getClass().getName().equals(PLAYER_ACTOR)) {
                continue;
            }
            for (BattlePokemon pokemon : actor.getPokemonList()) {
                Pokemon boss = pokemon.getOriginalPokemon();
                if (boss == null) {
                    continue;
                }
                if (boss.getPersistentData().getBoolean("raid")) {
                    return true;
                }
                Object entity = boss.getEntity();
                if (entity != null) {
                    try {
                        if ((boolean) entity.getClass().getMethod("crd_isRaidBoss").invoke(entity)) {
                            return true;
                        }
                    } catch (ReflectiveOperationException | RuntimeException error) {
                        // Sem os dados do Raid Dens
                    }
                }
            }
        }
        return false;
    }
}
