
package com.comp2042.model.powerup;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

// F06 - Immutable snapshot of all active power-ups.

public record PowerUpSnapshot(
        List<ActivePowerUp> effects) {

    public PowerUpSnapshot {

        Objects.requireNonNull(
                effects,
                "Active effects must not be null"
        );

        // Prevent external modification of effect state.

        effects = List.copyOf(effects);
    }

    public boolean isEmpty() {

        return effects.isEmpty();
    }

    public Optional<ActivePowerUp> find(
            PowerUpType type) {

        Objects.requireNonNull(
                type,
                "Power-up type must not be null"
        );

        return effects.stream()
                .filter(effect -> effect.type() == type)
                .findFirst();
    }

    public boolean isActive(
            PowerUpType type) {

        return find(type).isPresent();
    }
}
