package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

// F06 - Manage the lifecycle of timed power-ups.

/**
 * Manages activation, countdown, expiration and consumption
 * of timed power-up effects.
 *
 * <p>Active effects are stored in an {@link EnumMap}, allowing
 * at most one active entry per power-up type. Repeated
 * activation refreshes the duration instead of stacking
 * additional instances of the same effect.</p>
 *
 * <p>Conflicting effects are removed during activation.
 * Compatible effects may remain active simultaneously.</p>
 *
 * <p>The manager does not depend on JavaFX animation or
 * system time. Elapsed time is supplied explicitly by
 * callers, supporting deterministic testing and allowing
 * gameplay timers to freeze while the game is paused.</p>
 *
 * @see PowerUpType
 * @see ActivePowerUp
 * @see PowerUpSnapshot
 * @see TimedPowerUpContext
 */
public final class PowerUpManager {

    /** Active effects indexed by their power-up type. */
    private final Map<PowerUpType, ActivePowerUp> activeEffects =
            new EnumMap<>(PowerUpType.class);

    // =====================================================
    // Effect activation
    // =====================================================

    /**
     * Activates or refreshes the specified power-up.
     *
     * <p>Existing conflicting effects are removed before
     * the requested effect is activated at its full
     * configured duration.</p>
     *
     * <p>If the requested type is already active, its
     * remaining duration is replaced with the full duration.</p>
     *
     * @param type the power-up type to activate
     * @throws NullPointerException if the type is null
     */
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

    /**
     * Advances the countdown of every active effect.
     *
     * <p>Effects whose remaining duration is less than or
     * equal to the supplied elapsed time are removed.
     * Other effects are replaced with immutable records
     * containing their updated remaining durations.</p>
     *
     * <p>A zero elapsed duration or an empty effect
     * collection results in no state changes.</p>
     *
     * <p>The caller is responsible for supplying only
     * the elapsed time that should count towards gameplay.</p>
     *
     * @param elapsed the duration to subtract from each active effect
     * @throws NullPointerException if the elapsed duration is null
     * @throws IllegalArgumentException if the elapsed duration is negative
     */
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

    /**
     * Determines whether the specified power-up is active.
     *
     * @param type the power-up type to check
     * @return {@code true} if the effect is currently active
     * @throws NullPointerException if the type is null
     */
    public boolean isActive(PowerUpType type) {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        return activeEffects.containsKey(type);
    }

    // =====================================================
    // Shield consumption
    // =====================================================

    /**
     * Consumes the currently active Shield effect.
     *
     * <p>The effect is removed immediately when present.
     * Subsequent consumption attempts return false until
     * Shield is activated again.</p>
     *
     * <p>Other active effects remain unchanged.</p>
     *
     * @return {@code true} if an active Shield was consumed;
     *         otherwise {@code false}
     */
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

    /**
     * Removes all active timed effects.
     *
     * <p>Restoring the affected gameplay properties
     * is the responsibility of the associated context.</p>
     */
    public void clear() {
        activeEffects.clear();
    }

    // =====================================================
    // Immutable effect snapshots
    // =====================================================

    /**
     * Creates an immutable snapshot of all active effects.
     *
     * <p>The returned snapshot does not expose the internal
     * effect map and is unaffected by subsequent countdown
     * or activation operations.</p>
     *
     * @return an immutable snapshot of the current active effects
     */
    public PowerUpSnapshot snapshot() {

        return new PowerUpSnapshot(
                new ArrayList<>(
                        activeEffects.values()
                )
        );
    }
}