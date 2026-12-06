package com.comp2042.util;

import java.util.Random;

/**
 * R03 - Default implementation of the random source abstraction.
 *
 * <p>Wraps {@link Random} to provide random integer generation
 * without requiring gameplay components to depend directly
 * on a concrete random number generator.</p>
 *
 * <p>Supports both automatically seeded and explicitly seeded
 * random number generation. Providing a fixed seed allows
 * random sequences to be reproduced during testing.</p>
 *
 * @see RandomSource
 * @see PlacementFinder
 */
public class DefaultRandomSource implements RandomSource {

    /** Underlying generator responsible for random number generation. */
    private final Random random;

    /**
     * Creates a random source using an automatically seeded generator.
     */
    public DefaultRandomSource() {
        this.random = new Random();
    }

    /**
     * Creates a random source using the supplied seed.
     *
     * <p>Generators constructed with the same seed produce
     * identical sequences when their methods are called
     * in the same order with the same arguments.</p>
     *
     * @param seed the initial random generator seed
     */
    public DefaultRandomSource(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Generates a random integer within the specified bound.
     *
     * @param bound the exclusive upper bound
     * @return a random integer from zero inclusive to
     *         the specified bound exclusive
     * @throws IllegalArgumentException if the bound is not positive
     */
    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }
}