package dev.pokeverie.ajustes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;

/**
 * Cobblemon Party Extras and Cobblemon Move Filter both add mouseClicked to Cobblemon's Summary screen.
 * Mixin keeps only one of them, and the preset panel stops reacting when Party Extras loses. This class
 * replays the Party Extras click handling through the helpers that Party Extras still merges into Summary.
 */
public final class PartyPresetClicks {
    private static final String SUMMARY = "com.cobblemon.mod.common.client.gui.summary.Summary";
    private static final String PARTY_EXTRAS_MIXIN = "party.extras.mixin.SummaryTeamAnalyzerMixin";

    private static final System.Logger LOGGER = System.getLogger(PartyPresetClicks.class.getName());

    private static Boolean active;
    private static Method isPanelVisible, isInside, getPresetName, getRowAt, blurEditing, openAnalyzer, playClick,
        partySignature, requestSave, requestLoad;
    private static Field sideScreenIndex, panelX, panelY, selectedSlot, editingSlot, signatureAtLoad, refreshTicks,
        buttonHovered;

    private PartyPresetClicks() {
    }

    /** Returns true when the click was consumed by the preset panel or the team analyzer button. */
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
            LOGGER.log(System.Logger.Level.WARNING, "Party Extras preset click fix disabled", error);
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
                return false; // Party Extras handles its own clicks.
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
            LOGGER.log(System.Logger.Level.INFO, "Restoring Party Extras preset panel clicks (mouseClicked kept by " + merged.mixin() + ")");
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            LOGGER.log(System.Logger.Level.WARNING, "Party Extras preset click fix unavailable", error);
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
