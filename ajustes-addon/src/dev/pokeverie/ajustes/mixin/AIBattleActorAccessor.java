package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Troca a IA de um ator controlado pelo jogo (IaSelvagem). */
@Mixin(targets = "com.cobblemon.mod.common.api.battles.model.actor.AIBattleActor", remap = false)
public interface AIBattleActorAccessor {
    @Accessor("battleAI")
    @Mutable
    void pokeverieAjustes$setBattleAI(BattleAI ai);
}
