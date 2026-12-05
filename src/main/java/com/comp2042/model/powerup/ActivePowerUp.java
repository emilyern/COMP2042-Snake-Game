
package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.Objects;

// F06 - Immutable state of an active timed power-up.

public record ActivePowerUp(
        PowerUpType type,
        Duration remainingDuration) {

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

    public static ActivePowerUp start(
            PowerUpType type) {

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

    public double remainingSeconds() {

        return remainingDuration.toNanos()
                / 1_000_000_000.0;
    }

    // Return countdown progress between 0 and 1.

    public double remainingFraction() {

        return (double) remainingDuration.toNanos()
                / type.getDuration().toNanos();
    }
}
