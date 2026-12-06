package com.comp2042.model.level;

/**
 * Represents the immutable configuration of an Adventure level.
 *
 * <p>Each level defines its coin collection objective,
 * base movement rate, initial obstacle count and
 * border-wrapping behaviour.</p>
 *
 * <p>Configuration values are validated during construction
 * to prevent invalid level settings and coin objectives
 * that exceed the available board capacity.</p>
 *
 * <p>All Adventure levels share the same board dimensions,
 * while their gameplay settings vary to provide increasing
 * difficulty.</p>
 *
 * @param levelNumber the positive level identification number
 * @param name the non-blank display name of the level
 * @param coinTarget the required number of collected coins
 * @param movementRate the positive, finite base movement rate
 * @param initialObstacles the number of obstacles placed initially
 * @param borderWrapping whether crossing board boundaries is permitted
 * @see LevelRepository
 * @see LevelProgression
 */
public record LevelConfig(
        int levelNumber,
        String name,
        int coinTarget,
        double movementRate,
        int initialObstacles,
        boolean borderWrapping) {

    /** Width of every Adventure board in grid cells. */
    public static final int BOARD_WIDTH = 20;

    /** Height of every Adventure board in grid cells. */
    public static final int BOARD_HEIGHT = 20;

    /** Maximum permitted number of initial level obstacles. */
    public static final int MAX_INITIAL_OBSTACLES = 15;

    /** Number of board cells occupied by the initial snake. */
    private static final int INITIAL_SNAKE_LENGTH = 2;

    /**
     * Creates and validates an Adventure level configuration.
     *
     * <p>The coin target must not exceed the available board
     * capacity after accounting for the initial snake length
     * and configured obstacles.</p>
     *
     * <p>Validation occurs before the record is constructed,
     * preventing invalid configurations from entering the
     * gameplay model.</p>
     *
     * @param levelNumber the positive level number
     * @param name the non-blank level name
     * @param coinTarget the positive coin collection objective
     * @param movementRate the positive, finite movement rate
     * @param initialObstacles the initial obstacle count
     * @param borderWrapping whether border wrapping is enabled
     * @throws IllegalArgumentException if the level number,
     *         name, coin target, movement rate or obstacle
     *         count is invalid, or if the target exceeds
     *         the available board capacity
     */
    public LevelConfig {

        if (levelNumber <= 0) {
            throw new IllegalArgumentException(
                    "Level number must be positive"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Level name must not be empty"
            );
        }

        if (coinTarget <= 0) {
            throw new IllegalArgumentException(
                    "Coin target must be positive"
            );
        }

        if (!Double.isFinite(movementRate)
                || movementRate <= 0) {
            throw new IllegalArgumentException(
                    "Movement rate must be finite and positive"
            );
        }

        if (initialObstacles < 0
                || initialObstacles > MAX_INITIAL_OBSTACLES) {
            throw new IllegalArgumentException(
                    "Invalid initial obstacle count"
            );
        }

        int availableCapacity =
                BOARD_WIDTH * BOARD_HEIGHT
                        - INITIAL_SNAKE_LENGTH
                        - initialObstacles;

        if (coinTarget > availableCapacity) {
            throw new IllegalArgumentException(
                    "Coin target exceeds board capacity"
            );
        }
    }
}