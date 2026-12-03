
package com.comp2042.model;

import java.util.Objects;

public final class GameConfig {

    public static final int DEFAULT_WIDTH = 20;

    public static final int DEFAULT_HEIGHT = 20;

    public static final boolean DEFAULT_POWER_UP = true;

    // R08 - Preserve the existing legacy constant.
    public static final char DEFAULT_DIFFICULTY = 'N';

    public static final Difficulty DEFAULT_DIFFICULTY_PROFILE =
            Difficulty.fromCode(DEFAULT_DIFFICULTY);

    // B22 - Minimum board dimensions.
    private static final int MIN_WIDTH = 3;

    private static final int MIN_HEIGHT = 1;

    private final int width;

    private final int height;

    private final boolean powerUp;

    // R08 - Replace primitive character with enum.
    private final Difficulty difficulty;

    // R08 - Preserve the legacy constructor.
    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            char difficulty) {

        this(
                width,
                height,
                powerUp,
                Difficulty.fromCode(difficulty)
        );
    }

    // R08 - Introduce type-safe configuration construction.
    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty) {

        // B22 - Preserve board-dimension validation.
        validateDimensions(width, height);

        this.difficulty = Objects.requireNonNull(
                difficulty,
                "Difficulty must not be null"
        );

        this.width = width;

        this.height = height;

        this.powerUp = powerUp;
    }

    public static GameConfig defaults() {

        return new GameConfig(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                DEFAULT_POWER_UP,
                DEFAULT_DIFFICULTY_PROFILE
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

        long boardArea = (long) width * height;

        if (boardArea > Integer.MAX_VALUE) {

            throw new IllegalArgumentException(
                    "Board area exceeds the supported integer range"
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

    // R08 - Preserve the existing character-based API.
    public char getDifficulty() {

        return difficulty.getCode();
    }

    // R08 - Provide the new type-safe difficulty API.
    public Difficulty getDifficultyProfile() {

        return difficulty;
    }
}
