
package com.comp2042.model;

import javafx.scene.paint.Color;

import java.util.Objects;

public class Game {

    // B22 - Replace magic numbers with named constants.
    private static final Color BOARD_COLOR =
            Color.web("feffe4");

    private static final double EASY_SPEED = 8.5;

    private static final double NORMAL_SPEED = 8.5;

    private static final double HARD_SPEED = 13.0;

    private static final int LARGE_BOARD_HEIGHT_THRESHOLD = 50;

    private static final double DEFAULT_CELL_SIZE = 20.0;

    private static final double LARGE_BOARD_CELL_SIZE = 10.0;

    private static final int INITIAL_SNAKE_LENGTH = 2;

    // B22 - Single source of game-session configuration.
    private final GameConfig config;

    private final double multiplier;

    private final double speed;

    private final boolean noBorder;

    private int score;

    private int maxScore;

    private int scorePoints;

    // B22 - Preserve backward compatibility.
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

    // B22 - Configuration-based game initialisation.
    public Game(GameConfig config) {

        this.config = Objects.requireNonNull(
                config,
                "Game configuration must not be null"
        );

        char difficulty = config.getDifficulty();

        // B22 - Use descriptive speed constants.
        switch (difficulty) {

            case 'E':

                speed = EASY_SPEED;

                noBorder = true;

                break;

            case 'N':

                speed = NORMAL_SPEED;

                noBorder = false;

                break;

            case 'H':

                speed = HARD_SPEED;

                noBorder = false;

                break;

            default:

                throw new IllegalArgumentException(
                        "Invalid difficulty: "
                                + difficulty
                                + ". Expected E, N or H."
                );
        }

        // B22 - Centralise cell-size calculation.
        multiplier = config.getHeight()
                > LARGE_BOARD_HEIGHT_THRESHOLD
                ? LARGE_BOARD_CELL_SIZE
                : DEFAULT_CELL_SIZE;

        maxScore = calculateInitialMaxScore();
    }

    public GameConfig getConfig() {

        return config;
    }

    // B22 - Centralise initial maximum-score calculation.
    private int calculateInitialMaxScore() {

        return config.getWidth()
                * config.getHeight()
                - INITIAL_SNAKE_LENGTH;
    }

    // B04 - Correct win-threshold comparison.
    public boolean gameWon() {

        return score >= maxScore;
    }

    public void incScore() {

        score++;
    }

    // B04 - Recalculate maximum score using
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

    // B05 - Restore maximum score when restarting.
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

    public double getSpeed() {

        return speed;
    }

    public boolean isNoBorder() {

        return noBorder;
    }
}
