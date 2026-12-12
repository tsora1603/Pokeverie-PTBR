package dev.pokeverie.ajustes;

/** Posições recentes do painel e da notificação do Arc Quest, em unidades da interface. */
public final class QuestHudBounds {
    private static final long STALE_MILLIS = 250L;

    private static boolean renderingTracker;
    private static boolean drewTracker;
    private static DrawnPanel tracker;
    private static DrawnPanel toast;

    private QuestHudBounds() {
    }

    public static void beginTracker() {
        renderingTracker = true;
        drewTracker = false;
    }

    public static void recordTracker(double x, double y, double width, double height) {
        if (!renderingTracker) {
            return;
        }
        drewTracker = true;
        tracker = new DrawnPanel(new Panel(x, y, width, height));
    }

    public static void endTracker() {
        if (!drewTracker) {
            tracker = null;
        }
        renderingTracker = false;
    }

    public static Panel currentTracker() {
        return current(tracker);
    }

    public static void clearToast() {
        toast = null;
    }

    public static void recordToast(Panel panel) {
        toast = new DrawnPanel(panel);
    }

    /** Borda inferior mais baixa entre os elementos que cruzam a faixa horizontal. */
    public static double bottomOver(double from, double to) {
        double trackerBottom = bottomOver(currentTracker(), from, to);
        double toastBottom = bottomOver(current(toast), from, to);
        return Double.isNaN(trackerBottom) ? toastBottom
            : Double.isNaN(toastBottom) ? trackerBottom : Math.max(trackerBottom, toastBottom);
    }

    private static Panel current(DrawnPanel drawn) {
        return drawn != null && System.currentTimeMillis() - drawn.seen() <= STALE_MILLIS ? drawn.panel() : null;
    }

    private static double bottomOver(Panel panel, double from, double to) {
        return panel != null && panel.x() < to && panel.right() > from ? panel.bottom() : Double.NaN;
    }

    public record Panel(double x, double y, double width, double height) {
        public double right() {
            return x + width;
        }

        public double bottom() {
            return y + height;
        }
    }

    private record DrawnPanel(Panel panel, long seen) {
        private DrawnPanel(Panel panel) {
            this(panel, System.currentTimeMillis());
        }
    }
}
