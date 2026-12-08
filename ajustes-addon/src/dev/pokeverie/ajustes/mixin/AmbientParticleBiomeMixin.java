package dev.pokeverie.ajustes.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Partículas de ambiente: a cada quadro o jogo sorteia ~1.300 posições ao redor do jogador e consulta
// o bioma de cada uma pelo caminho com suavização de borda (8 consultas e contas de ruído por posição),
// ~7% do tempo Java do quadro. Para escolher partículas de bioma basta o bioma da célula de 4×4×4 blocos.
@Mixin(ClientLevel.class)
abstract class AmbientParticleBiomeMixin {
    @Redirect(method = "doAnimateTick", require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"))
    private Holder<Biome> pokeverieAjustes$cellBiome(ClientLevel level, BlockPos pos) {
        return level.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()));
    }
}
