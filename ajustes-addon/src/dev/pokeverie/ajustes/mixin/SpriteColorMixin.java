package dev.pokeverie.ajustes.mixin;

import com.cobblemon.mod.common.client.gui.ProfileTransformType;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import com.cobblemon.mod.common.entity.PoseType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Com sprite 2D no lugar do modelo, o Cobblemon desenha o sprite sem a cor pedida (r, g, b, a): o
// Pokénav pede preto para Pokémon desconhecidos e recebia o sprite colorido. A cor passa ao sprite.
@Mixin(targets = "com.cobblemon.mod.common.client.gui.PokemonGuiUtilsKt", remap = false)
abstract class SpriteColorMixin {
    @Unique
    private static final float[] pokeverieAjustes$color = {1f, 1f, 1f, 1f};

    @Inject(method = "drawProfilePokemon(Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Quaternionf;Lcom/cobblemon/mod/common/entity/PoseType;Lcom/cobblemon/mod/common/client/render/models/blockbench/PosableState;FFLcom/cobblemon/mod/common/client/gui/ProfileTransformType;ZZFFFFFFI)V",
        at = @At("HEAD"), require = 0)
    private static void pokeverieAjustes$keepColor(ResourceLocation species, PoseStack poseStack, Quaternionf rotation,
            PoseType poseType, PosableState state, float partialTicks, float scale, ProfileTransformType transform,
            boolean applyBaseScale, boolean doQuirks, float r, float g, float b, float a, float headYaw, float headPitch,
            int blockLight, CallbackInfo callback) {
        pokeverieAjustes$color[0] = r;
        pokeverieAjustes$color[1] = g;
        pokeverieAjustes$color[2] = b;
        pokeverieAjustes$color[3] = a;
    }

    @Redirect(method = "drawProfilePokemon(Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Quaternionf;Lcom/cobblemon/mod/common/entity/PoseType;Lcom/cobblemon/mod/common/client/render/models/blockbench/PosableState;FFLcom/cobblemon/mod/common/client/gui/ProfileTransformType;ZZFFFFFFI)V",
        require = 0, at = @At(value = "INVOKE",
        target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;renderSprite(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/ResourceLocation;)V"))
    private static void pokeverieAjustes$coloredSprite(PoseStack poseStack, ResourceLocation sprite) {
        float[] color = pokeverieAjustes$color;
        boolean tinted = color[0] != 1f || color[1] != 1f || color[2] != 1f || color[3] != 1f;
        if (tinted) {
            RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
        }
        com.cobblemon.mod.common.api.gui.GuiUtilsKt.renderSprite(poseStack, sprite);
        if (tinted) {
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }
    }
}
