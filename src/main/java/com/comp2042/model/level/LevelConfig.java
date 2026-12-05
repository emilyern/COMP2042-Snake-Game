package com.comp2042.model.level;

public record LevelConfig(
        int levelNumber,
        String name,
        int coinTarget,
        double movementRate,
        int initialObstacles,
        boolean borderWrapping) {

    public static final int BOARD_WIDTH = 20;
    public static final int BOARD_HEIGHT = 20;

    public static final int MAX_INITIAL_OBSTACLES = 15;

    private static final int INITIAL_SNAKE_LENGTH = 2;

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