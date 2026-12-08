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

// Aba de informações do resumo: o Cobblemon Party Extras escreve as linhas de amizade e grupo ovo em inglês
// fixo, em escala 0,6, maior que a dos outros rótulos do resumo (0,5); em português passavam da caixa e
// também ficam em 0,5. Prioridade acima de 1000, para os métodos que o Party Extras acrescenta já existirem.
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
