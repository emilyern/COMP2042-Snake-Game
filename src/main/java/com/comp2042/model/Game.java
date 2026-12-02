
package com.comp2042.model;

import javafx.scene.paint.Color;

public class Game {

    private Color color = Color.web("feffe4");

    private int width;

    private int height;

    private int score;

    private int maxScore;

    private double multiplier;

    private int scorePoints;

    private double speed;

    private boolean powerUp;

    private boolean noBorder;

    // B22 - Store the immutable game configuration.
    private final GameConfig config;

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

        this.config = config;

        char difficulty = config.getDifficulty();

        // B11 - Validate supported difficulty values.
        switch (difficulty) {

            case 'E':

                speed = 8.5;

                noBorder = true;

                break;

            case 'N':

                speed = 8.5;

                noBorder = false;

                break;

            case 'H':

                speed = 13.0;

                noBorder = false;

                break;

            default:

                throw new IllegalArgumentException(
                        "Invalid difficulty: "
                                + difficulty
                                + ". Expected E, N or H."
                );
        }

        this.powerUp = config.isPowerUp();

        width = config.getWidth();

        height = config.getHeight();

        maxScore = width * height - 2;

        if (height > 50) {

            multiplier = 10;

        } else {

            multiplier = 20;
        }
    }

    // B22 - Expose immutable session configuration.
    public GameConfig getConfig() {

        return config;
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

        this.maxScore = width * height - 2 - num;
    }

    public int getWidth() {

        return width;
    }

    public int getHeight() {

        return height;
    }

    // B05 - Restore the original maximum score
    // when restarting the game.
    public void resetScore() {

        score = 0;

        scorePoints = 0;

        maxScore = width * height - 2;
    }

    public Color getColor() {

        return color;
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

        return powerUp;
    }

    public double getSpeed() {

        return speed;
    }

    public boolean isNoBorder() {

        return noBorder;
    }
}
