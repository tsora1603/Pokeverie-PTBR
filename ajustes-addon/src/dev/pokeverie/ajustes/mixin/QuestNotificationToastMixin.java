package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.QuestHudBounds;
import dev.pokeverie.ajustes.QuestHudBounds.Panel;
import net.minecraft.client.Minecraft;
import org.arcadia.arc_quest.client.hud.quest.toast.QuestToastLayout;
import org.arcadia.arc_quest.client.hud.quest.tracker.TrackerLayout;
import org.arcadia.arc_quest.config.ArcQuestTrackerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "org.arcadia.arc_quest.client.hud.quest.toast.QuestNotificationToast", remap = false)
abstract class QuestNotificationToastMixin {
    @Unique
    private static final double pokeverieAjustes$GAP = 3.0;

    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$clearToast(CallbackInfo callback) {
        QuestHudBounds.clearToast();
    }

    @Redirect(method = "render", require = 0, at = @At(value = "INVOKE",
        target = "Lorg/arcadia/arc_quest/client/hud/quest/toast/QuestToastLayout;resolve(IIF)Lorg/arcadia/arc_quest/client/hud/quest/toast/QuestToastLayout$Frame;"))
    private QuestToastLayout.Frame pokeverieAjustes$anchorToTracker(int screenWidth, int screenHeight, float requestedScale) {
        QuestToastLayout.Frame toast = QuestToastLayout.resolve(screenWidth, screenHeight, requestedScale);
        Panel tracker = QuestHudBounds.currentTracker();
        if (tracker == null) {
            // O painel pode sumir quando a missão é concluída. Resolve a mesma configuração,
            // inclusive a posição relativa ao minimapa, usando um painel de altura mínima.
            double guiScale = Minecraft.getInstance().getWindow().getGuiScale();
            TrackerLayout.Frame anchor = TrackerLayout.resolve(screenWidth, screenHeight, guiScale, 1,
                ArcQuestTrackerConfig.layout(), 0.0F);
            tracker = new Panel(anchor.x(), anchor.y(), anchor.width(), 0.0);
        }
        QuestToastLayout.Frame anchored = pokeverieAjustes$position(toast, tracker, screenWidth, screenHeight);
        QuestHudBounds.recordToast(new Panel(anchored.x(), anchored.y(), anchored.width(), anchored.height()));
        return anchored;
    }

    @Unique
    private static QuestToastLayout.Frame pokeverieAjustes$position(
            QuestToastLayout.Frame toast, Panel tracker, int screenWidth, int screenHeight) {
        boolean rightSide = tracker.x() + tracker.width() / 2.0 >= screenWidth / 2.0;
        double x = rightSide ? tracker.right() - toast.width() : tracker.x();
        // A animação do Arc Quest desloca a notificação até seis unidades para a esquerda.
        x = Math.min(Math.max(x, 6.0 * toast.scale()), Math.max(0.0, screenWidth - toast.width()));
        double y = tracker.bottom() + pokeverieAjustes$GAP;
        if (y + toast.height() > screenHeight) {
            double above = tracker.y() - pokeverieAjustes$GAP - toast.height();
            y = above >= 0.0 ? above : Math.max(0.0, screenHeight - toast.height());
        }
        return new QuestToastLayout.Frame((float) x, (float) y, toast.width(), toast.height(), toast.scale());
    }
}
