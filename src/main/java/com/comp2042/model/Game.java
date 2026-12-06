package com.comp2042.model;

import com.comp2042.model.mode.GameModeRules;
import com.comp2042.model.mode.GameModeRulesFactory;
import com.comp2042.model.save.GameSnapshot;

import javafx.scene.paint.Color;

import java.util.Objects;

/**
 * Maintains the configuration, scoring and completion state
 * of a game session.
 *
 * <p>This class separates the number of collected coins from
 * the total score points, allowing different coin types to
 * award different scores without affecting snake growth
 * or objective progress.</p>
 *
 * <p>Game completion is delegated to {@link GameModeRules}
 * using the Strategy pattern. The appropriate rules are
 * selected through {@link GameModeRulesFactory}, allowing
 * Adventure and Endless gameplay to use different
 * completion conditions.</p>
 *
 * @see GameConfig
 * @see GameMode
 * @see GameModeRules
 * @see GameSnapshot
 */
public class Game {

    /** Default background colour of the gameplay board. */
    private static final Color BOARD_COLOR =
            Color.web("feffe4");

    /** Board height above which smaller cells are used. */
    private static final int LARGE_BOARD_HEIGHT_THRESHOLD = 50;

    /** Number of occupied cells when the snake is created. */
    private static final int INITIAL_SNAKE_LENGTH = 2;

    /** Default graphical size of a board cell in pixels. */
    private static final double DEFAULT_CELL_SIZE = 20.0;

    /** Graphical cell size used for larger boards. */
    private static final double LARGE_BOARD_CELL_SIZE = 10.0;

    /** Immutable configuration of the current session. */
    private final GameConfig config;

    /** Graphical size of each board cell. */
    private final double cellSize;

    /** Completion strategy associated with the selected game mode. */
    private final GameModeRules gameModeRules;

    /** Number of coins collected during the current session. */
    private int collectedCoinCount;

    /** Maximum collectible coin count based on board capacity. */
    private int requiredCoinCount;

    /** Total points awarded during the current session. */
    private int totalScorePoints;

    /**
     * Creates a game using the legacy character-based
     * difficulty configuration.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param powerUp whether special coins are enabled
     * @param difficulty the legacy difficulty code
     * @throws IllegalArgumentException if the dimensions
     *         or difficulty code are invalid
     */
    public Game(
            int width,
            int height,
            boolean powerUp,
            char difficulty) {

        this(new GameConfig(
                width, height, powerUp, difficulty
        ));
    }

    /**
     * Creates a game using an immutable configuration.
     *
     * <p>Initialises the graphical cell size, available
     * board capacity and appropriate game mode strategy.</p>
     *
     * @param config the configuration of the game session
     * @throws NullPointerException if the configuration is null
     */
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

    /**
     * Returns the immutable session configuration.
     *
     * @return the current game configuration
     */
    public GameConfig getConfig() {
        return config;
    }

    /**
     * Returns the mode selected for this session.
     *
     * @return the current game mode
     */
    public GameMode getGameMode() {
        return config.getGameMode();
    }

    /**
     * Calculates the maximum collectible coin count
     * before accounting for obstacles.
     *
     * <p>The initial snake occupies two board cells,
     * which are excluded from the available capacity.</p>
     *
     * @return the board area minus the initial snake length
     */
    private int calculateInitialRequiredCoinCount() {

        return config.getWidth()
                * config.getHeight()
                - INITIAL_SNAKE_LENGTH;
    }

    /**
     * Determines whether the current game has satisfied
     * its completion conditions.
     *
     * <p>The decision is delegated to the selected game
     * mode strategy rather than being hardcoded in this
     * class.</p>
     *
     * @return {@code true} if the game is completed;
     *         otherwise {@code false}
     */
    public boolean gameWon() {

        return gameModeRules.isCompleted(
                collectedCoinCount,
                requiredCoinCount
        );
    }

    /**
     * Returns the effective winning target used when
     * creating or validating a saved game.
     *
     * <p>Adventure Mode uses its effective objective,
     * while Endless Mode uses the remaining board
     * capacity.</p>
     *
     * @return the effective coin target for the current mode
     */
    public int getSaveCoinTarget() {
        return getGameMode() == GameMode.ADVENTURE ? getObjectiveTarget() : requiredCoinCount;
    }

