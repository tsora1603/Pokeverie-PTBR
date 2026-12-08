package dev.pokeverie.ajustes.mixin;

import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// MoreCulling: ao carregar os recursos, a varredura de formatos de recorte pedia o modelo de cada um
// dos ~59 mil estados de bloco não opacos, e isso obrigava o ModernFix a montar e guardar todos esses
// modelos (~440 MB). O modelo só mudaria o resultado se declarasse um formato de recorte próprio, e
// nenhum mod nem pacote do Pokéverie faz isso; sem ele, a varredura usa o formato de oclusão do bloco,
// como já fazia nos modelos sem esse formato. Prioridade acima da do MoreCulling (1000), para o método
// que ele acrescenta já existir.
@Mixin(value = BlockBehaviour.BlockStateBase.class, priority = 1500)
abstract class MoreCullingShapeScanMixin {
    @Redirect(method = "moreculling$initShapeCache", require = 0, remap = false, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;getBlockModel(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/resources/model/BakedModel;"))
    private BakedModel pokeverieAjustes$skipModel(BlockRenderDispatcher dispatcher, BlockState state) {
        return null;
    }
}
