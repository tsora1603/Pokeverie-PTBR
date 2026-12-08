package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.LazyModels;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Cobblemon: na recarga de recursos, os arquivos de modelo só são indexados (LazyModels); o laço
// original recebe null de cada fábrica e não monta nada. A lista de arquivos continua vindo de
// listResources, então quem ajusta os arquivos ali (os locators de montaria do Pokéverie) segue valendo.
@Mixin(targets = "com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository", remap = false)
abstract class LazyModelRepositoryMixin {
    @Shadow @Final private static Map<ResourceLocation, Object> texturedModels;

    @Inject(method = "registerModels", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$clearIndex(ResourceManager resourceManager, CallbackInfo callback) {
        LazyModels.clear();
        texturedModels.clear();
    }

    @Redirect(method = "registerModels", require = 0, at = @At(value = "INVOKE",
        target = "Ljava/util/function/BiFunction;apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    @SuppressWarnings("unchecked")
    private Object pokeverieAjustes$indexOnly(BiFunction<Object, Object, Object> factory, Object file, Object resource) {
        LazyModels.index((BiFunction<ResourceLocation, Resource, ?>) (Object) factory, (ResourceLocation) file, (Resource) resource);
        return null;
    }

    @Inject(method = "registerModels", at = @At("TAIL"), require = 0)
    private void pokeverieAjustes$logIndex(ResourceManager resourceManager, CallbackInfo callback) {
        LazyModels.logIndexed();
    }
}
