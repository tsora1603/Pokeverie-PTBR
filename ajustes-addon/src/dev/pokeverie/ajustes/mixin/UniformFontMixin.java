package dev.pokeverie.ajustes.mixin;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Modern UI draws minecraft:uniform with the typeface chosen in its "Font" option. Cobblemon and
// several addons draw titles in that font, sized for Unifont, whose letters are smaller than
// Mojangles. Put the smaller "Mojangles Uniform" family (resourcepacks/MojanglesUniform.ttf) first
// in minecraft:uniform and keep the rest of the chosen typeface as fallback.
// Modern UI is not on the add-on's compile classpath, so its classes are reached by reflection.
@Mixin(targets = "icyllis.modernui.mc.text.TextLayoutEngine", remap = false)
abstract class UniformFontMixin {
    @Unique
    private static final System.Logger LOGGER = System.getLogger("pokeverie_ajustes");
    @Unique
    private static final ResourceLocation UNIFORM_FONT = ResourceLocation.withDefaultNamespace("uniform");
    // Modern UI registers each font family from resourcepacks/ as modernui:<lowercase-hyphenated name>.
    @Unique
    private static final ResourceLocation UNIFORM_FAMILY = ResourceLocation.fromNamespaceAndPath("modernui", "mojangles-uniform");
    @Unique
    private static final String DEFAULT_FAMILY = "Mojangles";

    @Shadow
    @Final
    private HashMap<ResourceLocation, Object> mFontCollections;

    @Shadow
    private int mResLevel;

    @Inject(method = "internalReload(I)V", at = @At("TAIL"), require = 0)
    private void pokeverieAjustes$useSmallerUniformFont(int scale, CallbackInfo callback) {
        Object uniformFamily = mFontCollections.get(UNIFORM_FAMILY);
        if (uniformFamily == null) {
            return;
        }
        try {
            ClassLoader loader = ((Object) this).getClass().getClassLoader();
            Class<?> collectionClass = Class.forName("icyllis.modernui.graphics.text.FontCollection", false, loader);
            Class<?> familyClass = Class.forName("icyllis.modernui.graphics.text.FontFamily", false, loader);
            var getFamilies = collectionClass.getMethod("getFamilies");
            var getFamilyName = familyClass.getMethod("getFamilyName");
            Object selected = Class.forName("icyllis.modernui.ModernUI", false, loader)
                .getMethod("getSelectedTypeface").invoke(null);

            List<Object> families = new ArrayList<>((List<?>) getFamilies.invoke(uniformFamily));
            for (Object family : (List<?>) getFamilies.invoke(selected)) {
                if (!DEFAULT_FAMILY.equals(getFamilyName.invoke(family)) && !families.contains(family)) {
                    families.add(family);
                }
            }
            Object array = Array.newInstance(familyClass, families.size());
            for (int i = 0; i < families.size(); i++) {
                Array.set(array, i, families.get(i));
            }
            Object collection = collectionClass.getConstructor(array.getClass()).newInstance(array);
            mFontCollections.put(UNIFORM_FONT, collection);

            // Keep the vanilla font set of minecraft:uniform in step, for code that reads glyphs from it.
            Field managerField = Class.forName("icyllis.modernui.mc.text.TextLayoutEngine", false, loader)
                .getDeclaredField("mVanillaFontManager");
            managerField.setAccessible(true);
            Object manager = managerField.get(this);
            if (manager == null) {
                return;
            }
            Field fontSetsField = manager.getClass().getDeclaredField("fontSets");
            fontSetsField.setAccessible(true);
            Object fontSet = ((Map<?, ?>) fontSetsField.get(manager)).get(UNIFORM_FONT);
            if (fontSet != null && fontSet.getClass().getName().equals("icyllis.modernui.mc.text.StandardFontSet")) {
                fontSet.getClass().getMethod("reload", collectionClass, int.class).invoke(fontSet, collection, mResLevel);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not apply the Mojangles Uniform font", e);
        }
    }
}
