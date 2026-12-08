package dev.pokeverie.ptbr.mixin;

import java.util.Locale;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Tooltip de golpe do Cobblemon Party Extras: os rótulos de prioridade e contato e o efeito secundário
// ("Raise Atk", "Burn"...) vêm em inglês fixo.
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

    @Inject(method = "getSecondaryEffectDescription", require = 0, at = @At("RETURN"), cancellable = true)
    private static void pokeveriePtBr$effect(CallbackInfoReturnable<String> cir) {
        String effect = cir.getReturnValue();
        if (effect != null && !effect.isEmpty()) {
            String key = "pokeverie_ptbr.party_extras.effect." + effect.toLowerCase(Locale.ROOT).replace(' ', '_');
            cir.setReturnValue(Language.getInstance().getOrDefault(key, effect));
        }
    }
}
