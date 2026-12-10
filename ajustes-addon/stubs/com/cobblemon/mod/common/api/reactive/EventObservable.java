package com.cobblemon.mod.common.api.reactive;

import com.cobblemon.mod.common.api.Priority;
import java.util.function.Consumer;

/** Só para compilar: assinatura do Cobblemon 1.8. */
public class EventObservable<T> {
    public ObservableSubscription<T> subscribe(Priority priority, Consumer<T> handler) {
        return null;
    }
}
