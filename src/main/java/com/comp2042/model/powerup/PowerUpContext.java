
package com.comp2042.model.powerup;

// R07 - Define gameplay operations available
// to coin effect strategies.

public interface PowerUpContext {

    void addSpeedBonus(double bonus);

    void enableBorderWrapping();

    void generateObstacles();

    // F06 - Activate a timed Slow Motion effect.

    default void enableSlowMotion() {

        throw new UnsupportedOperationException(
                "Slow Motion is not supported by this context"
        );
    }

    // F06 - Activate a timed Shield effect.

    default void enableShield() {

        throw new UnsupportedOperationException(
                "Shield is not supported by this context"
        );
    }
}
