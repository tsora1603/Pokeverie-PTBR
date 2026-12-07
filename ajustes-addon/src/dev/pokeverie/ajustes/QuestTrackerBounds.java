package dev.pokeverie.ajustes;

/**
 * Onde o quadro de missões do Arc Quest terminou no último quadro do HUD, em
 * unidades da interface. As mensagens recentes do MineChat usam isso para
 * ficar sempre abaixo dele.
 */
public final class QuestTrackerBounds {
    /** Depois disso sem o quadro ser desenhado, ele conta como ausente. */
    private static final long STALE_MILLIS = 250L;

    private static boolean rendering;
    private static boolean drawn;
    private static volatile double left = Double.NaN;
    private static volatile double right = Double.NaN;
    private static volatile double bottom = Double.NaN;
    private static volatile long seen;

    private QuestTrackerBounds() {
    }

    public static void beginHud() {
        rendering = true;
        drawn = false;
    }

    public static void frame(double x, double y, double width, double height) {
        if (!rendering) {
            return;
        }
        drawn = true;
        left = x;
        right = x + width;
        bottom = y + height;
        seen = System.currentTimeMillis();
    }

    public static void endHud() {
        if (rendering && !drawn) {
            bottom = Double.NaN;
        }
        rendering = false;
    }

    /** Borda de baixo do quadro, se ele cruza a faixa de from a to na horizontal; senão NaN. */
    public static double bottomOver(double from, double to) {
        double b = bottom;
        if (Double.isNaN(b) || System.currentTimeMillis() - seen > STALE_MILLIS || left >= to || right <= from) {
            return Double.NaN;
        }
        return b;
    }
}
