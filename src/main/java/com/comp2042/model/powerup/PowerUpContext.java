package com.comp2042.model.powerup;

// R07 - Define gameplay operations available
// to coin effect strategies.

/**
 * Defines the gameplay operations available to coin effects.
 *
 * <p>This interface separates power-up strategies from the
 * concrete gameplay controller and animation implementation.
 * Effect implementations can request supported operations
 * without knowing how those operations are performed.</p>
 *
 * <p>Default methods preserve compatibility with contexts
 * that do not support the newer timed power-up effects.</p>
 *
 * @see PowerUpEffect
 * @see TimedPowerUpContext
 */
public interface PowerUpContext {

    /**
     * Requests an increase in the gameplay movement rate.
     *
     * @param bonus the movement-rate increase
     */
    void addSpeedBonus(double bonus);

    /**
     * Requests activation of border wrapping.
     */
    void enableBorderWrapping();

    /**
     * Requests generation of additional obstacles.
     */
    void generateObstacles();

    // F06 - Activate a timed Slow Motion effect.

    /**
     * Requests activation of the Slow Motion effect.
     *
     * <p>Supporting implementations must override this
     * default method.</p>
     *
     * @throws UnsupportedOperationException if the context
     *         does not provide a Slow Motion implementation
     */
    default void enableSlowMotion() {

        throw new UnsupportedOperationException(
                "Slow Motion is not supported by this context"
        );
    }

    // F06 - Activate a timed Shield effect.

    /**
     * Requests activation of the Shield effect.
     *
     * <p>Supporting implementations must override this
     * default method.</p>
     *
     * @throws UnsupportedOperationException if the context
     *         does not provide a Shield implementation
     */
    default void enableShield() {

        throw new UnsupportedOperationException(
                "Shield is not supported by this context"
        );
    }
}