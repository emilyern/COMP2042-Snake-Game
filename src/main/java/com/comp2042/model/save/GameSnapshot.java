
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
 * Contains no JavaFX components, running timers,
 * audio players or mutable gameplay objects.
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

    public int remainingCoins() {

        return coinTarget - coinsCollected;
    }

    public double objectiveProgress() {

        return (double) coinsCollected / coinTarget;
    }

    public int snakeLength() {

        return snake.length();
    }

    public boolean hasActivePowerUp(PowerUpType type) {

        Objects.requireNonNull(type);

        return activePowerUps.stream()
                .anyMatch(powerUp -> powerUp.type() == type);
    }

    public boolean isShieldRecovering() {

        return shieldRecoveryNanos > 0L;
    }

    public boolean isBorderWrappingEnabled() {

        return configuration.noBorder()
                || hasActivePowerUp(PowerUpType.GHOST);
    }
}
