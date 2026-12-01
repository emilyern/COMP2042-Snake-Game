package com.comp2042.util;

import java.util.ArrayDeque;
import java.util.Queue;

public class FakeRandomSource implements RandomSource {

    private final Queue<Integer> values = new ArrayDeque<>();

    public FakeRandomSource(int... values) {
        for (int value : values) {
            this.values.add(value);
        }
    }

    @Override
    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException(
                    "Bound must be positive"
            );
        }

        if (values.isEmpty()) {
            throw new IllegalStateException(
                    "No predefined random values remaining"
            );
        }

        int value = values.peek();

        if (value < 0 || value >= bound) {
            throw new IllegalArgumentException(
                    "Predefined value is outside the requested bound"
            );
        }

        return values.remove();
    }
}
