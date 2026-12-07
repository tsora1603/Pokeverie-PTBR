package org.arcadia.arc_quest.client.hud.quest.tracker;

// Só para compilar: no jogo vale a classe do Arc Quest.
public final class TrackerLayout {
    public static Frame resolve(int screenWidth, int screenHeight, double guiScale, int contentHeight, Settings settings, float topPush) {
        throw new AssertionError();
    }

    public record Settings(double x, double y, double scale) {
    }

    public record Frame(double x, double y, double width, double height, double uiScale, int contentWidth) {
    }
}
