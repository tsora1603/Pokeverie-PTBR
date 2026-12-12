package org.arcadia.arc_quest.client.hud.quest.toast;

// Só para compilar: em jogo vale a classe do Arc Quest.
public final class QuestToastLayout {
    public static Frame resolve(int screenWidth, int screenHeight, float requestedScale) {
        throw new AssertionError();
    }

    public record Frame(float x, float y, float width, float height, float scale) {
    }
}
