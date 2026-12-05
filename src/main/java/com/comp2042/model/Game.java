package com.comp2042.model;

import com.comp2042.model.mode.GameModeRules;
import com.comp2042.model.mode.GameModeRulesFactory;

import javafx.scene.paint.Color;

import java.util.Objects;

public class Game {

    private static final Color BOARD_COLOR =
            Color.web("feffe4");

    private static final int LARGE_BOARD_HEIGHT_THRESHOLD = 50;

    private static final int INITIAL_SNAKE_LENGTH = 2;

    private static final double DEFAULT_CELL_SIZE = 20.0;

    private static final double LARGE_BOARD_CELL_SIZE = 10.0;

    private final GameConfig config;

    private final double cellSize;

    // F15 - Mode-specific gameplay strategy.
    private final GameModeRules gameModeRules;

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
                config.getHeight() > LARGE_BOARD_HEIGHT_THRESHOLD
                        ? LARGE_BOARD_CELL_SIZE
                        : DEFAULT_CELL_SIZE;

        requiredCoinCount =
                calculateInitialRequiredCoinCount();

        // F15 - Select the appropriate strategy.
        gameModeRules =
                GameModeRulesFactory.create(config);
    }

    public GameConfig getConfig() {

        return config;
    }

    public GameMode getGameMode() {

        return config.getGameMode();
    }

    private int calculateInitialRequiredCoinCount() {

        return config.getWidth()
                * config.getHeight()
                - INITIAL_SNAKE_LENGTH;
    }

    // F15 - Delegate completion to the selected strategy.
    public boolean gameWon() {

        return gameModeRules.isCompleted(
                collectedCoinCount,
                requiredCoinCount
        );
    }

    public void incScore() {

        collectedCoinCount++;
    }

    public int getCollectedCoinCount() {

        return collectedCoinCount;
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