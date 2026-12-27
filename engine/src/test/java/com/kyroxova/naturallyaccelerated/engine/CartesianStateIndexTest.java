package com.kyroxova.naturallyaccelerated.engine;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class CartesianStateIndexTest {
    @Test
    void everyTransitionReturnsTheExistingStateForItsExactTuple() {
        Map<String, List<Integer>> domains = Map.of(
                "axis", List.of(2, 0, 1), "height", List.of(10, 20, 30), "lit", List.of(0, 1));
        Map<Map<String, Integer>, Object> states = new LinkedHashMap<>();
        for (Integer height : List.of(30, 20, 10)) {
            for (Integer lit : domains.get("lit")) {
                for (Integer axis : List.of(1, 0, 2)) {
                    states.put(Map.of("height", height, "lit", lit, "axis", axis), new Object());
                }
            }
        }

        var index = CartesianStateIndex.create(domains, states);
        assertNotNull(index);
        for (var state : states.entrySet()) {
            int position = index.position(state.getKey());
            assertSame(state.getValue(), index.state(position));
            for (var axis : domains.entrySet()) {
                for (Integer value : axis.getValue()) {
                    var neighbour = new LinkedHashMap<>(state.getKey());
                    Integer previous = neighbour.put(axis.getKey(), value);
                    Object expected = previous.equals(value) ? null : states.get(neighbour);
                    assertSame(expected, index.transition(position, axis.getKey(), value));
                }
            }
            assertNull(index.transition(position, "unknown", 1));
            assertNull(index.transition(position, "height", 40));
            assertNull(index.transition(position, "height", null));
        }
    }

    @Test
    void unsupportedOrIncompleteProductsFallBack() {
        var domains = Map.of("axis", List.of(1, 2));
        assertNull(CartesianStateIndex.create(domains, Map.of(Map.of("axis", 1), "one")));
        assertNull(CartesianStateIndex.create(domains, Map.of(Map.of("axis", 1), "one", Map.of("extra", 2), "two")));
        assertNull(CartesianStateIndex.create(Map.of("axis", List.of(1, 1)), Map.of(Map.of("axis", 1), "one")));

        List<Integer> values = IntStream.range(0, 129).boxed().toList();
        assertNull(CartesianStateIndex.create(Map.of("x", values, "y", values), Map.of()));
    }
}
