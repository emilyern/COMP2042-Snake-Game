package com.comp2042.model;

import javafx.scene.paint.Color;

import java.util.Objects;

public class Game {

    private static final Color BOARD_COLOR =
            Color.web("feffe4");

    private static final int LARGE_BOARD_HEIGHT_THRESHOLD =
            50;

    private static final int INITIAL_SNAKE_LENGTH =
            2;

    private static final double DEFAULT_CELL_SIZE =
            20.0;

    private static final double LARGE_BOARD_CELL_SIZE =
            10.0;

    private final GameConfig config;

    // R17 - More descriptive internal field naming.
    private final double cellSize;

    // R17 - Distinguish collected coins from score points.
    private int collectedCoinCount;

    private int requiredCoinCount;

    private int totalScorePoints;

    public Game(
            int width,
            int height,
            boolean powerUp,
            char difficulty) {

        this(
                new GameConfig(
                        width,
                        height,
                        powerUp,
                        difficulty
                )
        );
    }

    public Game(GameConfig config) {

        this.config = Objects.requireNonNull(
                config,
                "Game configuration must not be null"
        );

        cellSize =
                config.getHeight()
                        > LARGE_BOARD_HEIGHT_THRESHOLD
                        ? LARGE_BOARD_CELL_SIZE
                        : DEFAULT_CELL_SIZE;

        requiredCoinCount =
                calculateInitialRequiredCoinCount();
    }

    public GameConfig getConfig() {

        return config;
    }

    // R17 - Descriptive calculation-method naming.
    private int calculateInitialRequiredCoinCount() {

        return config.getWidth()
                * config.getHeight()
                - INITIAL_SNAKE_LENGTH;
    }

    public boolean gameWon() {

        return collectedCoinCount
                >= requiredCoinCount;
    }

    public void incScore() {

        collectedCoinCount++;
    }

    public void decMaxScore(int obstacleCount) {

        requiredCoinCount =
                calculateInitialRequiredCoinCount()
                        - obstacleCount;
    }

    public int getWidth() {

        return config.getWidth();
    }

    public int getHeight() {

        return config.getHeight();
    }

    public void resetScore() {

        collectedCoinCount = 0;

        totalScorePoints = 0;

        requiredCoinCount =
                calculateInitialRequiredCoinCount();
    }

    public Color getColor() {

        return BOARD_COLOR;
    }

    // Preserve existing rendering interface.
    public double getMultiplier() {

        return cellSize;
    }

    public void addPoints(int points) {

        totalScorePoints += points;
    }

    public int getScorePoints() {

        return totalScorePoints;
    }

    public boolean isPowerUp() {

        return config.isPowerUp();
    }

    public double getSpeed() {

        return config
                .getDifficultyProfile()
                .getSpeed();
    }

    public boolean isNoBorder() {

        return config
                .getDifficultyProfile()
                .isNoBorder();
    }
}