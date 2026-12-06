package com.comp2042.model.save;

import com.comp2042.model.GridPoint;
import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * F11 - Immutable memento representing unfinished gameplay.
 *
 * <p>Contains no JavaFX components, running timers,
 * audio players or mutable gameplay objects.</p>
 *
 * <p>The snapshot captures the game configuration, snake,
 * current coin, obstacles, score, objective progress,
 * effective movement rate and active timed power-ups.</p>
 *
 * <p>Construction validates the saved gameplay data
 * and creates defensive copies of its collections.
 * Additional restoration-specific constraints are
 * checked by the relevant restoration components.</p>
 *
 * @param configuration the original gameplay configuration
 * @param snake the saved snake body and movement state
 * @param coin the current coin position and type
 * @param obstacles the occupied obstacle positions
 * @param score the accumulated score points
 * @param coinsCollected the number of collected coins
 * @param coinTarget the effective coin collection target
 * @param movementRate the effective movement rate
 * @param activePowerUps the currently active timed effects
 * @param shieldRecoveryNanos the remaining Shield recovery
 *                           duration in nanoseconds
 * @see SnakeSnapshot
 * @see CoinSnapshot
 * @see GameConfigurationSnapshot
 * @see PowerUpSaveState
 * @see SavedGame
 */
public record GameSnapshot(

        GameConfigurationSnapshot configuration,

        SnakeSnapshot snake,

        CoinSnapshot coin,

        List<GridPoint> obstacles,

        int score,

        int coinsCollected,

        int coinTarget,

        double movementRate,

        List<PowerUpSaveState> activePowerUps,

        long shieldRecoveryNanos) {

    /**
     * Creates and validates an immutable gameplay snapshot.
     *
     * <p>The snapshot must represent an unfinished game.
     * Board positions must be valid and occupied cells
     * must not overlap. Active effects must also be
     * compatible with the saved power-up configuration.</p>
     *
     * @param configuration the saved gameplay configuration
     * @param snake the saved snake state
     * @param coin the saved coin state
     * @param obstacles the saved obstacle positions
     * @param score the accumulated score
     * @param coinsCollected the collected coin count
     * @param coinTarget the effective coin objective
     * @param movementRate the effective movement rate
     * @param activePowerUps the saved active effects
     * @param shieldRecoveryNanos the remaining Shield recovery time
     * @throws NullPointerException if required objects or
     *         collection elements are null
     * @throws IllegalArgumentException if the score, objective,
     *         movement rate, board positions or power-up
     *         state are invalid
     */
    public GameSnapshot {

        Objects.requireNonNull(
                configuration,
                "Game configuration must not be null"
        );

        Objects.requireNonNull(
                snake,
                "Snake snapshot must not be null"
        );

        Objects.requireNonNull(
                coin,
                "Coin snapshot must not be null"
        );

        Objects.requireNonNull(
                obstacles,
                "Obstacles must not be null"
        );

        Objects.requireNonNull(
                activePowerUps,
                "Active power-ups must not be null"
        );

        obstacles = List.copyOf(obstacles);

        activePowerUps = List.copyOf(activePowerUps);

        validateScore(
                score,
                coinsCollected,
                coinTarget
        );

        validateMovementRate(movementRate);

        validateBoard(
                configuration,
                snake,
                coin,
                obstacles
        );

        validatePowerUps(
                configuration,
                coin,
                activePowerUps,
                shieldRecoveryNanos
        );
    }

    // =====================================================
    // Score and objective validation
    // =====================================================

    /**
     * Validates the saved scoring and objective state.
     *
     * <p>Scores and collected coin counts must not be
     * negative. The target must be positive, and the
     * collected coin count must remain below the target
     * because completed games cannot be saved.</p>
     *
     * @param score the accumulated score points
     * @param coinsCollected the number of collected coins
     * @param coinTarget the effective coin target
     * @throws IllegalArgumentException if the scoring state
     *         is invalid or the game is already completed
     */
    private static void validateScore(
            int score,
            int coinsCollected,
            int coinTarget) {

        if (score < 0) {

            throw new IllegalArgumentException(
                    "Score must not be negative"
            );
        }

        if (coinsCollected < 0) {

            throw new IllegalArgumentException(
                    "Collected coin count must not be negative"
            );
        }

        if (coinTarget <= 0) {

            throw new IllegalArgumentException(
                    "Coin target must be positive"
            );
        }

        if (coinsCollected >= coinTarget) {

            throw new IllegalArgumentException(
                    "Completed games cannot be saved"
            );
        }
    }

    // =====================================================
    // Movement rate validation
    // =====================================================

    /**
     * Validates the saved effective movement rate.
     *
     * <p>The rate must be finite and positive.
     * Consistency with active speed effects is checked
     * separately during power-up restoration.</p>
     *
     * @param movementRate the saved effective movement rate
     * @throws IllegalArgumentException if the rate is
     *         non-finite, zero or negative
     */
    private static void validateMovementRate(
            double movementRate) {

        if (!Double.isFinite(movementRate)
                || movementRate <= 0.0) {

            throw new IllegalArgumentException(
                    "Movement rate must be finite and positive"
            );
        }
    }

    // =====================================================
    // Board validation
    // =====================================================

    /**
     * Validates the spatial consistency of the saved board.
     *
     * <p>All snake, obstacle and coin positions must lie
     * inside the configured board boundaries.</p>
     *
     * <p>A set of occupied positions is used to detect
     * overlapping obstacles and coins. Duplicate snake
     * positions are already rejected by
     * {@link SnakeSnapshot}.</p>
     *
     * <p>This method does not validate the continuity
     * of adjacent snake segments, which is handled
     * separately during snake restoration.</p>
     *
     * @param configuration the saved board configuration
     * @param snake the saved snake state
     * @param coin the saved coin state
     * @param obstacles the saved obstacle positions
     * @throws IllegalArgumentException if any position
     *         is outside the board or overlaps another
     *         occupied position
     */
    private static void validateBoard(
            GameConfigurationSnapshot configuration,
            SnakeSnapshot snake,
            CoinSnapshot coin,
            List<GridPoint> obstacles) {

        Set<GridPoint> occupiedPositions =
                new HashSet<>();

        // Validate snake positions.

        for (GridPoint position : snake.body()) {

            requireInBounds(
                    configuration,
                    position,
                    "Snake"
            );

            occupiedPositions.add(position);
        }

        // Validate obstacle positions.

        for (GridPoint position : obstacles) {

            requireInBounds(
                    configuration,
                    position,
                    "Obstacle"
            );

            if (!occupiedPositions.add(position)) {

                throw new IllegalArgumentException(
                        "Obstacle overlaps another occupied position: "
                                + position
                );
            }
        }

        // Validate the current coin.

        requireInBounds(
                configuration,
                coin.position(),
                "Coin"
        );

        if (!occupiedPositions.add(coin.position())) {

            throw new IllegalArgumentException(
                    "Coin overlaps the snake or an obstacle"
            );
        }
    }

    /**
     * Requires a saved position to lie within the board.
     *
     * <p>Valid coordinates begin at zero and must be
     * smaller than the corresponding board dimension.</p>
     *
     * @param configuration the saved board configuration
     * @param position the grid position to validate
     * @param description the object description used
     *                    in the validation error
     * @throws IllegalArgumentException if the position
     *         lies outside the board
     */
    private static void requireInBounds(
            GameConfigurationSnapshot configuration,
            GridPoint position,
            String description) {

        if (position.x() < 0
                || position.x() >= configuration.width()
                || position.y() < 0
                || position.y() >= configuration.height()) {

            throw new IllegalArgumentException(
                    description
                            + " position is outside the board: "
                            + position
            );
        }
    }

    // =====================================================
    // Power-up validation
    // =====================================================

    /**
     * Validates the compatibility of saved power-up state.
     *
     * <p>Shield recovery time cannot be negative.
     * Games with power-ups disabled cannot contain active
     * effects, special coins or Shield recovery state.</p>
     *
     * <p>Each timed effect may appear only once.
     * Rainbow and Slow Motion cannot coexist because
     * they modify the same gameplay property.</p>
     *
     * @param configuration the saved gameplay configuration
     * @param coin the current saved coin
     * @param activePowerUps the saved active effects
     * @param shieldRecoveryNanos the remaining recovery time
     * @throws IllegalArgumentException if effects are
     *         duplicated, conflicting or incompatible with
     *         the saved configuration
     */
    private static void validatePowerUps(
            GameConfigurationSnapshot configuration,
            CoinSnapshot coin,
            List<PowerUpSaveState> activePowerUps,
            long shieldRecoveryNanos) {

        if (shieldRecoveryNanos < 0L) {

            throw new IllegalArgumentException(
                    "Shield recovery duration must not be negative"
            );
        }

        if (!configuration.powerUpsEnabled()) {

            if (!activePowerUps.isEmpty()) {

                throw new IllegalArgumentException(
                        "Power-ups are disabled in this game"
                );
            }

            if (coin.type() != CoinType.NORMAL) {

                throw new IllegalArgumentException(
                        "Special coins are disabled in this game"
                );
            }

            if (shieldRecoveryNanos > 0L) {

                throw new IllegalArgumentException(
                        "Shield recovery requires enabled power-ups"
                );
            }
        }

        Set<PowerUpType> types =
                EnumSet.noneOf(PowerUpType.class);

        for (PowerUpSaveState powerUp : activePowerUps) {

            if (!types.add(powerUp.type())) {

                throw new IllegalArgumentException(
                        "Duplicate active power-up: "
                                + powerUp.type()
                );
            }
        }

        // F06 - Rainbow and Slow Motion are
        // mutually exclusive speed effects.

        if (types.contains(PowerUpType.RAINBOW)
                && types.contains(PowerUpType.SLOW_MOTION)) {

            throw new IllegalArgumentException(
                    "Rainbow and Slow Motion cannot coexist"
            );
        }
    }

    // =====================================================
    // Derived gameplay information
    // =====================================================

    /**
     * Calculates the number of additional coins required
     * to reach the saved objective.
     *
     * @return the coin target minus the collected coin count
     */
    public int remainingCoins() {

        return coinTarget - coinsCollected;
    }

    /**
     * Calculates the saved objective completion proportion.
     *
     * <p>Because the snapshot represents unfinished gameplay,
     * the result is non-negative and smaller than one.</p>
     *
     * @return the collected coin count divided by the coin target
     */
    public double objectiveProgress() {

        return (double) coinsCollected / coinTarget;
    }

    /**
     * Returns the total length of the saved snake.
     *
     * @return the number of occupied snake positions
     */
    public int snakeLength() {

        return snake.length();
    }

    /**
     * Determines whether the specified timed effect
     * was active when the game was saved.
     *
     * @param type the power-up type to check
     * @return {@code true} if the effect is present
     * @throws NullPointerException if the type is null
     */
    public boolean hasActivePowerUp(PowerUpType type) {

        Objects.requireNonNull(type);

        return activePowerUps.stream()
                .anyMatch(powerUp -> powerUp.type() == type);
    }

    /**
     * Determines whether the snake was recovering
     * from a protected collision.
     *
     * @return {@code true} if Shield recovery time remains
     */
    public boolean isShieldRecovering() {

        return shieldRecoveryNanos > 0L;
    }

    /**
     * Determines the effective border-wrapping behaviour
     * of the saved gameplay state.
     *
     * <p>Wrapping is enabled when permitted by the original
     * configuration or when the Ghost effect is active.</p>
     *
     * @return {@code true} if border wrapping is enabled
     */
    public boolean isBorderWrappingEnabled() {

        return configuration.noBorder()
                || hasActivePowerUp(PowerUpType.GHOST);
    }
}