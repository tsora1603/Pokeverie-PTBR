package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.block.entity.PokemonPastureBlockEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import dev.pokeverie.ajustes.PastosLoot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drop de item de um Pokémon preso a um pasto: só o PastureLoot faz isso (derrotas e capturas não
 * passam por Pokémon no pasto). Limita a PastosLoot.MAXIMO pastos por jogador.
 */
@Mixin(targets = "com.cobblemon.mod.common.api.drop.ItemDropEntry", remap = false)
abstract class PastureLootMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void pokeverieAjustes$limitar(LivingEntity entity, ServerLevel level, Vec3 position, ServerPlayer player,
                                          CallbackInfo callback) {
        Object alvo = entity;
        if (!(alvo instanceof PokemonEntity pokemon)) {
            return;
        }
        PokemonPastureBlockEntity.Tethering pasto = pokemon.getTethering();
        if (pasto != null && !PastosLoot.permite(level, pasto.getPlayerId(), pasto.getPasturePos())) {
            callback.cancel();
        }
    }
}
