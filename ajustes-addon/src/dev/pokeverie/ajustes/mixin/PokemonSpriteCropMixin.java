package dev.pokeverie.ajustes.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.pokeverie.ajustes.PokemonSprites;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Desenha só o miolo dos ícones do E19, centrado no desenho, para os sprites
 * ocuparem o espaço do modelo 3D. Na lista do time do resumo e nos retratos
 * (time da lateral, batalha), o sprite é centrado no quadro e encolhido quando
 * não cabe nele.
 */
@Mixin(targets = "com.cobblemon.mod.common.api.gui.GuiUtilsKt", remap = false)
abstract class PokemonSpriteCropMixin {
    @Unique
    private static boolean pokeverieAjustes$crop;

    @Inject(method = "drawPosablePortrait", require = 0, at = @At("HEAD"))
    private static void pokeverieAjustes$enterPortrait(CallbackInfo callback) {
        PokemonSprites.enterPortrait();
    }

    @Inject(method = "drawPosablePortrait", require = 0, at = @At("RETURN"))
    private static void pokeverieAjustes$exitPortrait(CallbackInfo callback) {
        PokemonSprites.exitPortrait();
    }

    @Inject(method = "renderSprite", require = 0, at = @At("HEAD"))
    private static void pokeverieAjustes$prepare(PoseStack pose, ResourceLocation sprite, CallbackInfo callback) {
        pokeverieAjustes$crop = PokemonSprites.isSprite(sprite);
        if (!pokeverieAjustes$crop) {
            return;
        }
        float[] fit = PokemonSprites.prepare(sprite);
        if (fit != null) {
            // o quad vai de 0 a 2 na vertical; o centro dele vai para o centro do quadro,
            // mais o pulo do Pokémon selecionado e o acerto horizontal do time da lateral
            float scale = fit[0];
            pose.translate(fit[3], fit[1] + fit[2] - scale, 0F);
            pose.scale(scale, scale, 1F);
        }
    }

    @Inject(method = "renderSprite", require = 0, at = @At("RETURN"))
    private static void pokeverieAjustes$finish(PoseStack pose, ResourceLocation sprite, CallbackInfo callback) {
        if (pokeverieAjustes$crop) {
            pokeverieAjustes$crop = false;
            PokemonSprites.finish();
        }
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
