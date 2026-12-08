package dev.pokeverie.ajustes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Spawn natural de mobs: a cada tick, em cada chunk perto de um jogador, o jogo sorteia posições e
// consulta bioma, estruturas e eventos de spawn para monstros, morcegos e peixes (~17% do tick do
// servidor). O Pokéverie Core já bloqueia os mobs minecraft:*, quark:*, mowziesmobs:* e outros, então
// quase todas essas tentativas terminam em nada. Cada chunk passa a tentar a cada 4 ticks, em vez de
// todo tick, revezando entre os chunks; o ciclo de animais (a cada 400 ticks) fica igual. Os Pokémon e
// os treinadores têm spawners próprios e não mudam.
@Mixin(NaturalSpawner.class)
abstract class VanillaSpawnRateMixin {
    @Inject(method = "spawnForChunk", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pokeverieAjustes$everyFourTicks(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state,
                                                        boolean spawnFriendlies, boolean spawnEnemies, boolean spawnPersistent,
                                                        CallbackInfo callback) {
        // spawnPersistent: o ciclo de 400 ticks dos animais (spawnFriendlies fica sempre ligado)
        if (spawnPersistent) {
            return;
        }
        ChunkPos pos = chunk.getPos();
        if (((level.getGameTime() + pos.x + 2L * pos.z) & 3L) != 0L) {
            callback.cancel();
        }
    }
}
