package com.kyroxova.naturallyaccelerated.engine;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bounded sharing for immutable values with stable equality and hash codes. */
public final class WeakCanonicalizer<T> {
    private final List<WeakReference<T>> slots;
    private long lookups;
    private long shared;

    public WeakCanonicalizer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        slots = new ArrayList<>(Collections.nCopies(capacity, null));
    }

    public synchronized T canonicalize(T value) {
        int index = Math.floorMod(value.hashCode(), slots.size());
        WeakReference<T> slot = slots.get(index);
        T candidate = slot == null ? null : slot.get();
        lookups++;
        if (value.equals(candidate)) {
            if (candidate != value) {
                shared++;
            }
            return candidate;
        }
        slots.set(index, new WeakReference<>(value));
        return value;
    }

    public synchronized Statistics reset() {
        Statistics statistics = new Statistics(lookups, shared);
        Collections.fill(slots, null);
        lookups = 0;
        shared = 0;
        return statistics;
    }

    public record Statistics(long lookups, long shared) {}
}
