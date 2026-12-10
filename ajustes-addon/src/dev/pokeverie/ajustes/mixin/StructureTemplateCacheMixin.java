package dev.pokeverie.ajustes.mixin;

import dev.pokeverie.ajustes.EstruturasCache;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Moldes de estruturas (vilas, torres, masmorras...): o jogo guarda na memória todo molde que já leu, e
// o ModernFix só os solta quando a memória aperta. Explorando, isso passa de 200 MB. Aqui cada molde é
// marcado quando usado, e EstruturasCache tira da memória os que ficaram 3 minutos sem uso; se a geração
// precisar de novo, o jogo relê o arquivo.
@Mixin(StructureTemplateManager.class)
abstract class StructureTemplateCacheMixin implements EstruturasCache.Gerenciador {
    @Shadow
    @Final
    private Map<ResourceLocation, Optional<StructureTemplate>> structureRepository;

    @Unique
    private final Map<ResourceLocation, Long> pokeverieAjustes$usos = new ConcurrentHashMap<>();

    @Inject(method = "get", at = @At("HEAD"), require = 0)
    private void pokeverieAjustes$marcarUso(ResourceLocation id, CallbackInfoReturnable<Optional<StructureTemplate>> callback) {
        pokeverieAjustes$usos.put(id, System.nanoTime());
    }

    @Override
    public int pokeverieAjustes$soltarSemUso(long agora, long limite) {
        int antes = structureRepository.size();
        structureRepository.keySet().removeIf(id -> {
            // Moldes postos sem passar por get (bloco de estrutura): o prazo conta a partir de agora
            long uso = pokeverieAjustes$usos.computeIfAbsent(id, x -> agora);
            if (agora - uso < limite) {
                return false;
            }
            pokeverieAjustes$usos.remove(id);
            return true;
        });
        pokeverieAjustes$usos.keySet().retainAll(structureRepository.keySet());
        return antes - structureRepository.size();
    }
}
