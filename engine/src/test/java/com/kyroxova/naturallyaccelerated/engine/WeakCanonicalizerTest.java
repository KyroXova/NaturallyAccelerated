package com.kyroxova.naturallyaccelerated.engine;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeakCanonicalizerTest {
    private record ModelId(String value) {}

    @Test
    void sharesEqualValuesAndCountsOnlyReplacements() {
        var pool = new WeakCanonicalizer<ModelId>(4);
        var first = new ModelId("block/stone");
        var duplicate = new ModelId("block/stone");
        assertNotSame(first, duplicate);
        assertSame(first, pool.canonicalize(first));
        assertSame(first, pool.canonicalize(duplicate));
        assertSame(first, pool.canonicalize(first));
        assertEquals(new WeakCanonicalizer.Statistics(3, 1), pool.reset());
        assertSame(duplicate, pool.canonicalize(duplicate));
        assertEquals(new WeakCanonicalizer.Statistics(1, 0), pool.reset());
        assertEquals(new WeakCanonicalizer.Statistics(0, 0), pool.reset());
    }

    @Test
    void collisionsPreserveValuesAndEvictWithinCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new WeakCanonicalizer<>(0));
        var pool = new WeakCanonicalizer<ModelId>(1);
        var first = new ModelId("block/first");
        var second = new ModelId("block/second");
        var duplicate = new ModelId("block/first");
        assertSame(first, pool.canonicalize(first));
        assertSame(second, pool.canonicalize(second));
        assertSame(duplicate, pool.canonicalize(duplicate));
        assertEquals(new WeakCanonicalizer.Statistics(3, 0), pool.reset());
    }

    @Test
    void concurrentEqualValuesResolveToOneLiveRepresentative() throws Exception {
        var pool = new WeakCanonicalizer<ModelId>(8);
        var firstValue = new ModelId("block/stone");
        var secondValue = new ModelId("block/stone");
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var first = executor.submit(() -> {
                start.await();
                return pool.canonicalize(firstValue);
            });
            var second = executor.submit(() -> {
                start.await();
                return pool.canonicalize(secondValue);
            });
            start.countDown();
            var representative = first.get();
            assertSame(representative, second.get());
            assertTrue(List.of(firstValue, secondValue).stream().anyMatch(value -> value == representative));
            assertEquals(new WeakCanonicalizer.Statistics(2, 1), pool.reset());
        } finally {
            executor.shutdownNow();
        }
    }
}
