package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.render.models.blockbench.bedrock.animation.BedrockAnimationGroup;
import com.google.gson.Gson;
import dev.pokeverie.ajustes.LazyAnimations;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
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

// Cobblemon: na recarga de recursos, os arquivos de animação só são indexados (a lista vai para
// LazyAnimations e o laço original não lê nada); cada grupo é lido na primeira consulta.
@Mixin(targets = "com.cobblemon.mod.common.client.render.models.blockbench.bedrock.animation.BedrockAnimationRepository", remap = false)
abstract class LazyAnimationRepositoryMixin {
    @Shadow @Final private static Gson gson;
    @Shadow @Final private static Map<String, BedrockAnimationGroup> animationGroups;

    @Inject(method = "loadAnimations", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$clearIndex(ResourceManager resourceManager, List<String> directories, CallbackInfo callback) {
        LazyAnimations.clear();
    }

    @Redirect(method = "loadAnimations", require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/packs/resources/ResourceManager;listResources(Ljava/lang/String;Ljava/util/function/Predicate;)Ljava/util/Map;"))
    private Map<ResourceLocation, Resource> pokeverieAjustes$indexOnly(ResourceManager manager, String directory, Predicate<ResourceLocation> filter) {
        LazyAnimations.index(manager.listResources(directory, filter));
        return Collections.emptyMap();
    }

    @Inject(method = "loadAnimations", at = @At("TAIL"), require = 0)
    private void pokeverieAjustes$logIndex(ResourceManager resourceManager, List<String> directories, CallbackInfo callback) {
        LazyAnimations.logIndexed();
    }

    @Redirect(method = {"tryGetAnimation", "getAnimation", "getAnimationOrNull"}, require = 0, at = @At(value = "INVOKE",
        target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object pokeverieAjustes$loadOnDemand(Map<?, ?> map, Object key) {
        return map == animationGroups ? LazyAnimations.get(animationGroups, gson, key) : map.get(key);
    }
}
