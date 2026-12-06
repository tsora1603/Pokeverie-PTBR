package dev.pokeverie.ptbr.mixin;

import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Cobblemon Party Extras names the groups of the move swap list ("Level-Up Moves", "Egg Moves",
// "TM Moves", "Tutor Moves") with fixed English text.
@Mixin(targets = "party.extras.cobblemon.client.MoveSwapCategoryTracker", remap = false)
abstract class PartyExtrasSeparatorMixin {
    @ModifyVariable(method = "addSeparator(ILjava/lang/String;I)V", at = @At("HEAD"), argsOnly = true, require = 0)
    private static String pokeveriePtBr$label(String label) {
        String key = switch (label) {
            case "Level-Up Moves" -> "level_up_moves";
            case "Egg Moves" -> "egg_moves";
            case "TM Moves" -> "tm_moves";
            case "Tutor Moves" -> "tutor_moves";
            default -> null;
        };
        return key == null ? label : Language.getInstance().getOrDefault("pokeverie_ptbr.party_extras." + key, label);
    }
}
