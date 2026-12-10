package dev.pokeverie.ajustes;

import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Economia voltada para o craft: o dinheiro de batalha cresce em linha com os níveis da equipe
 * derrotada (o CobbleDollars usa o quadrado da soma dos níveis, e no fim do jogo um treinador
 * pagava 40 a 80 mil), a líder de Planta paga pouco mais que o banco pelas Frutas, e as lojas de
 * Lapilaz cobram o dobro.
 */
public final class Economia {
    /** CobbleDollars por nível derrotado, em média (sorteio entre 75% e 125%). */
    static final double POR_NIVEL = 10.0;
    /** Preço que a líder de Planta paga por Fruta (era 500). */
    public static final long FRUTA_LIDER = 40L;

    /** Fator sobre os preços das lojas de Lapilaz (LojasLapilazMixin). */
    public static final int LOJAS_LAPILAZ = 2;
    /** Preço do Bilhete de Troca Surpresa do Centro Pokémon de Lapilaz (LojasLapilazMixin). */
    public static final int BILHETE_TROCA = 5000;
    /** Verdadeiro enquanto a loja de Kitakami, que fica fora de Lapilaz, está sendo montada. */
    public static final ThreadLocal<Boolean> KITAKAMI = ThreadLocal.withInitial(() -> false);

    /** Tamanho da lista de venda dos aldeões antes de o mod preenchê-la (VillagerSellMixin). */
    public static final ThreadLocal<Integer> VENDA_ANTES = new ThreadLocal<>();

    private static Method ganhar;
    private static boolean procurou;

    private Economia() {
    }

    /** Paga a vitória sobre uma equipe com estes níveis; false se o CobbleDollars não respondeu. */
    public static boolean pagarBatalha(ServerPlayer player, List<Integer> niveis) {
        int soma = 0;
        for (Integer nivel : niveis) {
            if (nivel != null) {
                soma += nivel;
            }
        }
        double fator = 0.75 + player.getRandom().nextDouble() * 0.5;
        long valor = Math.max(1L, Math.round(soma * POR_NIVEL * fator));
        Method m = metodoGanhar();
        if (m == null) {
            return false;
        }
        try {
            m.invoke(null, player, BigInteger.valueOf(valor), true);
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static Method metodoGanhar() {
        if (!procurou) {
            procurou = true;
            try {
                ganhar = Class.forName("fr.harmex.cobbledollars.common.utils.extensions.PlayerExtensionKt")
                    .getMethod("earnCobbleDollars", Player.class, BigInteger.class, boolean.class);
            } catch (ReflectiveOperationException e) {
                ganhar = null;
            }
        }
        return ganhar;
    }
}
