package dev.pokeverie.ajustes;

/**
 * Thrown at the start of Cobblemon Party Extras' summary move tile so that Cobblemon's own tile is
 * drawn instead (see PartyExtrasMoveTileMixin). Party Extras catches it and then does not cancel
 * Cobblemon's rendering. Shared and without a stack trace, so throwing it every frame costs nothing.
 */
public final class CobblemonMoveTile extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public static final CobblemonMoveTile INSTANCE = new CobblemonMoveTile();

    private CobblemonMoveTile() {
        super("Draw Cobblemon's move tile", null, false, false);
    }
}
