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


    public Game(int x, int y, boolean powerUp, char difficulty) {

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
                        "Invalid difficulty: " + difficulty
                                + ". Expected E, N or H."
                );
        }

        this.powerUp = powerUp;

        width = x;
        height = y;

        maxScore = x * y - 2;

        multiplier = height > 50 ? 10 : 20;
    }


    public boolean gameWon() {
        return score >= maxScore;
    }

    public void incScore() {
        score++;
    }

    public void decMaxScore(int num) {
        this.maxScore = width * height - 2 - num;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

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
