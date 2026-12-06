package dev.pokeverie.ajustes;

import java.lang.reflect.Method;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * More Radical Cobblemon Trainers around villages. RCT only filters its spawns by biome; while a
 * player stands inside the area of a village (any structure tagged #minecraft:village), RCT's
 * spawn chance for that player goes up, the player's trainer cap grows by a few trainers
 * (VillageTrainerSpawnMixin) and an extra spawn attempt is made every EXTRA_ATTEMPT_TICKS. The
 * trainers themselves are RCT's: level cap, series and rewards stay as RCT decides.
 */
public final class VillageTrainers {
    /** Factor on RCT's globalSpawnChance and globalSpawnChanceMinimum, capped at 1. */
    public static final double CHANCE_FACTOR = 1.5;
    /** Trainers added to RCT's maxTrainersPerPlayer. */
    public static final int EXTRA_TRAINERS = 3;
    /** Interval of the extra spawn attempts, besides RCT's own. */
    static final int EXTRA_ATTEMPT_TICKS = 300;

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
