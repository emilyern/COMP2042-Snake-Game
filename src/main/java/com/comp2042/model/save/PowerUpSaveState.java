package com.comp2042.model.save;

import com.comp2042.model.powerup.PowerUpType;

import java.util.Objects;

/**
 * F11 - Immutable state of an active timed power-up.
 *
 * <p>Remaining duration is stored rather than an absolute
 * clock timestamp, so effects do not expire while the
 * application is closed.</p>
 *
 * <p>The remaining duration is represented in nanoseconds
 * to preserve timing precision during saving and restoration.</p>
 *
 * @param type the active power-up type
 * @param remainingNanos the positive remaining duration
 *                       in nanoseconds
 * @see PowerUpType
 * @see GameSnapshot
 * @see com.comp2042.model.powerup.PowerUpStateRestorer
 */
public record PowerUpSaveState(

        PowerUpType type,

        long remainingNanos) {

    /**
     * Creates a saved timed power-up state.
     *
     * <p>Only positive remaining durations are accepted.
     * The configured maximum duration is checked separately
     * during saved-state restoration.</p>
     *
     * @param type the active power-up type
     * @param remainingNanos the remaining duration in nanoseconds
     * @throws NullPointerException if the type is null
     * @throws IllegalArgumentException if the remaining duration
     *         is zero or negative
     */
    public PowerUpSaveState {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        if (remainingNanos <= 0L) {

            throw new IllegalArgumentException(
                    "Remaining power-up duration must be positive"
            );
        }
    }

    /**
     * Converts the saved remaining duration into seconds.
     *
     * @return the remaining duration, including fractional seconds
     */
    public double remainingSeconds() {

        return remainingNanos / 1_000_000_000.0;
    }
}