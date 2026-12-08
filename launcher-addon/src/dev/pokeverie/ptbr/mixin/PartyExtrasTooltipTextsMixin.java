package dev.pokeverie.ptbr.mixin;

import java.util.Locale;
import java.util.Map;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

// Tooltips do Cobblemon Party Extras (natureza, Pokédex, tipo e golpe resumido): títulos, nomes de tipo e
// abreviações de stats vêm em inglês fixo no código. Os stats seguem as abreviações do glossário.
@Mixin(targets = {
    "party.extras.cobblemon.client.tooltip.NatureTooltipBuilder",
    "party.extras.cobblemon.client.tooltip.DexTooltipBuilder",
    "party.extras.cobblemon.client.tooltip.TypeTooltipBuilder",
    "party.extras.cobblemon.client.tooltip.CondensedMoveTooltipBuilder"}, remap = false)
abstract class PartyExtrasTooltipTextsMixin {
    @Unique
    private static final Map<String, String> pokeveriePtBr$KEYS = Map.of(
        "Neutral (No stat changes)", "neutral_nature",
        "Pokemon Info", "pokemon_info",
        "Type Info", "type_info",
        "No description available.", "no_description",
        "  Base Stats:", "base_stats",
        "  Forms:", "forms");
    @Unique
    private static final Map<String, String> pokeveriePtBr$STATS = Map.of("SpA", "Sp.A", "SpD", "Sp.D", "Spe", "Spd");

    @ModifyConstant(method = "*", require = 0, constant = {
        @Constant(stringValue = " Nature"), @Constant(stringValue = "Neutral (No stat changes)"),
        @Constant(stringValue = "Pokemon Info"), @Constant(stringValue = "Type Info"),
        @Constant(stringValue = "No description available."),
        @Constant(stringValue = "  Base Stats:"), @Constant(stringValue = "  Forms:"),
        @Constant(stringValue = "SpA"), @Constant(stringValue = "SpD"), @Constant(stringValue = "Spe")})
    private static String pokeveriePtBr$text(String text) {
        // A natureza traduzida já traz o efeito ("Rígida (↑Atk↓Sp.A)"); o sufixo some
        if (text.equals(" Nature")) {
            return "";
        }
        String key = pokeveriePtBr$KEYS.get(text);
        if (key != null) {
            return Language.getInstance().getOrDefault("pokeverie_ptbr.party_extras." + key, text);
        }
        return pokeveriePtBr$STATS.getOrDefault(text, text);
    }

    // Tipo do Hidden Power: traduzido só na hora de virar texto, porque o Party Extras escolhe a cor pelo
    // nome em inglês
    @ModifyArg(method = "buildDexTooltipUncached", require = 0, index = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private static String pokeveriePtBr$typeName(String text) {
        if (text.isEmpty() || !Character.isUpperCase(text.charAt(0)) || text.indexOf(' ') >= 0) {
            return text;
        }
        return Language.getInstance().getOrDefault("cobblemon.type." + text.toLowerCase(Locale.ROOT), text);
    }
}
