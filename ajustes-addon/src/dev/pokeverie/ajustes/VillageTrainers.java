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

/**
 * More Radical Cobblemon Trainers around villages. RCT only filters its spawns by biome; while a
 * player stands inside the area of a village (any structure tagged #minecraft:village), RCT's
 * spawn chance for that player goes up, the trainers around may reach VILLAGE_AREA_LIMIT
 * (VillageTrainerSpawnMixin) and an extra spawn attempt is made every EXTRA_ATTEMPT_TICKS.
 * Elsewhere, no trainer spawns once AREA_LIMIT spawned trainers are around. Neither limit grows with
 * the number of players. The trainers themselves are RCT's: level cap, series and rewards stay as
 * RCT decides.
 */
public final class VillageTrainers {
    /** Factor on RCT's globalSpawnChance and globalSpawnChanceMinimum, capped at 1. */
    public static final double CHANCE_FACTOR = 1.5;
    /** Interval of the extra spawn attempts, besides RCT's own. */
    static final int EXTRA_ATTEMPT_TICKS = 100;
    /**
     * Most spawned trainers around a player, counting the ones spawned for every player, however
     * many players are around: RCT's cap is per player, so players together would otherwise add up
     * their caps. Inside a village, VILLAGE_AREA_LIMIT is also each player's own cap.
     */
    public static final int AREA_LIMIT = 4;
    public static final int VILLAGE_AREA_LIMIT = 12;
    /** Horizontal and vertical reach of the area limits; RCT spawns trainers up to 70 and 30 blocks away. */
    private static final double AREA_HORIZONTAL = 80;
    private static final double AREA_VERTICAL = 40;
    private static final String TRAINER_CLASS = "com.gitlab.srcmc.rctmod.world.entities.TrainerMob";

    private static final System.Logger LOGGER = System.getLogger("pokeverie_ajustes");
    private static Method getInstance;
    private static Method getTrainerSpawner;
    private static Method attemptSpawnFor;
    private static boolean unavailable;

    private VillageTrainers() {
    }

    /** Whether the player stands in a chunk that a village's area reaches. */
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

    /** Whether the spawned (not persistent) trainers around the player already reach the area limit. */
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
            LOGGER.log(System.Logger.Level.WARNING, "Radical Cobblemon Trainers not available; no extra trainers in villages", error);
        }
    }
}
