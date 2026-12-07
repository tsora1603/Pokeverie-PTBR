package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Menu aberto do Pokénav (abrindo e aberto): o sprite do Pokémon pula o tempo todo. */
@Mixin(targets = {
    "com.metacontent.cobblenav.client.gui.widget.spawndata.OpeningSpawnDataDetail",
    "com.metacontent.cobblenav.client.gui.widget.spawndata.OpenedSpawnDataDetail",
}, remap = false)
abstract class PokenavDetailBobMixin {
    @Inject(method = "renderWidget", require = 0, at = @At("HEAD"))
    private void pokeverieAjustes$enter(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        PokemonSprites.navDetail(true);
    }

    @Inject(method = "renderWidget", require = 0, at = @At("RETURN"))
    private void pokeverieAjustes$exit(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo callback) {
        PokemonSprites.navDetail(false);
    }
}