    /**
     * Restores the score and board capacity from a saved
     * game snapshot.
     *
     * <p>The saved target is checked against the capacity
     * calculated from the current configuration and saved
     * obstacles. Completed sessions are rejected.</p>
     *
     * <p>Score values are restored directly without replaying
     * coin collection events or triggering power-up effects.</p>
     *
     * @param snapshot the saved gameplay state
     * @throws IllegalArgumentException if the saved objective
     *         does not match the board capacity or the target
     *         has already been reached
     * @throws NullPointerException if the snapshot is null
     */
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

    /**
     * Increments the collected coin counter.
     *
     * <p>This method does not award score points.
     * Points are maintained separately through
     * {@link #addPoints(int)}.</p>
     */
    public void incScore() {
        collectedCoinCount++;
    }

    /**
     * Returns the number of collected coins.
     *
     * @return the current collected coin count
     */
    public int getCollectedCoinCount() {
        return collectedCoinCount;
    }

    // F07 - Current effective Adventure objective.

    /**
     * Returns the effective Adventure coin objective.
     *
     * <p>The objective is limited by the available board
     * capacity so that obstacle placement cannot leave
     * the player with an unattainable coin target.</p>
     *
     * @return the smaller of the configured Adventure target
     *         and the available board capacity
     */
    public int getObjectiveTarget() {

        return Math.min(
                config.getAdventureCoinTarget(),
                requiredCoinCount
        );
    }

    // F07 - Progress between 0.0 and 1.0.

    /**
     * Calculates the proportion of the Adventure objective
     * that has been completed.
     *
     * <p>The result is capped at one. A non-positive
     * effective target is treated as fully completed.</p>
     *
     * @return the current objective progress, where
     *         {@code 1.0} represents full completion
     */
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

    /**
     * Recalculates the collectible coin capacity using
     * the current total obstacle count.
     *
     * <p>This operation recalculates capacity from the
     * original board area rather than repeatedly subtracting
     * obstacles from the previously calculated capacity.</p>
     *
     * @param obstacleCount the total number of obstacles
     *                      currently occupying the board
     */
    public void decMaxScore(int obstacleCount) {

        requiredCoinCount =
                calculateInitialRequiredCoinCount()
                        - obstacleCount;
    }

    /**
     * Returns the board width.
     *
     * @return the number of horizontal grid cells
     */
    public int getWidth() {
        return config.getWidth();
    }

    /**
     * Returns the board height.
     *
     * @return the number of vertical grid cells
     */
    public int getHeight() {
        return config.getHeight();
    }

    /**
     * Resets the collected coins, total points and board
     * capacity to their initial session values.
     *
     * <p>The existing game configuration and game mode
     * strategy are retained.</p>
     */
    public void resetScore() {

        collectedCoinCount = 0;
        totalScorePoints = 0;

        requiredCoinCount =
                calculateInitialRequiredCoinCount()
                        - config.getInitialObstacleCount();
    }

    /**
     * Returns the configured board background colour.
     *
     * @return the colour used when rendering the board
     */
    public Color getColor() {
        return BOARD_COLOR;
    }

    /**
     * Returns the graphical size of each board cell.
     *
     * @return the base cell size in pixels
     */
    public double getMultiplier() {
        return cellSize;
    }

    /**
     * Adds the specified value to the total score.
     *
     * <p>The collected coin count is not modified by this
     * method.</p>
     *
     * @param points the score value to add
     */
    public void addPoints(int points) {
        totalScorePoints += points;
    }

    /**
     * Returns the total accumulated score.
     *
     * @return the current score points
     */
    public int getScorePoints() {
        return totalScorePoints;
    }

    /**
     * Determines whether special coins are enabled
     * in the current session.
     *
     * @return {@code true} if power-up coins are enabled;
     *         otherwise {@code false}
     */
    public boolean isPowerUp() {
        return config.isPowerUp();
    }

    // F07 - Apply level-specific movement rates.

    /**
     * Returns the configured base movement rate.
     *
     * <p>Temporary speed modifications caused by power-ups
     * are managed separately from this base configuration.</p>
     *
     * @return the configured movement rate
     */
    public double getSpeed() {
        return config.getMovementRate();
    }

    // F07 - Apply level-specific boundary behaviour.

    /**
     * Determines whether border wrapping is enabled
     * by the base game configuration.
     *
     * @return {@code true} if the snake may wrap around
     *         board boundaries by default
     */
    public boolean isNoBorder() {
        return config.isBorderWrapping();
    }
}