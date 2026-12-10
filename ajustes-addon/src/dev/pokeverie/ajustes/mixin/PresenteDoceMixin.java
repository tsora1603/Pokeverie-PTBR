package dev.pokeverie.ajustes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Passeio por Lapilaz (quest inicial): o presente do vendedor da loja de experiência passa a ser o
 * doce que dá menos experiência, o Doce de Exp. PP (100 pontos), em vez do Doce de Exp. M (3.000).
 */
@Pseudo
@Mixin(targets = "com.p1nero.pokeverie.quest.sidequest.PokeverieFacilityAdventureQuestSetup", remap = false)
abstract class PresenteDoceMixin {
    @ModifyConstant(method = "<clinit>", require = 0, constant = @Constant(stringValue = "cobblemon:exp_candy_m"))
    private static String pokeverieAjustes$menorDoce(String original) {
        return "cobblemon:exp_candy_xs";
    }
}
