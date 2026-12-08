package dev.pokeverie.ajustes.mixin;

import com.bedrockk.molang.runtime.value.DoubleValue;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Cobblemon (molang): cada número escrito numa expressão ganhava o próprio valor (5 milhões nas
// animações com os addons). Números iguais passam a dividir o mesmo valor, que ninguém altera.
// A expressão em si continua única: ela guarda o texto de origem, lido em vários pontos.
@Mixin(targets = "com.bedrockk.molang.ast.NumberExpression", remap = false)
abstract class MolangNumberValueMixin {
    @Unique
    private static final Map<Object, DoubleValue> pokeverieAjustes$values = new ConcurrentHashMap<>();

    @Redirect(method = "<init>", require = 0, at = @At(value = "NEW",
        target = "(Ljava/lang/Object;)Lcom/bedrockk/molang/runtime/value/DoubleValue;"))
    private static DoubleValue pokeverieAjustes$sharedValue(Object value) {
        return value == null ? new DoubleValue(null) : pokeverieAjustes$values.computeIfAbsent(value, DoubleValue::new);
    }
}
