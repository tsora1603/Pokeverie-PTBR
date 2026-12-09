package dev.pokeverie.ajustes;

import com.catchrate.CatchRateFormula;
import com.catchrate.api.CatchRateModifierResult;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.resources.language.I18n;

/**
 * Junta ao Catch Rate Display os pesos da captura do pack (CapturaFatores) para o
 * Pokémon que ele está calculando: multiplicadores na lista de modificadores e, na
 * porcentagem final, captura crítica, tentativas extras e captura garantida.
 * Os ganchos ficam em mixin/CatchRate*Mixin; tudo roda na thread de render.
 */
public final class CapturaHud {
    /** Início das linhas só informativas: o painel mostra a descrição sem o "1.00x" do fim. */
    public static final String INFO = "⁠";

    private static boolean ativo;
    private static int entityId = -1;
    private static UUID uuid;

    private CapturaHud() {
    }

    /** O Catch Rate Display começou a calcular o Pokémon da mira. */
    public static void alvoMundo(int id) {
        ativo = true;
        entityId = id;
        uuid = null;
    }

    /** O Catch Rate Display começou a calcular um Pokémon da batalha. */
    public static void alvoBatalha(UUID pokemon) {
        ativo = pokemon != null;
        entityId = -1;
        uuid = pokemon;
    }

    /** Há um Pokémon em cálculo (fora disso, o Catch Rate Display fica como é). */
    public static boolean calculando() {
        return ativo;
    }

    public static void limpar() {
        ativo = false;
    }

    private static CapturaFatores.Fatores fatores() {
        return ativo ? CapturaFatores.doAlvo(entityId, uuid) : null;
    }

    /** Linhas extras da lista de modificadores do painel (os multiplicadores entram no cálculo dele). */
    public static List<CatchRateModifierResult> modificadores() {
        CapturaFatores.Fatores f = fatores();
        List<CatchRateModifierResult> lista = new ArrayList<>();
        if (f == null) {
            return lista;
        }
        if (f.garantia() == CapturaFatores.GARANTIA_PINGENTE) {
            lista.add(new CatchRateModifierResult(1F, INFO + I18n.get("pokeverie_ajustes.captura.garantida_pingente")));
        } else if (f.garantia() == CapturaFatores.GARANTIA_CORRENTES) {
            lista.add(new CatchRateModifierResult(1F, INFO + I18n.get("pokeverie_ajustes.captura.garantida_correntes")));
        }
        if (Math.abs(f.insignias() - 1F) > 1e-4F) {
            lista.add(new CatchRateModifierResult(f.insignias(), I18n.get("pokeverie_ajustes.captura.insignias")));
        }
        if (Math.abs(f.safari() - 1F) > 1e-4F) {
            String nome = f.safariNome().isEmpty() ? I18n.get("pokeverie_ajustes.captura.safari") : I18n.get(f.safariNome());
            lista.add(new CatchRateModifierResult(f.safari(), nome));
        }
        if (f.penalidadeNivel() < 1F) {
            lista.add(new CatchRateModifierResult(f.penalidadeNivel(), I18n.get("pokeverie_ajustes.captura.nivel")));
        }
        if (f.tentativas() > 0) {
            lista.add(new CatchRateModifierResult(1F, INFO + I18n.get("pokeverie_ajustes.captura.tentativas", f.tentativas())));
        }
        return lista;
    }

    /** Captura garantida pelo pingente ou pelas correntes. */
    public static boolean garantida() {
        CapturaFatores.Fatores f = fatores();
        return f != null && f.garantia() != CapturaFatores.GARANTIA_NENHUMA;
    }

    /**
     * Chance de captura em %, como o Cobblemon e o CobbleBadges jogam: na captura crítica
     * basta uma balançada (chance p), senão são quatro (p⁴); cada tentativa extra das
     * insígnias repete o lançamento inteiro se o anterior falhar.
     */
    public static float porcentagem(float taxaModificada) {
        if (garantida()) {
            return 100F;
        }
        int balancada = Math.round(CatchRateFormula.INSTANCE.calculateShakeProbability(taxaModificada));
        if (balancada >= 65537) {
            return 100F;
        }
        double p = Math.max(0, balancada) / 65537.0;
        double critica = CatchRateFormula.critChance$default(CatchRateFormula.INSTANCE, taxaModificada, 0, 2, null);
        double umaVez = critica * p + (1 - critica) * Math.pow(p, 4);
        CapturaFatores.Fatores f = fatores();
        int tentativas = f == null ? 0 : Math.max(0, f.tentativas());
        return (float) ((1 - Math.pow(1 - umaVez, tentativas + 1)) * 100.0);
    }

    /** Texto de uma linha da lista de modificadores, sem o multiplicador nas linhas informativas. */
    public static Object textoModificador(Object texto) {
        if (texto instanceof String s && s.startsWith(INFO)) {
            int fim = s.lastIndexOf(' ');
            return fim > 0 ? s.substring(INFO.length(), fim) : s.substring(INFO.length());
        }
        return texto;
    }
}
