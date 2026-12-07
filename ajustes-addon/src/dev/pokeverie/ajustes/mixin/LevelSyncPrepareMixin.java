package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import dev.pokeverie.ajustes.LevelSyncCopies;
import dev.pokeverie.ajustes.RaidLevelSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sincronização de nível do Core. Batalhas contra treinadores do RCT (ORDINARY_RCT) deixam de pôr os
 * dois lados no Nv. 50 e passam a funcionar como as de NPC dos mods (MOD_NPC), como os ginásios: com
 * a sincronização ligada, só os Pokémon do jogador acima do limite de nível lutam no limite. Nas
 * reides, os Pokémon acima do limite lutam no limite sempre (RaidLevelSync). Também registra as
 * cópias que a sincronização cria (LevelSyncCopies).
 */
@Mixin(targets = "com.p1nero.pokeverie.integration.rct.PokeverieLevelSyncService", remap = false)
abstract class LevelSyncPrepareMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "classifyBattle", require = 0, cancellable = true, at = @At("RETURN"))
    private static void pokeverieAjustes$rctLikeGyms(PokemonBattle battle, CallbackInfoReturnable<Object> callback) {
        if (callback.getReturnValue() instanceof Enum kind && kind.name().equals("ORDINARY_RCT")) {
            callback.setReturnValue(Enum.valueOf(kind.getDeclaringClass(), "MOD_NPC"));
        }
    }

    @Inject(method = "prepareBattle", require = 0, at = @At("HEAD"))
    private static void pokeverieAjustes$before(PokemonBattle battle, CallbackInfo callback) {
        LevelSyncCopies.beforeSync(battle);
    }

    @Inject(method = "prepareBattle", require = 0, at = @At("RETURN"))
    private static void pokeverieAjustes$after(PokemonBattle battle, CallbackInfo callback) {
        RaidLevelSync.apply(battle);
        LevelSyncCopies.afterSync(battle);
    }
}
