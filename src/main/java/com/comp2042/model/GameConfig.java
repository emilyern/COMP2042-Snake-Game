package com.comp2042.model;

import com.comp2042.model.level.LevelConfig;

import java.util.Objects;
import java.util.Optional;

/**
 * Represents the immutable configuration of a game session.
 *
 * <p>The configuration encapsulates board dimensions,
 * difficulty, game mode, power-up availability and
 * Adventure-specific settings.</p>
 *
 * <p>Validation is performed during construction to prevent
 * unsupported board dimensions and invalid configuration
 * values from entering the gameplay model.</p>
 *
 * <p>Static factory methods provide convenient configurations
 * for standard games, selected Endless difficulties and
 * individual Adventure levels.</p>
 *
 * @see Game
 * @see Difficulty
 * @see GameMode
 * @see LevelConfig
 */
public final class GameConfig {

    /** Default board width in grid cells. */
    public static final int DEFAULT_WIDTH = 20;

    /** Default board height in grid cells. */
    public static final int DEFAULT_HEIGHT = 20;

    /** Default availability of special coins. */
    public static final boolean DEFAULT_POWER_UP = true;

    /** Default legacy difficulty identification code. */
    public static final char DEFAULT_DIFFICULTY = 'N';

    /** Default type-safe difficulty profile. */
    public static final Difficulty DEFAULT_DIFFICULTY_PROFILE =
            Difficulty.NORMAL;

    /** Default gameplay mode. */
    public static final GameMode DEFAULT_GAME_MODE =
            GameMode.ADVENTURE;

    /** Standard Adventure target used by mode-based constructors. */
    public static final int DEFAULT_ADVENTURE_TARGET = 10;

    /** Minimum board width required for initial snake placement. */
    private static final int MIN_WIDTH = 3;

    /** Minimum supported board height. */
    private static final int MIN_HEIGHT = 1;

    /** Number of cells occupied by the initial snake. */
    private static final int INITIAL_SNAKE_LENGTH = 2;

    /** Board width in grid cells. */
    private final int width;

    /** Board height in grid cells. */
    private final int height;

    /** Whether special coins are enabled. */
    private final boolean powerUp;

    /** Selected difficulty profile. */
    private final Difficulty difficulty;

    /** Selected gameplay mode. */
    private final GameMode gameMode;

    /** Configured Adventure coin collection target. */
    private final int adventureCoinTarget;

    // F07 - Optional Adventure level configuration.

    /** Level-specific settings, or null for a standard configuration. */
    private final LevelConfig levelConfig;

