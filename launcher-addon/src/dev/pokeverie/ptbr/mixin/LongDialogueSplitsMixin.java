package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.DialogueSplits;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Joins the parts of a long story line into whole sentences; see {@link DialogueSplits}. */
@Mixin(targets = "com.p1nero.pokeverie.quest.dialogue.PokeverieLongDialogueSplits", remap = false)
abstract class LongDialogueSplitsMixin {
    @Inject(method = "parts(Ljava/lang/String;)Ljava/util/List;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void pokeveriePtBr$joinSentences(String key, CallbackInfoReturnable<List<?>> callback) {
        List<Object> joined = DialogueSplits.join(key, callback.getReturnValue());
        if (joined != null) {
            callback.setReturnValue(joined);
        }
    }
}
