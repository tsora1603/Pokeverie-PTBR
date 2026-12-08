package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.CobblemonMoveTile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// O Cobblemon Party Extras troca os quatro cartões de golpe do resumo pelo dele (cartão liso, barra escura
// com poder, categoria e PP). Fica o cartão do Cobblemon: o Party Extras chama renderSummaryTile e depois
// cancela o desenho do Cobblemon, mas dentro de um catch (Exception) que sai sem cancelar. A exceção
// lançada aqui deixa o cartão inteiro para o Cobblemon. A lista de troca é tratada em MoveSwapTiles.
@Mixin(targets = "party.extras.cobblemon.client.SummaryMoveTileRenderer", remap = false)
abstract class PartyExtrasMoveTileMixin {
    @Inject(method = "renderSummaryTile", at = @At("HEAD"), require = 0)
    private static void pokeverieAjustes$useCobblemonTile(CallbackInfo callback) {
        throw CobblemonMoveTile.INSTANCE;
    }
}
