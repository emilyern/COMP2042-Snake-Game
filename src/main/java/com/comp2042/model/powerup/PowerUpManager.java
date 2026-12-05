
package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

// F06 - Manage the lifecycle of timed power-ups.

public final class PowerUpManager {

    private final Map<PowerUpType, ActivePowerUp> activeEffects =
            new EnumMap<>(PowerUpType.class);

    // =====================================================
    // Effect activation
    // =====================================================

    public void activate(PowerUpType type) {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        // Remove conflicting effects.
        // For example, Rainbow replaces Slow Motion.

        activeEffects.keySet().removeIf(
                activeType -> activeType.conflictsWith(type)
        );

        // Replace an existing effect of the same type
        // with a newly refreshed full duration.

        activeEffects.put(
                type,
                ActivePowerUp.start(type)
        );
    }

    // =====================================================
    // Effect countdown and expiration
    // =====================================================

    public void advance(Duration elapsed) {

        Objects.requireNonNull(
                elapsed,
                "Elapsed duration must not be null"
        );

        if (elapsed.isNegative()) {

            throw new IllegalArgumentException(
                    "Elapsed duration must not be negative"
            );
        }

        if (elapsed.isZero()
                || activeEffects.isEmpty()) {

            return;
        }

        Iterator<Map.Entry<PowerUpType, ActivePowerUp>>
                iterator =
                activeEffects.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<PowerUpType, ActivePowerUp> entry =
                    iterator.next();

            ActivePowerUp effect =
                    entry.getValue();

            Duration remaining =
                    effect.remainingDuration();

            // Expire the effect when its duration
            // reaches zero or is exceeded.

            if (elapsed.compareTo(remaining) >= 0) {

                iterator.remove();

            } else {

                Duration updatedRemaining =
                        remaining.minus(elapsed);

                entry.setValue(
                        new ActivePowerUp(
                                effect.type(),
                                updatedRemaining
                        )
                );
            }
        }
    }

    // =====================================================
    // Effect queries
    // =====================================================

    public boolean isActive(
            PowerUpType type) {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        return activeEffects.containsKey(type);
    }

    // =====================================================
    // Shield consumption
    // =====================================================

    public boolean consumeShield() {

        // A Shield can protect against one eligible
        // collision before being consumed.

        return activeEffects.remove(
                PowerUpType.SHIELD
        ) != null;
    }

    // =====================================================
    // Lifecycle management
    // =====================================================

    public void clear() {

        activeEffects.clear();
    }

    // =====================================================
    // Immutable effect snapshots
    // =====================================================

    public PowerUpSnapshot snapshot() {

        return new PowerUpSnapshot(
                new ArrayList<>(
                        activeEffects.values()
                )
        );
    }
}
