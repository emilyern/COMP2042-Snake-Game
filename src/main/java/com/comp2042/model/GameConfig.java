
package com.comp2042.model;

public final class GameConfig {

    public static final int DEFAULT_WIDTH = 20;

    public static final int DEFAULT_HEIGHT = 20;

    public static final boolean DEFAULT_POWER_UP = true;

    public static final char DEFAULT_DIFFICULTY = 'N';

    // B22 - Minimum dimensions required for initial
    // snake placement and coin generation.
    private static final int MIN_WIDTH = 3;

    private static final int MIN_HEIGHT = 1;

    private final int width;

    private final int height;

    private final boolean powerUp;

    private final char difficulty;

    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            char difficulty) {

        // B22 - Validate configuration before assignment.
        validateDimensions(width, height);

        validateDifficulty(difficulty);

        this.width = width;

        this.height = height;

        this.powerUp = powerUp;

        this.difficulty = difficulty;
    }

    public static GameConfig defaults() {

        return new GameConfig(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                DEFAULT_POWER_UP,
                DEFAULT_DIFFICULTY
        );
    }

    // B22 - Validate board dimensions and area.
    private static void validateDimensions(
            int width,
            int height) {

        if (width < MIN_WIDTH) {

            throw new IllegalArgumentException(
                    "Board width must be at least "
                            + MIN_WIDTH
            );
        }

        if (height < MIN_HEIGHT) {

            throw new IllegalArgumentException(
                    "Board height must be at least "
                            + MIN_HEIGHT
            );
        }

        // Use long multiplication to prevent integer overflow.
        long boardArea = (long) width * height;

        if (boardArea > Integer.MAX_VALUE) {

            throw new IllegalArgumentException(
                    "Board area exceeds the supported integer range"
            );
        }
    }

    // B11/B22 - Centralise difficulty validation.
    private static void validateDifficulty(
            char difficulty) {

        switch (difficulty) {

            case 'E':
            case 'N':
            case 'H':

                break;

            default:

                throw new IllegalArgumentException(
                        "Invalid difficulty: "
                                + difficulty
                                + ". Expected E, N or H."
                );
        }
    }

    public int getWidth() {

        return width;
    }

    public int getHeight() {

        return height;
    }

    public boolean isPowerUp() {

        return powerUp;
    }

    public char getDifficulty() {

        return difficulty;
    }
}
