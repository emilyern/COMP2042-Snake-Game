package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.Objects;

// F06 - Immutable state of an active timed power-up.

/**
 * Represents the immutable state of an active timed power-up.
 *
 * <p>An active effect contains its type and positive remaining
 * duration. Remaining time cannot exceed the type's full
 * configured activation duration.</p>
 *
 * <p>Countdown updates create replacement records rather than
 * modifying existing instances. This allows active effects
 * to be safely included in immutable presentation snapshots.</p>
 *
 * @param type the active power-up type
 * @param remainingDuration the remaining activation duration
 * @see PowerUpType
 * @see PowerUpManager
 * @see PowerUpSnapshot
 */
public record ActivePowerUp(
        PowerUpType type,
        Duration remainingDuration) {

    /**
     * Validates the state of a newly created active effect.
     *
     * @throws NullPointerException if the type or remaining duration is null
     * @throws IllegalArgumentException if the remaining duration
     *         is non-positive or exceeds the configured duration
     */
    public ActivePowerUp {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        Objects.requireNonNull(
                remainingDuration,
                "Remaining duration must not be null"
        );

        if (remainingDuration.isZero()
                || remainingDuration.isNegative()) {

            throw new IllegalArgumentException(
                    "Remaining duration must be positive"
            );
        }

        if (remainingDuration.compareTo(
                type.getDuration()) > 0) {

            throw new IllegalArgumentException(
                    "Remaining duration cannot exceed "
                            + "the configured duration"
            );
        }
    }

    // Create a newly activated effect with full duration.

    /**
     * Creates a newly activated effect at its full duration.
     *
     * @param type the power-up type to activate
     * @return a new active effect with its configured duration
     * @throws NullPointerException if the type is null
     */
    public static ActivePowerUp start(PowerUpType type) {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        return new ActivePowerUp(
                type,
                type.getDuration()
        );
    }

    // Return remaining time as seconds,
    // including fractional seconds.

    /**
     * Converts the remaining duration into seconds.
     *
     * @return the remaining time, including fractional seconds
     */
    public double remainingSeconds() {

        return remainingDuration.toNanos()
                / 1_000_000_000.0;
    }

    // Return countdown progress between 0 and 1.

    /**
     * Calculates the fraction of the full duration remaining.
     *
     * <p>A newly activated effect returns one. Active effects
     * have a positive remaining fraction; expired effects
     * are removed by the power-up manager.</p>
     *
     * @return the remaining duration as a fraction of the full duration
     */
    public double remainingFraction() {

        return (double) remainingDuration.toNanos()
                / type.getDuration().toNanos();
    }
}