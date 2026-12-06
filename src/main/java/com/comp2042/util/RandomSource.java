package com.comp2042.util;

/**
 * R03 - Abstraction for random integer generation.
 *
 * <p>Allows gameplay components to request random values
 * without depending directly on a concrete random
 * number generator.</p>
 *
 * <p>Production implementations can provide pseudorandom
 * values, while test implementations can provide
 * deterministic sequences to reproduce specific
 * gameplay scenarios.</p>
 *
 * <p>This abstraction supports dependency injection
 * and the Dependency Inversion Principle.</p>
 *
 * @see DefaultRandomSource
 * @see PlacementFinder
 */
public interface RandomSource {

    /**
     * Returns an integer within the specified bound.
     *
     * <p>Implementations must return a value greater than
     * or equal to zero and strictly less than the bound
     * for valid positive bounds.</p>
     *
     * @param bound the exclusive upper bound
     * @return an integer from zero inclusive to
     *         the specified bound exclusive
     * @throws IllegalArgumentException if the bound is not positive
     */
    int nextInt(int bound);
}