package com.comp2042.model;

import java.util.Objects;

public final class GameConfig {

    public static final int DEFAULT_WIDTH = 20;
    public static final int DEFAULT_HEIGHT = 20;
    public static final boolean DEFAULT_POWER_UP = true;
    public static final char DEFAULT_DIFFICULTY = 'N';

    public static final Difficulty DEFAULT_DIFFICULTY_PROFILE =
            Difficulty.NORMAL;

    public static final GameMode DEFAULT_GAME_MODE =
            GameMode.ADVENTURE;

    public static final int DEFAULT_ADVENTURE_TARGET = 10;

    private static final int MIN_WIDTH = 3;
    private static final int MIN_HEIGHT = 1;
    private static final int INITIAL_SNAKE_LENGTH = 2;

    private final int width;
    private final int height;
    private final boolean powerUp;
    private final Difficulty difficulty;
    private final GameMode gameMode;
    private final int adventureCoinTarget;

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

    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty) {

        this(
                width,
                height,
                powerUp,
                difficulty,
                DEFAULT_GAME_MODE,
                null
        );
    }

    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty,
            GameMode gameMode) {

        this(
                width,
                height,
                powerUp,
                difficulty,
                gameMode,
                DEFAULT_ADVENTURE_TARGET
        );
    }

    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty,
            GameMode gameMode,
            int adventureCoinTarget) {

        this(
                width,
                height,
                powerUp,
                difficulty,
                gameMode,
                Integer.valueOf(adventureCoinTarget)
        );
    }

    private GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty,
            GameMode gameMode,
            Integer adventureCoinTarget) {

        validateDimensions(width, height);

        this.difficulty = Objects.requireNonNull(
                difficulty,
                "Difficulty must not be null"
        );

        this.gameMode = Objects.requireNonNull(
                gameMode,
                "Game mode must not be null"
        );

        if (adventureCoinTarget != null
                && adventureCoinTarget <= 0) {

            throw new IllegalArgumentException(
                    "Adventure coin target must be positive"
            );
        }

        this.width = width;
        this.height = height;
        this.powerUp = powerUp;

        this.adventureCoinTarget =
                adventureCoinTarget == null
                        ? width * height - INITIAL_SNAKE_LENGTH
                        : adventureCoinTarget;
    }

    private static void validateDimensions(
            int width,
            int height) {

        if (width < MIN_WIDTH) {

            throw new IllegalArgumentException(
                    "Board width must be at least 3"
            );
        }

        if (height < MIN_HEIGHT) {

            throw new IllegalArgumentException(
                    "Board height must be at least 1"
            );
        }

        if ((long) width * height > Integer.MAX_VALUE) {

            throw new IllegalArgumentException(
                    "Board area exceeds the supported integer range"
            );
        }
    }

    public static GameConfig defaults() {

        return new GameConfig(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                DEFAULT_POWER_UP,
                DEFAULT_DIFFICULTY_PROFILE
        );
    }

    public static GameConfig forMode(GameMode gameMode) {

        return new GameConfig(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                DEFAULT_POWER_UP,
                DEFAULT_DIFFICULTY_PROFILE,
                gameMode
        );
    }

    // F05 - Create Endless Mode using the selected difficulty.
    public static GameConfig forEndlessDifficulty(
            Difficulty difficulty) {

        return new GameConfig(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                DEFAULT_POWER_UP,
                difficulty,
                GameMode.ENDLESS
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

        return difficulty.getCode();
    }

    public Difficulty getDifficultyProfile() {

        return difficulty;
    }

    public GameMode getGameMode() {

        return gameMode;
    }

    public int getAdventureCoinTarget() {

        return adventureCoinTarget;
    }
}