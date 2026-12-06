package dev.pokeverie.ptbr;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Cobbreeding 2.2.2 (bundled with the Pokéverie Core) draws its neuter toggle (the egg button) inside
 * the summary's Info tab: every frame it builds a new button and adds it to the tab, which never
 * removes it. Hover and clicks then hit a pile of buttons. Newer Cobbreeding builds one button per
 * summary screen, left of the portrait; this class does the same with the 2.2.2 button and hides the
 * per-frame ones. Cobbreeding, Cobblemon and Minecraft's client classes are not on the add-on's
 * compile classpath, so everything goes through reflection.
 */
public final class NeuterButton {
    private static final String BUTTON = "ludichat.cobbreeding.gui.ToggleNeuterButton";
    private static final System.Logger LOGGER = System.getLogger(NeuterButton.class.getName());
    // Same place as Cobbreeding 2.3+: 16 px left of the summary, 31 px below its top.
    private static final int OFFSET_X = -16, OFFSET_Y = 31, SIZE = 19;
    private static final int SUMMARY_WIDTH = 331, SUMMARY_HEIGHT = 161;

    private static boolean creating;
    private static boolean failed;

    private NeuterButton() {
    }

    /** Called when any ToggleNeuterButton is built: hides it unless it is the one built here. */
    public static void onConstructed(Object button) {
        if (creating) {
            return;
        }
        try {
            setBoolean(button, "visible", false);
            setBoolean(button, "active", false);
        } catch (ReflectiveOperationException | RuntimeException e) {
            warn("Could not hide Cobbreeding's per-frame neuter button", e);
        }
    }

    /** Drops the per-frame buttons that Cobbreeding added to the Info tab. */
    public static void removeFromInfoTab(Object infoWidget) {
        try {
            Object children = infoWidget.getClass().getMethod("getChildren").invoke(infoWidget);
            ((List<?>) children).removeIf(child -> child != null && child.getClass().getName().equals(BUTTON));
        } catch (ReflectiveOperationException | RuntimeException e) {
            warn("Could not clean Cobbreeding's neuter buttons", e);
        }
    }

    /** Adds one neuter button to a freshly initialised summary screen; returns it, or null. */
    public static Object addTo(Object summary) {
        if (failed) {
            return null;
        }
        try {
            ClassLoader loader = summary.getClass().getClassLoader();
            Class<?> buttonClass = Class.forName(BUTTON, true, loader);
            Constructor<?> constructor = null;
            for (Constructor<?> candidate : buttonClass.getConstructors()) {
                if (candidate.getParameterCount() == 5) {
                    constructor = candidate;
                }
            }
            if (constructor == null) {
                return null;
            }
            int width = intField(summary, "width"), height = intField(summary, "height");
            int x = (width - SUMMARY_WIDTH) / 2 + OFFSET_X, y = (height - SUMMARY_HEIGHT) / 2 + OFFSET_Y;
            Object button;
            creating = true;
            try {
                button = constructor.newInstance(x, y, SIZE, SIZE, selectedPokemon(summary));
            } finally {
                creating = false;
            }
            Method add = findMethod(summary.getClass(), "addRenderableWidget");
            add.setAccessible(true);
            add.invoke(summary, button);
            return button;
        } catch (ClassNotFoundException e) {
            failed = true;
            return null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
            warn("Could not add the neuter button to the summary", e);
            return null;
        }
    }

    /** Points the button at the Pokémon now shown in the summary. */
    public static void update(Object button, Object summary) {
        if (button == null) {
            return;
        }
        try {
            Object pokemon = selectedPokemon(summary);
            for (Method method : button.getClass().getMethods()) {
                if (method.getName().equals("setPokemon") && method.getParameterCount() == 1) {
                    method.invoke(button, pokemon);
                    return;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            warn("Could not update the neuter button", e);
        }
    }

    private static Object selectedPokemon(Object summary) throws ReflectiveOperationException {
        Field field = findField(summary.getClass(), "selectedPokemon");
        return field.get(summary);
    }

    private static int intField(Object owner, String name) throws ReflectiveOperationException {
        return findField(owner.getClass(), name).getInt(owner);
    }

    private static void setBoolean(Object owner, String name, boolean value) throws ReflectiveOperationException {
        findField(owner.getClass(), name).setBoolean(owner, value);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // keep looking in the superclass
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Method findMethod(Class<?> type, String name) throws NoSuchMethodException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 1) {
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static void warn(String message, Throwable error) {
        LOGGER.log(System.Logger.Level.WARNING, message, error);
    }
}
