package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.pokemon.Pokemon;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import kotlin.Lazy;

/**
 * Peças para o Cobblemon deixar de guardar o que não usa em cada Pokémon (PokemonMoLangMixin e
 * SpawnExampleMixin).
 */
public final class PokemonSobDemanda {
    private PokemonSobDemanda() {
    }

    /**
     * Tabela de funções de script (MoLang) de um Pokémon que só é montada no primeiro acesso. O Cobblemon
     * monta cerca de 150 funções por Pokémon (8 KB) ao criá-lo, mas a maioria dos Pokémon guardados (times
     * dos treinadores, PC) nunca roda script nenhum. Qualquer leitura ou escrita monta a tabela antes,
     * então quem usa a tabela vê o mesmo conteúdo de antes.
     */
    public static final class Funcoes<K, V> extends HashMap<K, V> {
        private static final long serialVersionUID = 1L;

        private Runnable montar;
        private volatile boolean pronta;
        private boolean montando;

        public Funcoes(Map<? extends K, ? extends V> atuais, Runnable montar) {
            super(atuais);
            this.montar = montar;
        }

        private void garantir() {
            if (pronta) {
                return;
            }
            synchronized (this) {
                // montando: a própria montagem grava as funções na tabela por estes métodos
                if (pronta || montando) {
                    return;
                }
                montando = true;
                try {
                    montar.run();
                } finally {
                    montar = null;
                    montando = false;
                    pronta = true;
                }
            }
        }

        @Override public int size() { garantir(); return super.size(); }
        @Override public boolean isEmpty() { garantir(); return super.isEmpty(); }
        @Override public V get(Object key) { garantir(); return super.get(key); }
        @Override public V getOrDefault(Object key, V padrao) { garantir(); return super.getOrDefault(key, padrao); }
        @Override public boolean containsKey(Object key) { garantir(); return super.containsKey(key); }
        @Override public boolean containsValue(Object value) { garantir(); return super.containsValue(value); }
        @Override public V put(K key, V value) { garantir(); return super.put(key, value); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { garantir(); super.putAll(m); }
        @Override public V putIfAbsent(K key, V value) { garantir(); return super.putIfAbsent(key, value); }
        @Override public V remove(Object key) { garantir(); return super.remove(key); }
        @Override public boolean remove(Object key, Object value) { garantir(); return super.remove(key, value); }
        @Override public boolean replace(K key, V antigo, V novo) { garantir(); return super.replace(key, antigo, novo); }
        @Override public V replace(K key, V value) { garantir(); return super.replace(key, value); }
        @Override public void clear() { garantir(); super.clear(); }
        @Override public Set<K> keySet() { garantir(); return super.keySet(); }
        @Override public Collection<V> values() { garantir(); return super.values(); }
        @Override public Set<Map.Entry<K, V>> entrySet() { garantir(); return super.entrySet(); }
        @Override public V computeIfAbsent(K key, Function<? super K, ? extends V> f) { garantir(); return super.computeIfAbsent(key, f); }
        @Override public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> f) { garantir(); return super.computeIfPresent(key, f); }
        @Override public V compute(K key, BiFunction<? super K, ? super V, ? extends V> f) { garantir(); return super.compute(key, f); }
        @Override public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> f) { garantir(); return super.merge(key, value, f); }
        @Override public void forEach(BiConsumer<? super K, ? super V> acao) { garantir(); super.forEach(acao); }
        @Override public void replaceAll(BiFunction<? super K, ? super V, ? extends V> f) { garantir(); super.replaceAll(f); }

        @Override
        public Object clone() {
            garantir();
            return new HashMap<>(this);
        }
    }

    /** Pokémon de exemplo de uma regra de spawn, recriado só se alguém pedir de novo. */
    public static final class Exemplo implements Lazy<Pokemon> {
        private final Supplier<Pokemon> criar;
        private Pokemon valor;

        public Exemplo(Supplier<Pokemon> criar) {
            this.criar = criar;
        }

        @Override
        public synchronized Pokemon getValue() {
            if (valor == null) {
                valor = criar.get();
            }
            return valor;
        }

        @Override
        public synchronized boolean isInitialized() {
            return valor != null;
        }
    }
}
