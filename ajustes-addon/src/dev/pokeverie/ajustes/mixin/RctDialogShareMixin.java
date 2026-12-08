package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.SharedDialogs;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// RCT: cada um dos ~1.500 tipos de treinador lia a própria cópia das falas (as padrão se repetem em
// quase todos), ~1 milhão de objetos de texto. Depois de carregar, as falas iguais passam a ser o mesmo
// objeto. Ninguém altera essas falas depois de carregadas (getDialog devolve um mapa só de leitura).
@Mixin(targets = "com.gitlab.srcmc.rctmod.api.data.pack.TrainerMobData", remap = false)
abstract class RctDialogShareMixin {
    @Shadow private Map<String, Object[]> dialog;

    @Inject(method = "onLoad", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$shareDialogs(CallbackInfo callback) {
        dialog = SharedDialogs.share(dialog);
    }
}
