package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.QuestHudBounds;
import org.arcadia.arc_quest.client.hud.quest.tracker.TrackerLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Guarda onde o quadro de missões do HUD foi desenhado (a prévia da tela de ajuste não conta). */
@Mixin(targets = "org.arcadia.arc_quest.client.hud.quest.tracker.QuestTrackerPanel", remap = false)
abstract class QuestTrackerBoundsMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$begin(CallbackInfo callback) {
        QuestHudBounds.beginTracker();
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$end(CallbackInfo callback) {
        QuestHudBounds.endTracker();
    }

    @Inject(method = "renderPanel", at = @At("RETURN"), require = 0)
    private void pokeverieAjustes$frame(CallbackInfoReturnable<TrackerLayout.Frame> callback) {
        TrackerLayout.Frame frame = callback.getReturnValue();
        if (frame != null) {
            QuestHudBounds.recordTracker(frame.x(), frame.y(), frame.width(), frame.height());
        }
    }
}
