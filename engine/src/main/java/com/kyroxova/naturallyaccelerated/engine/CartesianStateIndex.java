package com.kyroxova.naturallyaccelerated.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Encodes a complete Cartesian product without changing the identity of its values. */
public final class CartesianStateIndex<K, V, S> {
    private static final int MAX_STATES = 16384;

    private final List<K> keys;
    private final Map<K, Axis<V>> axes;
    private final Object[] states;

    private CartesianStateIndex(List<K> keys, Map<K, Axis<V>> axes, int size) {
        this.keys = List.copyOf(keys);
        this.axes = Map.copyOf(axes);
        states = new Object[size];
    }

    public static <K, V, S> CartesianStateIndex<K, V, S> create(
            Map<K, List<V>> domains, Map<? extends Map<K, V>, S> entries) {
        var keys = new ArrayList<K>(domains.size());
        var axes = new HashMap<K, Axis<V>>();
        int size = 1;
        for (var domain : domains.entrySet()) {
            List<V> values = List.copyOf(domain.getValue());
            if (values.size() < 2 || size > MAX_STATES / values.size()) {
                return null;
            }
            var positions = new HashMap<V, Integer>();
            for (int position = 0; position < values.size(); position++) {
                if (positions.put(values.get(position), position) != null) {
                    return null;
                }
            }
            keys.add(domain.getKey());
            axes.put(domain.getKey(), new Axis<>(size, values, Map.copyOf(positions)));
            size *= values.size();
        }
        if (size != entries.size() || keys.isEmpty()) {
            return null;
        }

        var index = new CartesianStateIndex<K, V, S>(keys, axes, size);
        for (var entry : entries.entrySet()) {
            int position = index.position(entry.getKey());
            if (position < 0 || index.states[position] != null || entry.getValue() == null) {
                return null;
            }
            index.states[position] = entry.getValue();
        }
        return index;
    }

    public int position(Map<K, V> values) {
        if (values.size() != keys.size()) {
            return -1;
        }
        int position = 0;
        for (K key : keys) {
            Axis<V> axis = axes.get(key);
            V value = values.get(key);
            Integer digit = value == null ? null : axis.positions().get(value);
            if (digit == null) {
                return -1;
            }
            position += digit * axis.stride();
        }
        return position;
    }

    @SuppressWarnings("unchecked")
    public S state(int position) {
        return (S) states[position];
    }

    public S transition(int position, Object key, Object value) {
        Axis<V> axis = key == null ? null : axes.get(key);
        if (axis == null || value == null) {
            return null;
        }
        Integer digit = axis.positions().get(value);
        int current = position / axis.stride() % axis.values().size();
        return digit == null || digit == current ? null : state(position + (digit - current) * axis.stride());
    }

    public List<K> keys() {
        return keys;
    }

    public List<V> values(K key) {
        return axes.get(key).values();
    }

    private record Axis<V>(int stride, List<V> values, Map<V, Integer> positions) {}
}
