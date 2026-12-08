package dev.pokeverie.ajustes.mixin;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// O Modern UI desenha a fonte minecraft:uniform com a família escolhida na opção "Fonte" dele. O Cobblemon
// e vários addons escrevem títulos nessa fonte, dimensionados para a Unifont, de letras menores que a
// Mojangles. A família menor "Mojangles Uniform" (resourcepacks/MojanglesUniform.ttf, de
// tools/build_mojangles.py) passa a vir primeiro em minecraft:uniform, com o resto da família escolhida
// como reserva. O Modern UI não está no classpath de compilação, então é acessado por reflexão.
@Mixin(targets = "icyllis.modernui.mc.text.TextLayoutEngine", remap = false)
abstract class UniformFontMixin {
    @Unique
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    @Unique
    private static final ResourceLocation UNIFORM_FONT = ResourceLocation.withDefaultNamespace("uniform");
    // O Modern UI registra cada família de resourcepacks/ como modernui:<nome em minúsculas com hífens>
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

            // O conjunto de fontes do Minecraft para minecraft:uniform acompanha, para quem lê os glifos dele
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
            LOGGER.warn("Não deu para aplicar a fonte Mojangles Uniform", e);
        }
    }
}
