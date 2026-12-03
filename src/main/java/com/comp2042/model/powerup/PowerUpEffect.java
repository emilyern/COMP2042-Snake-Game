
package com.comp2042.model.powerup;

@FunctionalInterface
public interface PowerUpEffect {

    PowerUpEffect NONE = context -> {
        // No special gameplay effect.
    };

    void apply(PowerUpContext context);
}
