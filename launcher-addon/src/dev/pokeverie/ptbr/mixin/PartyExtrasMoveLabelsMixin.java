package dev.pokeverie.ptbr.mixin;

import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

// Tooltip de golpe do Cobblemon Party Extras: os rótulos de prioridade e contato vêm em inglês fixo.
@Mixin(targets = "party.extras.cobblemon.client.tooltip.MoveTooltipBuilder", remap = false)
abstract class PartyExtrasMoveLabelsMixin {
    @ModifyConstant(method = "buildPriorityLine", require = 0, constant = @Constant(stringValue = "Priority:"))
    private static String pokeveriePtBr$priorityLabel(String label) {
        return Language.getInstance().getOrDefault("pokeverie_ptbr.party_extras.priority", label);
    }

    @ModifyConstant(method = "buildContactLine", require = 0, constant = @Constant(stringValue = "Contact:"))
    private static String pokeveriePtBr$contactLabel(String label) {
        return Language.getInstance().getOrDefault("pokeverie_ptbr.party_extras.contact", label);
    }
}
