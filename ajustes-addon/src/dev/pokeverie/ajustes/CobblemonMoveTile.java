package dev.pokeverie.ajustes;

/**
 * Lançada no início do cartão de golpe do Cobblemon Party Extras no resumo, para o cartão do próprio
 * Cobblemon ser desenhado (PartyExtrasMoveTileMixin): o Party Extras a captura e não cancela o desenho
 * do Cobblemon. Uma instância só, sem pilha, para não custar nada a cada quadro.
 */
public final class CobblemonMoveTile extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public static final CobblemonMoveTile INSTANCE = new CobblemonMoveTile();

    private CobblemonMoveTile() {
        super("Cartão de golpe do Cobblemon", null, false, false);
    }
}
