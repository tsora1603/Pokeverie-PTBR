package dev.pokeverie.ajustes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;

/**
 * Cliques no painel de equipes salvas do Cobblemon Party Extras no resumo. O Party Extras e o Cobblemon
 * Move Filter acrescentam, os dois, um mouseClicked à tela de resumo do Cobblemon; o Mixin fica com só um,
 * e o painel para de responder quando o do Party Extras é o descartado. Aqui os cliques do Party Extras
 * são refeitos com os métodos auxiliares que ele continua acrescentando ao resumo.
 */
public final class PartyPresetClicks {
    private static final String SUMMARY = "com.cobblemon.mod.common.client.gui.summary.Summary";
    private static final String PARTY_EXTRAS_MIXIN = "party.extras.mixin.SummaryTeamAnalyzerMixin";

    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");

    private static Boolean active;
    private static Method isPanelVisible, isInside, getPresetName, getRowAt, blurEditing, openAnalyzer, playClick,
        partySignature, requestSave, requestLoad;
    private static Field sideScreenIndex, panelX, panelY, selectedSlot, editingSlot, signatureAtLoad, refreshTicks,
        buttonHovered;

    private PartyPresetClicks() {
    }

    /** true quando o clique foi no painel de equipes ou no botão do analisador de equipe. */
    public static boolean handle(Object summary, double x, double y, int button) {
        if (!isActive(summary)) {
            return false;
        }
        try {
            if (button == 0 && sideScreenIndex.getInt(summary) == 0
                && (boolean) isPanelVisible.invoke(summary, x, y)) {
                int px = panelX.getInt(summary);
                int py = panelY.getInt(summary);
                int slot = selectedSlot.getInt(summary);
                if ((boolean) isInside.invoke(summary, x, y, px + 2, py + 3, 33, 17)) {
                    requestSave.invoke(null, slot, getPresetName.invoke(summary, slot));
                    editingSlot.setInt(summary, -1);
                    playClick.invoke(summary);
                    return true;
                }
                if ((boolean) isInside.invoke(summary, x, y, px + 35, py + 3, 33, 17)) {
                    requestLoad.invoke(null, slot);
                    editingSlot.setInt(summary, -1);
                    signatureAtLoad.set(summary, partySignature.invoke(summary));
                    refreshTicks.setInt(summary, 120);
                    playClick.invoke(summary);
                    return true;
                }
                int row = (int) getRowAt.invoke(summary, x, y);
                if (row >= 0) {
                    selectedSlot.setInt(summary, row);
                    editingSlot.setInt(summary, row);
                    playClick.invoke(summary);
                    return true;
                }
                if (!(boolean) isInside.invoke(summary, x, y, px, py, 71, 102)) {
                    blurEditing.invoke(summary);
                }
            }
            if (button == 0 && buttonHovered.getBoolean(summary)) {
                openAnalyzer.invoke(summary);
                return true;
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            active = false;
            LOGGER.warn("Cliques nas equipes salvas do Party Extras desligados", error);
        }
        return false;
    }

    private static boolean isActive(Object summary) {
        if (active == null) {
            active = setUp(summary);
        }
        return active;
    }

    private static boolean setUp(Object summary) {
        try {
            Class<?> type = summary.getClass();
            while (!type.getName().equals(SUMMARY)) {
                type = type.getSuperclass();
                if (type == null) {
                    return false;
                }
            }
            MixinMerged merged = type.getDeclaredMethod("mouseClicked", double.class, double.class, int.class)
                .getAnnotation(MixinMerged.class);
            if (merged == null || PARTY_EXTRAS_MIXIN.equals(merged.mixin())) {
                return false; // o mouseClicked do Party Extras ficou: ele mesmo trata os cliques
            }
            isPanelVisible = method(type, "partyExtras$isPresetPanelVisible", double.class, double.class);
            isInside = method(type, "isInside", double.class, double.class, int.class, int.class, int.class, int.class);
            getPresetName = method(type, "partyExtras$getPresetNameForSlot", int.class);
            getRowAt = method(type, "partyExtras$getRowAt", double.class, double.class);
            blurEditing = method(type, "partyExtras$blurEditingField");
            openAnalyzer = method(type, "openTeamAnalyzer");
            playClick = method(type, "playClickSound");
            partySignature = method(type, "partyExtras$getCurrentClientPartySignature");
            sideScreenIndex = field(type, "sideScreenIndex");
            panelX = field(type, "partyExtras$panelX");
            panelY = field(type, "partyExtras$panelY");
            selectedSlot = field(type, "partyExtras$selectedPresetSlot");
            editingSlot = field(type, "partyExtras$editingPresetSlot");
            signatureAtLoad = field(type, "partyExtras$partySignatureAtLoadRequest");
            refreshTicks = field(type, "partyExtras$pendingPartyRefreshTicks");
            buttonHovered = field(type, "buttonHovered");
            Class<?> network = Class.forName("party.extras.network.PartyPresetNetworkManager", true,
                type.getClassLoader());
            requestSave = network.getMethod("requestSavePreset", int.class, String.class);
            requestLoad = network.getMethod("requestLoadPreset", int.class);
            LOGGER.info("Cliques nas equipes salvas do Party Extras refeitos (mouseClicked ficou com {})", merged.mixin());
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            LOGGER.warn("Cliques nas equipes salvas do Party Extras indisponíveis", error);
            return false;
        }
    }

    private static Method method(Class<?> type, String name, Class<?>... parameters) throws NoSuchMethodException {
        Method method = type.getDeclaredMethod(name, parameters);
        method.setAccessible(true);
        return method;
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
