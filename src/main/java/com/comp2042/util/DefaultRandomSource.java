
package com.comp2042.util;

import java.util.Random;

public class DefaultRandomSource implements RandomSource {

    private final Random random;

    public DefaultRandomSource() {
        this.random = new Random();
    }

    public DefaultRandomSource(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }
}
