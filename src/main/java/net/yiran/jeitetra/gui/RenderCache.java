package net.yiran.jeitetra.gui;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

/** Render-thread data. Values must not retain their recipe or ingredient key. */
public final class RenderCache<K, V> {
    private static volatile int generation;
    private int lastGeneration;
    private final Map<K, V> entries = new WeakHashMap<>();
    private final Function<K, V> prepare;

    public RenderCache(Function<K, V> prepare) {
        this.prepare = prepare;
    }

    public V get(K key) {
        int current = generation;
        if (lastGeneration != current) {
            entries.clear();
            lastGeneration = current;
        }
        return entries.computeIfAbsent(key, prepare);
    }

    public static void invalidateAll() {
        generation++;
    }

    public static int generation() {
        return generation;
    }
}
