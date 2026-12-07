package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.MinimapAnchor;
import org.arcadia.arc_quest.client.hud.quest.tracker.TrackerLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Quadro de missões do Arc Quest do lado direito: a altura passa a contar a
 * partir do fim do minimapa do Xaero. Com a posição vertical em 0 ele fica
 * logo abaixo do minimapa, na mesma distância em qualquer tela, e cresce para
 * baixo quando a missão tem mais objetivos.
 */
@Mixin(targets = "org.arcadia.arc_quest.client.hud.quest.tracker.TrackerLayout", remap = false)
abstract class QuestTrackerMinimapMixin {
    @Inject(method = "resolve", at = @At("RETURN"), cancellable = true, require = 0)
    private static void pokeverieAjustes$belowMinimap(int screenWidth, int screenHeight, double guiScale, int contentHeight,
            TrackerLayout.Settings settings, float topPush, CallbackInfoReturnable<TrackerLayout.Frame> callback) {
        TrackerLayout.Frame frame = callback.getReturnValue();
        double anchor = pokeverieAjustes$anchor(settings == null ? 1.0 : settings.x(), guiScale);
        if (frame == null || Double.isNaN(anchor)) {
            return;
        }
        double floor = screenHeight - pokeverieAjustes$bottomInset(screenHeight) - frame.height();
        double free = Math.max(0.0, floor - anchor);
        double y = Math.max(0.0, Math.min(anchor + free * (settings == null ? 0.0 : settings.y()), floor));
        callback.setReturnValue(new TrackerLayout.Frame(frame.x(), y, frame.width(), frame.height(), frame.uiScale(), frame.contentWidth()));
    }

    @Inject(method = "moveTo", at = @At("RETURN"), cancellable = true, require = 0)
    private static void pokeverieAjustes$moveBelowMinimap(TrackerLayout.Settings settings, int screenWidth, int screenHeight, double guiScale,
            int contentHeight, double pixelX, double pixelY, CallbackInfoReturnable<TrackerLayout.Settings> callback) {
        TrackerLayout.Settings moved = callback.getReturnValue();
        double anchor = pokeverieAjustes$anchor(moved == null ? 1.0 : moved.x(), guiScale);
        if (moved == null || Double.isNaN(anchor)) {
            return;
        }
        TrackerLayout.Frame frame = TrackerLayout.resolve(screenWidth, screenHeight, guiScale, contentHeight, moved, 0.0F);
        double free = screenHeight - pokeverieAjustes$bottomInset(screenHeight) - frame.height() - anchor;
        double y = free > 1.0E-4 ? (pixelY - anchor) / free : 0.0;
        callback.setReturnValue(new TrackerLayout.Settings(moved.x(), Math.max(0.0, Math.min(1.0, y)), moved.scale()));
    }

    @Unique
    private static double pokeverieAjustes$anchor(double x, double guiScale) {
        return x < 0.5 ? Double.NaN : MinimapAnchor.bottom(guiScale);
    }

    @Unique
    private static double pokeverieAjustes$bottomInset(int screenHeight) {
        return Math.min(4.0, Math.max(0, screenHeight - 1) / 2.0);
    }
}
