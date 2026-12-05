
package com.comp2042.model.save;

import com.comp2042.model.powerup.PowerUpType;

import java.util.Objects;

/**
 * F11 - Immutable state of an active timed power-up.
 *
 * Remaining duration is stored rather than an absolute
 * clock timestamp, so effects do not expire while the
 * application is closed.
 */
public record PowerUpSaveState(

        PowerUpType type,

        long remainingNanos) {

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

    public double remainingSeconds() {

        return remainingNanos / 1_000_000_000.0;
    }
}