    /**
     * Creates a configuration using a legacy difficulty code.
     *
     * <p>The character is converted into a type-safe
     * {@link Difficulty} value.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param powerUp whether special coins are enabled
     * @param difficulty the legacy difficulty code
     * @throws IllegalArgumentException if the board dimensions
     *         or difficulty code are invalid
     */
    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            char difficulty) {

        this(width, height, powerUp,
                Difficulty.fromCode(difficulty));
    }

    /**
     * Creates a configuration using the specified difficulty
     * and default game mode.
     *
     * <p>The Adventure target defaults to the board area
     * minus the initial snake length.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param powerUp whether special coins are enabled
     * @param difficulty the selected difficulty profile
     * @throws IllegalArgumentException if the dimensions are invalid
     * @throws NullPointerException if the difficulty is null
     */
    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty) {

        this(width, height, powerUp, difficulty,
                DEFAULT_GAME_MODE, null, null);
    }

    /**
     * Creates a configuration for an explicitly selected
     * game mode and difficulty.
     *
     * <p>The standard Adventure target is used where
     * applicable.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param powerUp whether special coins are enabled
     * @param difficulty the selected difficulty profile
     * @param gameMode the selected game mode
     * @throws IllegalArgumentException if the dimensions are invalid
     * @throws NullPointerException if the difficulty or mode is null
     */
    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty,
            GameMode gameMode) {

        this(width, height, powerUp, difficulty,
                gameMode, DEFAULT_ADVENTURE_TARGET, null);
    }

    /**
     * Creates a configuration with an explicitly specified
     * Adventure coin target.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param powerUp whether special coins are enabled
     * @param difficulty the selected difficulty profile
     * @param gameMode the selected game mode
     * @param adventureCoinTarget the positive Adventure coin target
     * @throws IllegalArgumentException if the dimensions are
     *         invalid or the coin target is not positive
     * @throws NullPointerException if the difficulty or mode is null
     */
    public GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty,
            GameMode gameMode,
            int adventureCoinTarget) {

        this(width, height, powerUp, difficulty,
                gameMode, adventureCoinTarget, null);
    }

    /**
     * Initialises and validates all configuration properties.
     *
     * <p>All public constructors and factory methods
     * delegate to this constructor, providing a single
     * location for configuration validation.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param powerUp whether special coins are enabled
     * @param difficulty the selected difficulty profile
     * @param gameMode the selected gameplay mode
     * @param adventureCoinTarget the configured coin target,
     *                            or null to derive it from board capacity
     * @param levelConfig the optional level-specific configuration
     * @throws IllegalArgumentException if the dimensions or
     *         supplied coin target are invalid
     * @throws NullPointerException if the difficulty or mode is null
     */
    private GameConfig(
            int width,
            int height,
            boolean powerUp,
            Difficulty difficulty,
            GameMode gameMode,
            Integer adventureCoinTarget,
            LevelConfig levelConfig) {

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

        this.levelConfig = levelConfig;
    }

    /**
     * Validates the supported board dimensions.
     *
     * <p>The board must be at least three cells wide and
     * one cell high. Its total area must fit within the
     * integer range used by the scoring model.</p>
     *
     * @param width the proposed board width
     * @param height the proposed board height
     * @throws IllegalArgumentException if either dimension
     *         is below its minimum or the board area exceeds
     *         {@link Integer#MAX_VALUE}
     */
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

    /**
     * Creates a standard configuration using the default
     * dimensions, power-up setting and difficulty.
     *
     * @return a new default game configuration
     */
    public static GameConfig defaults() {

        return new GameConfig(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                DEFAULT_POWER_UP,
                DEFAULT_DIFFICULTY_PROFILE
        );
    }

    /**
     * Creates a standard configuration for the selected mode.
     *
     * @param gameMode the requested gameplay mode
     * @return a new configuration for the selected mode
     * @throws NullPointerException if the game mode is null
     */
    public static GameConfig forMode(GameMode gameMode) {

        return new GameConfig(
                DEFAULT_WIDTH,
                DEFAULT_HEIGHT,
                DEFAULT_POWER_UP,
                DEFAULT_DIFFICULTY_PROFILE,
                gameMode
        );
    }

    /**
     * Creates an Endless configuration for the selected
     * difficulty profile.
     *
     * @param difficulty the requested Endless difficulty
     * @return a new Endless game configuration
     * @throws NullPointerException if the difficulty is null
     */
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

    // F07 - Create a configuration for a specific Adventure level.

    /**
     * Creates a configuration for a specific Adventure level.
     *
     * <p>The level determines the board dimensions,
     * coin objective, movement rate, border behaviour
     * and initial obstacle configuration.</p>
     *
     * @param levelConfig the configuration of the requested level
     * @return a new level-specific Adventure configuration
     * @throws NullPointerException if the level configuration is null
     */
    public static GameConfig forAdventureLevel(
            LevelConfig levelConfig) {

        Objects.requireNonNull(
                levelConfig,
                "Level configuration must not be null"
        );

        return new GameConfig(
                LevelConfig.BOARD_WIDTH,
                LevelConfig.BOARD_HEIGHT,
                DEFAULT_POWER_UP,
                DEFAULT_DIFFICULTY_PROFILE,
                GameMode.ADVENTURE,
                levelConfig.coinTarget(),
                levelConfig
        );
    }

    /**
     * Returns the configured board width.
     *
     * @return the number of horizontal grid cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the configured board height.
     *
     * @return the number of vertical grid cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Determines whether special coins are enabled.
     *
     * @return {@code true} if power-up coins are enabled
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the legacy character representation of
     * the selected difficulty.
     *
     * @return the difficulty identification code
     */
    public char getDifficulty() {
        return difficulty.getCode();
    }

    /**
     * Returns the type-safe difficulty profile.
     *
     * @return the selected difficulty
     */
    public Difficulty getDifficultyProfile() {
        return difficulty;
    }

    /**
     * Returns the selected gameplay mode.
     *
     * @return the configured game mode
     */
    public GameMode getGameMode() {
        return gameMode;
    }

    /**
     * Returns the configured Adventure coin objective.
     *
     * <p>This is the original configured target, before
     * any reduction caused by available board capacity.</p>
     *
     * @return the configured coin target
     */
    public int getAdventureCoinTarget() {
        return adventureCoinTarget;
    }

    /**
     * Returns the level-specific configuration if present.
     *
     * @return an optional containing the Adventure level
     *         configuration, or an empty optional for
     *         standard configurations
     */
    public Optional<LevelConfig> getLevelConfig() {

        return Optional.ofNullable(levelConfig);
    }

    /**
     * Returns the base movement rate for the session.
     *
     * <p>Level-specific settings take priority over
     * the standard difficulty profile.</p>
     *
     * @return the configured base movement rate
     */
    public double getMovementRate() {

        return levelConfig == null
                ? difficulty.getSpeed()
                : levelConfig.movementRate();
    }

    /**
     * Determines whether border wrapping is enabled by
     * the base session configuration.
     *
     * <p>Level-specific border rules take priority over
     * the selected difficulty profile.</p>
     *
     * @return {@code true} if border wrapping is enabled
     */
    public boolean isBorderWrapping() {

        return levelConfig == null
                ? difficulty.isNoBorder()
                : levelConfig.borderWrapping();
    }

    /**
     * Returns the number of obstacles required when
     * initialising the session.
     *
     * @return the level-specific obstacle count,
     *         or zero if no level is configured
     */
    public int getInitialObstacleCount() {

        return levelConfig == null
                ? 0
                : levelConfig.initialObstacles();
    }
}