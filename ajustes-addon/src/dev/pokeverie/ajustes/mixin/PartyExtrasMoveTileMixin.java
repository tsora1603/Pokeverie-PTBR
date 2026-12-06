package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.CobblemonMoveTile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Cobblemon Party Extras replaces the four move cards of the summary with its own tile (flat card,
// dark bar with power, category and PP). Keep Cobblemon's card instead: its MoveSlotWidget handler
// calls renderSummaryTile and then cancels Cobblemon's rendering, but inside a catch (Exception)
// that returns without cancelling. Throwing here leaves the whole card to Cobblemon. The move swap
// list keeps Party Extras' tiles.
@Mixin(targets = "party.extras.cobblemon.client.SummaryMoveTileRenderer", remap = false)
abstract class PartyExtrasMoveTileMixin {
    @Inject(method = "renderSummaryTile", at = @At("HEAD"), require = 0)
    private static void pokeverieAjustes$useCobblemonTile(CallbackInfo callback) {
        throw CobblemonMoveTile.INSTANCE;
    }
}
