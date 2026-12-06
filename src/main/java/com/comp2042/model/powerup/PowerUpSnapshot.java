package com.comp2042.model.powerup;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

// F06 - Immutable snapshot of all active power-ups.

/**
 * Represents an immutable snapshot of active timed power-ups.
 *
 * <p>The snapshot contains a defensive, unmodifiable copy
 * of the supplied active effects. It allows the graphical
 * interface and persistence components to inspect effect
 * state without modifying the power-up manager.</p>
 *
 * @param effects the active effects included in the snapshot
 * @see ActivePowerUp
 * @see PowerUpManager
 */
public record PowerUpSnapshot(
        List<ActivePowerUp> effects) {

    /**
     * Creates a snapshot containing an unmodifiable copy
     * of the supplied effects.
     *
     * @throws NullPointerException if the list or any element is null
     */
    public PowerUpSnapshot {

        Objects.requireNonNull(
                effects,
                "Active effects must not be null"
        );

        // Prevent external modification of effect state.

        effects = List.copyOf(effects);
    }

    /**
     * Determines whether the snapshot contains no active effects.
     *
     * @return {@code true} if the effect list is empty
     */
    public boolean isEmpty() {
        return effects.isEmpty();
    }

    /**
     * Searches for the first active effect of the specified type.
     *
     * @param type the power-up type to locate
     * @return an optional containing the matching active effect,
     *         or an empty optional if no match exists
     * @throws NullPointerException if the type is null
     */
    public Optional<ActivePowerUp> find(PowerUpType type) {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        return effects.stream()
                .filter(effect -> effect.type() == type)
                .findFirst();
    }

    /**
     * Determines whether an effect of the specified type
     * is present in this snapshot.
     *
     * @param type the power-up type to check
     * @return {@code true} if a matching effect is present
     * @throws NullPointerException if the type is null
     */
    public boolean isActive(PowerUpType type) {
        return find(type).isPresent();
    }
}