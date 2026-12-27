package com.kyroxova.naturallyaccelerated.platform;

import com.google.common.collect.ArrayTable;
import com.google.common.collect.ForwardingTable;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.kyroxova.naturallyaccelerated.engine.CartesianStateIndex;
import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

public final class CompactTransitionTable<S> extends ForwardingTable<Property<?>, Comparable<?>, S> {
    private static final int MIN_STATES = 8;
    private static final int MAX_STATES = 16384;
    private static final LongAdder DEFINITIONS = new LongAdder();
    private static final LongAdder STATES = new LongAdder();
    private static final ThreadLocal<PreviousDefinition> PREVIOUS = new ThreadLocal<>();

    private final CartesianStateIndex<Property<?>, Comparable<?>, S> index;
    private final int position;
    private volatile Table<Property<?>, Comparable<?>, S> expanded;

    private CompactTransitionTable(CartesianStateIndex<Property<?>, Comparable<?>, S> index, int position) {
        this.index = index;
        this.position = position;
    }

    public static <S> Table<Property<?>, Comparable<?>, S> create(
            Map<Map<Property<?>, Comparable<?>>, S> states,
            Map<Property<?>, Comparable<?>> values, Object state) {
        if (state.getClass() != BlockState.class || states.size() < MIN_STATES || states.size() > MAX_STATES) {
            return null;
        }
        var index = indexFor(states, values);
        if (index == null) {
            return null;
        }
        int position = index.position(values);
        if (position < 0 || index.state(position) != state) {
            return null;
        }
        STATES.increment();
        return new CompactTransitionTable<>(index, position);
    }

    @SuppressWarnings("unchecked")
    private static <S> CartesianStateIndex<Property<?>, Comparable<?>, S> indexFor(
            Map<Map<Property<?>, Comparable<?>>, S> states, Map<Property<?>, Comparable<?>> values) {
        PreviousDefinition previous = PREVIOUS.get();
        if (previous != null && previous.source().get() == states) {
            var cached = previous.index().get();
            if (cached != null || previous.unsupported()) {
                return (CartesianStateIndex<Property<?>, Comparable<?>, S>) cached;
            }
        }

        var index = buildIndex(states, values);
        PREVIOUS.set(new PreviousDefinition(new WeakReference<>(states), new WeakReference<>(index), index == null));
        if (index != null) {
            DEFINITIONS.increment();
        }
        return index;
    }

    private static <S> CartesianStateIndex<Property<?>, Comparable<?>, S> buildIndex(
            Map<Map<Property<?>, Comparable<?>>, S> states, Map<Property<?>, Comparable<?>> values) {
        var domains = new LinkedHashMap<Property<?>, List<Comparable<?>>>();
        for (Property<?> property : values.keySet()) {
            Class<?> type = property.getClass();
            if (type != BooleanProperty.class && type != DirectionProperty.class
                    && type != EnumProperty.class && type != IntegerProperty.class) {
                return null;
            }
            domains.put(property, List.copyOf(property.getPossibleValues()));
        }
        return CartesianStateIndex.create(domains, states);
    }

    public static long compactedDefinitions() {
        return DEFINITIONS.sum();
    }

    public static long compactedStates() {
        return STATES.sum();
    }

    @Override
    public S get(Object row, Object column) {
        var table = expanded;
        return table == null ? index.transition(position, row, column) : table.get(row, column);
    }

    @Override
    protected synchronized Table<Property<?>, Comparable<?>, S> delegate() {
        if (expanded == null) {
            Table<Property<?>, Comparable<?>, S> table = HashBasedTable.create();
            for (Property<?> property : index.keys()) {
                for (Comparable<?> value : index.values(property)) {
                    S neighbour = index.transition(position, property, value);
                    if (neighbour != null) {
                        table.put(property, value, neighbour);
                    }
                }
            }
            expanded = ArrayTable.create(table);
        }
        return expanded;
    }

    // The lookup cache retains neither a definition map nor its state graph between visits.
    private record PreviousDefinition(WeakReference<Object> source,
                                      WeakReference<CartesianStateIndex<?, ?, ?>> index,
                                      boolean unsupported) {}
}
