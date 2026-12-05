package com.comp2042.model;

import com.comp2042.model.mode.GameModeRules;
import com.comp2042.model.mode.GameModeRulesFactory;
import com.comp2042.model.save.GameSnapshot;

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
    private final GameModeRules gameModeRules;

    private int collectedCoinCount;
    private int requiredCoinCount;
    private int totalScorePoints;

    public Game(
            int width,
            int height,
            boolean powerUp,
            char difficulty) {

        this(new GameConfig(
                width, height, powerUp, difficulty
        ));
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
                calculateInitialRequiredCoinCount()
                        - config.getInitialObstacleCount();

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

    public boolean gameWon() {

        return gameModeRules.isCompleted(
                collectedCoinCount,
                requiredCoinCount
        );
    }

    /** Effective winning target for either mode, including obstacle capacity. */
    public int getSaveCoinTarget() {
        return getGameMode() == GameMode.ADVENTURE ? getObjectiveTarget() : requiredCoinCount;
    }

    /** Restore scores without replaying collection events or power-ups. */
    public void restoreScore(GameSnapshot snapshot) {
        int capacity = calculateInitialRequiredCoinCount() - snapshot.obstacles().size();
        int target = getGameMode() == GameMode.ADVENTURE
                ? Math.min(config.getAdventureCoinTarget(), capacity) : capacity;
        if (snapshot.coinTarget() != target || snapshot.coinsCollected() >= target) {
            throw new IllegalArgumentException("Saved objective does not match board capacity");
        }
        requiredCoinCount = capacity;
        collectedCoinCount = snapshot.coinsCollected();
        totalScorePoints = snapshot.score();
    }

    public void incScore() {
        collectedCoinCount++;
    }

    public int getCollectedCoinCount() {
        return collectedCoinCount;
    }

    // F07 - Current effective Adventure objective.
    public int getObjectiveTarget() {

        return Math.min(
                config.getAdventureCoinTarget(),
                requiredCoinCount
        );
    }

    // F07 - Progress between 0.0 and 1.0.
    public double getObjectiveProgress() {

        int target = getObjectiveTarget();

        if (target <= 0) {
            return 1.0;
        }

        return Math.min(
                1.0,
                (double) collectedCoinCount / target
        );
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
                calculateInitialRequiredCoinCount()
                        - config.getInitialObstacleCount();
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

    // F07 - Apply level-specific movement rates.
    public double getSpeed() {
        return config.getMovementRate();
    }

    // F07 - Apply level-specific boundary behaviour.
    public boolean isNoBorder() {
        return config.isBorderWrapping();
    }
}