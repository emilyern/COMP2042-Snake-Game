
package com.comp2042.model;

import javafx.scene.paint.Color;

import java.util.Objects;

public class Game {

    private static final Color BOARD_COLOR =
            Color.web("feffe4");

    private static final int LARGE_BOARD_HEIGHT_THRESHOLD = 50;

    private static final double DEFAULT_CELL_SIZE = 20.0;

    private static final double LARGE_BOARD_CELL_SIZE = 10.0;

    private static final int INITIAL_SNAKE_LENGTH = 2;

    // B22/R08 - Immutable game-session configuration.
    private final GameConfig config;

    private final double multiplier;

    private int score;

    private int maxScore;

    private int scorePoints;

    // Preserve the original constructor.
    public Game(
            int x,
            int y,
            boolean powerUp,
            char difficulty) {

        this(
                new GameConfig(
                        x,
                        y,
                        powerUp,
                        difficulty
                )
        );
    }

    // Configuration-based game initialisation.
    public Game(GameConfig config) {

        this.config = Objects.requireNonNull(
                config,
                "Game configuration must not be null"
        );

        // B22 - Preserve the original cell-size calculation.
        multiplier = config.getHeight()
                > LARGE_BOARD_HEIGHT_THRESHOLD
                ? LARGE_BOARD_CELL_SIZE
                : DEFAULT_CELL_SIZE;

        maxScore = calculateInitialMaxScore();
    }

    public GameConfig getConfig() {

        return config;
    }

    // B22 - Centralised maximum-score calculation.
    private int calculateInitialMaxScore() {

        return config.getWidth()
                * config.getHeight()
                - INITIAL_SNAKE_LENGTH;
    }

    // B04 - Preserve win-threshold correction.
    public boolean gameWon() {

        return score >= maxScore;
    }

    public void incScore() {

        score++;
    }

    // B04 - Recalculate maximum score based on
    // the total number of obstacles.
    public void decMaxScore(int num) {

        maxScore = calculateInitialMaxScore() - num;
    }

    public int getWidth() {

        return config.getWidth();
    }

    public int getHeight() {

        return config.getHeight();
    }

    // B05 - Restore the initial maximum score during reset.
    public void resetScore() {

        score = 0;

        scorePoints = 0;

        maxScore = calculateInitialMaxScore();
    }

    public Color getColor() {

        return BOARD_COLOR;
    }

    public double getMultiplier() {

        return multiplier;
    }

    public void addPoints(int n) {

        scorePoints += n;
    }

    public int getScorePoints() {

        return scorePoints;
    }

    public boolean isPowerUp() {

        return config.isPowerUp();
    }

    // R08 - Delegate movement speed to Difficulty.
    public double getSpeed() {

        return config.getDifficultyProfile()
                .getSpeed();
    }

    // R08 - Delegate border behaviour to Difficulty.
    public boolean isNoBorder() {

        return config.getDifficultyProfile()
                .isNoBorder();
    }
}
