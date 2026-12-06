package com.comp2042.model.powerup;

/**
 * Defines a strategy for applying a collectible coin effect.
 *
 * <p>This functional interface allows effects to be represented
 * by lambda expressions or method references rather than
 * requiring a separate concrete class for every effect.</p>
 *
 * <p>Effects interact with gameplay through
 * {@link PowerUpContext}, reducing coupling between
 * coin definitions and gameplay implementation details.</p>
 *
 * @see CoinType
 * @see PowerUpContext
 */
@FunctionalInterface
public interface PowerUpEffect {

    /**
     * A no-operation strategy for coins that do not activate
     * any special gameplay effect.
     */
    PowerUpEffect NONE = context -> {
        // No special gameplay effect.
    };

    /**
     * Executes this effect using the supplied gameplay context.
     *
     * @param context the context receiving the effect
     */
    void apply(PowerUpContext context);
}