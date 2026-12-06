package dev.pokeverie.ptbr.mixin;

import java.util.Locale;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Cobblemon Party Extras writes the happiness and egg group lines of the summary info tab in fixed English.
// It draws them at scale 0.6, larger than the other labels of the summary (0.5), and the Portuguese
// labels run past the box; draw them at 0.5 as well.
// Priority above 1000 so the methods merged by Party Extras are present.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.screens.info.InfoWidget", priority = 1100, remap = false)
abstract class PartyExtrasInfoLabelsMixin {
    @Dynamic("Added to InfoWidget by Cobblemon Party Extras")
    @ModifyConstant(method = "renderEggGroupAndHappiness", require = 0, constant = {
        @Constant(stringValue = "Happiness:"), @Constant(stringValue = "Happiness: "),
        @Constant(stringValue = "Egg Group:"), @Constant(stringValue = "Egg Group: ")})
    private String pokeveriePtBr$label(String label) {
        String key = label.startsWith("Happiness") ? "pokeverie_ptbr.party_extras.happiness" : "pokeverie_ptbr.party_extras.egg_group";
        String translated = Language.getInstance().getOrDefault(key, label.trim());
        return label.endsWith(" ") ? translated + " " : translated;
    }

    @Dynamic("Added to InfoWidget by Cobblemon Party Extras")
    @ModifyConstant(method = "renderEggGroupAndHappiness", require = 0, constant = @Constant(floatValue = 0.6F))
    private float pokeveriePtBr$scale(float scale) {
        return 0.5F;
    }

    @Dynamic("Added to InfoWidget by Cobblemon Party Extras")
    @Inject(method = "abbreviateEggGroup", require = 0, at = @At("HEAD"), cancellable = true)
    private void pokeveriePtBr$eggGroupName(String group, CallbackInfoReturnable<String> cir) {
        if (group == null) {
            return;
        }
        String id = group.trim().toLowerCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
        String key = "cobblemon.egg_group." + id;
        if (!id.equals("undiscovered") && Language.getInstance().has(key)) {
            cir.setReturnValue(Language.getInstance().getOrDefault(key));
        }
    }
}
