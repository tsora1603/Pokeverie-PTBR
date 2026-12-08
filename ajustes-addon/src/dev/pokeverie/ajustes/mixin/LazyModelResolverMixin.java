package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository;
import dev.pokeverie.ajustes.LazyModels;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Cobblemon: cada espécie/variação guardava, ao carregar, o modelo montado de todas as suas formas.
// Agora initialize só confere que os modelos existem, e getPoser monta o modelo na primeira vez.
// Se a montagem falhar, o IllegalStateException faz o Cobblemon usar o modelo substituto, como faria
// com um modelo ausente.
@Mixin(targets = "com.cobblemon.mod.common.client.render.VaryingRenderableResolver", remap = false)
abstract class LazyModelResolverMixin {
    @Shadow @Final private ResourceLocation name;
    @Shadow @Final private Map<Object, Object> posers;
    @Shadow @Final private Map<Object, Object> models;

    @Shadow public abstract Set<ResourceLocation> getAllModels();

    @Shadow public abstract VaryingModelRepository getRepository();

    @Shadow public abstract void setRepository(VaryingModelRepository repository);

    @Inject(method = "initialize", at = @At("HEAD"), cancellable = true, require = 0)
    private void pokeverieAjustes$initializeLazily(VaryingModelRepository repository, CallbackInfo callback) {
        setRepository(repository);
        posers.clear();
        models.clear();
        for (ResourceLocation model : getAllModels()) {
            if (!LazyModels.has(model) && !repository.getTexturedModels().containsKey(model)) {
                throw new IllegalStateException("Unable to load model " + model + " for " + name);
            }
        }
        callback.cancel();
    }

    @Redirect(method = "getPoser", require = 0, at = @At(value = "INVOKE",
        target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object pokeverieAjustes$modelOnDemand(Map<Object, Object> map, Object key) {
        Object value = map.get(key);
        if (map != models || value != null || !(key instanceof ResourceLocation model)) {
            return value;
        }
        value = LazyModels.get(getRepository().getTexturedModels(), model);
        if (value == null) {
            throw new IllegalStateException("Unable to load model " + model + " for " + name);
        }
        models.put(model, value);
        return value;
    }
}
