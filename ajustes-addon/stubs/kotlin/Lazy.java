package kotlin;

// Stub do Kotlin, só para compilar (não vai no jar).
public interface Lazy<T> {
    T getValue();

    boolean isInitialized();
}
