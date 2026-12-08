package dev.pokeverie.ajustes;

import java.lang.reflect.Method;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mais treinadores do Radical Cobblemon Trainers nas vilas. O RCT só filtra o spawn pelo bioma; com o
 * jogador dentro da área de uma vila (qualquer estrutura com a tag #minecraft:village), a chance de
 * spawn do RCT para ele sobe, os treinadores ao redor podem chegar a VILLAGE_AREA_LIMIT
 * (VillageTrainerSpawnMixin) e há uma tentativa extra a cada EXTRA_ATTEMPT_TICKS. Fora das vilas,
 * nenhum treinador surge com AREA_LIMIT treinadores já por perto. Nenhum dos limites cresce com o
 * número de jogadores. Os treinadores em si são os do RCT: limite de nível, séries e recompensas não mudam.
 */
public final class VillageTrainers {
    /** Fator sobre globalSpawnChance e globalSpawnChanceMinimum do RCT, até 1. */
    public static final double CHANCE_FACTOR = 1.5;
    /** Intervalo das tentativas extras, além das do próprio RCT. */
    static final int EXTRA_ATTEMPT_TICKS = 100;
    /**
     * Máximo de treinadores surgidos ao redor de um jogador, contando os de todos os jogadores por
     * perto: o limite do RCT é por jogador, e jogadores juntos somariam os limites. Na vila,
     * VILLAGE_AREA_LIMIT também é o limite de cada jogador.
     */
    public static final int AREA_LIMIT = 4;
    public static final int VILLAGE_AREA_LIMIT = 12;
    /** Alcance horizontal e vertical dos limites; o RCT faz treinadores surgirem a até 70 e 30 blocos. */
    private static final double AREA_HORIZONTAL = 80;
    private static final double AREA_VERTICAL = 40;
    private static final String TRAINER_CLASS = "com.gitlab.srcmc.rctmod.world.entities.TrainerMob";

    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static Method getInstance;
    private static Method getTrainerSpawner;
    private static Method attemptSpawnFor;
    private static boolean unavailable;

    private VillageTrainers() {
    }

    /** Se o jogador está num chunk alcançado pela área de uma vila. */
    public static boolean inVillage(Player player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        Registry<Structure> structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (Structure structure : level.structureManager().getAllStructuresAt(player.blockPosition()).keySet()) {
            if (structures.wrapAsHolder(structure).is(StructureTags.VILLAGE)) {
                return true;
            }
        }
        return false;
    }

    /** Se os treinadores surgidos (não persistentes) ao redor do jogador já chegam ao limite da área. */
    public static boolean crowded(Player player, boolean village) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        AABB area = player.getBoundingBox().inflate(AREA_HORIZONTAL, AREA_VERTICAL, AREA_HORIZONTAL);
        int count = level.getEntitiesOfClass(Mob.class, area,
            mob -> !mob.isPersistenceRequired() && mob.getClass().getName().equals(TRAINER_CLASS)).size();
        return count >= (village ? VILLAGE_AREA_LIMIT : AREA_LIMIT);
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (unavailable || !(event.getEntity() instanceof ServerPlayer player)
            || player.tickCount % EXTRA_ATTEMPT_TICKS != 0 || player.isSpectator() || !inVillage(player)) {
            return;
        }
        try {
            if (attemptSpawnFor == null) {
                Class<?> mod = Class.forName("com.gitlab.srcmc.rctmod.api.RCTMod");
                getInstance = mod.getMethod("getInstance");
                getTrainerSpawner = mod.getMethod("getTrainerSpawner");
                attemptSpawnFor = getTrainerSpawner.getReturnType().getMethod("attemptSpawnFor", Player.class);
            }
            Object spawner = getTrainerSpawner.invoke(getInstance.invoke(null));
            if (spawner != null) {
                attemptSpawnFor.invoke(spawner, player);
            }
        } catch (ReflectiveOperationException | LinkageError error) {
            unavailable = true;
            LOGGER.warn("Radical Cobblemon Trainers indisponível; sem treinadores extras nas vilas", error);
        }
    }
}
