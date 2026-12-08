package dev.pokeverie.ptbr.mixin;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

// Painel de equipes salvas do Cobblemon Party Extras no resumo: botões, nomes padrão e tooltips em inglês
// fixo. Prioridade acima da do Party Extras, para o método que ele acrescenta já existir.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.Summary", priority = 1100, remap = false)
abstract class PartyPresetPanelMixin {
    @Unique
    private static final String PRESET_PANEL = "renderPresetPanel(Lnet/minecraft/client/gui/GuiGraphics;IIII)V";
    @Unique
    private static final String PRESET_KEY = "screen.cobblemon_party_extras.presets.";
    @Unique
    private static final Pattern DEFAULT_NAME = Pattern.compile("Team ([1-6])");
    @Unique
    private static final Pattern SLOT_TITLE = Pattern.compile("Slot ([1-6]): (.*)");
    @Unique
    private static final Pattern TEAM_MEMBER = Pattern.compile("([1-6]\\. .+? )Lv\\.(\\d+)(.*)");

    @Dynamic("Panel added to Summary by Cobblemon Party Extras")
    @ModifyConstant(method = PRESET_PANEL, constant = @Constant(stringValue = "SAVE"), require = 0)
    private String pokeveriePtBr$saveButton(String label) {
        return pokeveriePtBr$presetText("save", label);
    }

    @Dynamic("Panel added to Summary by Cobblemon Party Extras")
    @ModifyConstant(method = PRESET_PANEL, constant = @Constant(stringValue = "LOAD"), require = 0)
    private String pokeveriePtBr$loadButton(String label) {
        return pokeveriePtBr$presetText("load", label);
    }

    @Dynamic("Row layout added to Summary by Cobblemon Party Extras")
    @ModifyArg(method = PRESET_PANEL, at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/client/gui/summary/Summary;partyExtras$fitTextToRow(Ljava/lang/String;I)Ljava/lang/String;"), index = 0, require = 0)
    private String pokeveriePtBr$displayPresetName(String name) {
        return pokeveriePtBr$localizedDefaultName(name);
    }

    @Unique
    private static String pokeveriePtBr$localizedDefaultName(String name) {
        if (name == null) {
            return null;
        }
        Matcher fallback = DEFAULT_NAME.matcher(name);
        return fallback.matches() ? pokeveriePtBr$presetText("default_name", "Team %s", fallback.group(1)) : name;
    }

    @Dynamic("Panel and tooltips added to Summary by Cobblemon Party Extras")
    @ModifyArg(method = PRESET_PANEL, at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"), index = 0, require = 0)
    private String pokeveriePtBr$presetTooltip(String text) {
        switch (text) {
            case "Empty preset":
                return pokeveriePtBr$presetText("empty", text);
            case "Saved team":
                return pokeveriePtBr$presetText("saved_team", text);
            case "Click to select this slot for SAVE/LOAD":
                return pokeveriePtBr$presetText("select_slot", text);
            default:
                Matcher title = SLOT_TITLE.matcher(text);
                if (title.matches()) {
                    return pokeveriePtBr$presetText("slot", "Slot %s: %s", title.group(1), pokeveriePtBr$localizedDefaultName(title.group(2)));
                }
                Matcher member = TEAM_MEMBER.matcher(text);
                if (member.matches()) {
                    return member.group(1) + pokeveriePtBr$presetText("level", "Lv.%s", member.group(2)) + member.group(3);
                }
                return text;
        }
    }

    @Unique
    private static String pokeveriePtBr$presetText(String key, String fallback, Object... args) {
        return Component.translatableWithFallback(PRESET_KEY + key, fallback, args).getString();
    }
}
