package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Desenha só o miolo dos ícones do E19, para os sprites ocuparem o espaço do modelo 3D. */
@Mixin(targets = "com.cobblemon.mod.common.api.gui.GuiUtilsKt", remap = false)
abstract class PokemonSpriteCropMixin {
    @Unique
    private static boolean pokeverieAjustes$crop;

    @ModifyArg(method = "renderSprite", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V"))
    private static ResourceLocation pokeverieAjustes$sprite(ResourceLocation sprite) {
        pokeverieAjustes$crop = PokemonSprites.isSprite(sprite);
        return sprite;
    }

    @ModifyArg(method = "renderSprite", require = 0, index = 0, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setUv(FF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static float pokeverieAjustes$u(float u) {
        return pokeverieAjustes$crop ? PokemonSprites.cropU(u) : u;
    }

    @ModifyArg(method = "renderSprite", require = 0, index = 1, at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setUv(FF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static float pokeverieAjustes$v(float v) {
        return pokeverieAjustes$crop ? PokemonSprites.cropV(v) : v;
    }
}
