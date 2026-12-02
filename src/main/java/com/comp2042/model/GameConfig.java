
package com.comp2042.model;

public final class GameConfig {

    public static final int DEFAULT_WIDTH = 20;

    public static final int DEFAULT_HEIGHT = 20;

    public static final boolean DEFAULT_POWER_UP = true;

    public static final char DEFAULT_DIFFICULTY = 'N';

    private final int width;

    private final int height;

    private final boolean powerUp;

    private final char difficulty;

    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            char difficulty) {

        // B22 - Preserve existing configuration behaviour
        // before implementing regression-test validation.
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
