package dev.pokeverie.ajustes;

import java.util.List;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * O NeoForge guarda na memória, durante todo o jogo, cada anotação encontrada nas classes de todos os mods.
 * Os mods consultam essa lista para achar as anotações deles (@Mod, @EventBusSubscriber, plugins do JEI etc.),
 * mas a maior parte dela são anotações que só servem ao compilador (Kotlin, nulidade, Mixin), que ninguém
 * consulta. Ao fim do carregamento, essas são retiradas da lista; as classes e as demais anotações ficam.
 */
public final class ScanDataLimpeza {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final List<String> PREFIXOS = List.of(
            "Lkotlin/Metadata;",
            "Lkotlin/jvm/",
            "Lkotlin/annotations/",
            "Lorg/jetbrains/annotations/",
            "Ljavax/annotation/",
            "Ljakarta/annotation/",
            "Lorg/checkerframework/",
            "Lcom/google/errorprone/",
            "Ledu/umd/cs/findbugs/",
            "Lorg/jspecify/",
            "Lorg/spongepowered/asm/mixin/",
            "Lcom/llamalad7/mixinextras/",
            "Lcom/oracle/truffle/",
            "Lcom/cobblemon/mod/relocations/oracle/truffle/",
            "Ljava/lang/annotation/",
            "Ljava/lang/FunctionalInterface;",
            "Ljava/lang/SafeVarargs;",
            "Ljava/lang/Deprecated;",
            "Lnet/minecraft/MethodsReturnNonnullByDefault;",
            "Lnet/minecraft/FieldsAreNonnullByDefault;",
            "Licyllis/modernui/annotation/",
            "Lcom/euphoriapatches/shadow/com/google/errorprone/",
            "Lcom/euphoriapatches/shadow/com/google/common/annotations/",
            "Llombok/");

    private ScanDataLimpeza() {
    }

    public static void onLoadComplete(FMLLoadCompleteEvent event) {
        // enqueueWork roda depois que os outros mods terminam este evento, então ninguém está lendo a lista
        event.enqueueWork(ScanDataLimpeza::limpar);
    }

    private static void limpar() {
        try {
            int antes = 0;
            int removidas = 0;
            for (ModFileScanData dados : ModList.get().getAllScanData()) {
                var anotacoes = dados.getAnnotations();
                antes += anotacoes.size();
                int tamanho = anotacoes.size();
                anotacoes.removeIf(anotacao -> inutil(anotacao.annotationType().getDescriptor()));
                removidas += tamanho - anotacoes.size();
            }
            LOGGER.info("Anotações de mods sem uso tiradas da memória: {} de {}", removidas, antes);
        } catch (RuntimeException | LinkageError error) {
            LOGGER.warn("Limpeza das anotações dos mods não aplicada", error);
        }
    }

    private static boolean inutil(String descritor) {
        for (String prefixo : PREFIXOS) {
            if (descritor.startsWith(prefixo)) {
                return true;
            }
        }
        return false;
    }
}
