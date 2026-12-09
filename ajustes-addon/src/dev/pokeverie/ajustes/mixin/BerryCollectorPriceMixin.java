package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.Economia;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Líder de Planta: paga 40 por Fruta, em vez de 500 (o banco paga 26). */
@Pseudo
@Mixin(targets = "com.p1nero.pokeverie.quest.sidequest.PokeverieBerryCollectorSideQuestSetup", remap = false)
abstract class BerryCollectorPriceMixin {
    @ModifyConstant(method = "sellInventoryBerries", constant = @Constant(longValue = 500L))
    private static long pokeverieAjustes$preco(long original) {
        return Economia.FRUTA_LIDER;
    }
}
