package dev.pokeverie.ptbr.mixin;

import dev.pokeverie.ptbr.PokeveriePtBr;
import java.io.InputStream;
import java.util.Objects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.p1nero.pokeverie.guide.PokeverieGameplayGuides", remap = false)
abstract class GameplayGuidesMixin {
    @Redirect(
        method = "readLines()Ljava/util/List;",
        at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"),
        require = 1
    )
    private static InputStream pokeveriePtBr$readTranslatedGuides(Class<?> owner, String path) {
        return Objects.requireNonNull(
            PokeveriePtBr.class.getResourceAsStream("/assets/pokeverie_ptbr/guide/gameplay_guides.md"),
            "O pacote de guias do Pokéverie PT-BR está incompleto"
        );
    }
}
