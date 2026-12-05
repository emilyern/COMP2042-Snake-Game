
package com.comp2042.model.powerup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpContextTest {

    private static final double EPSILON =
            0.000001;

    private TimedPowerUpContext timedContext;

    private PowerUpContext context;

    private double effectiveSpeed;

    @BeforeEach
    void setUp() {

        effectiveSpeed = 8.0;

        timedContext =
                new TimedPowerUpContext(
                        () -> 8.0,
                        () -> false,
                        speed -> effectiveSpeed = speed,
                        wrapping -> {},
                        () -> {}
                );

        // F06 - Access effects through their interface.

        context = timedContext;
    }

    // Test 1 - Activate Shield through the interface.

    @Test
    void interfaceShouldActivateShield() {

        context.enableShield();

        assertTrue(
                timedContext.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(10),

                timedContext.snapshot()
                        .find(PowerUpType.SHIELD)
                        .orElseThrow()
                        .remainingDuration()
        );
    }

    // Test 2 - Activate Slow Motion through the interface.

    @Test
    void interfaceShouldActivateSlowMotion() {

        context.enableSlowMotion();

        assertTrue(
                timedContext.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(8),

                timedContext.snapshot()
                        .find(PowerUpType.SLOW_MOTION)
                        .orElseThrow()
                        .remainingDuration()
        );
    }

    // Test 3 - Both effects remain compatible.

    @Test
    void interfaceShouldSupportCompatibleEffects() {

        context.enableShield();

        context.enableSlowMotion();

        context.enableBorderWrapping();

        assertTrue(
                timedContext.isShieldActive()
        );

        assertTrue(
                timedContext.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(
                timedContext.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertEquals(
                3,
                timedContext.snapshot().effects().size()
        );
    }

    // Test 4 - Slow Motion replaces Rainbow.

    @Test
    void interfaceShouldReplaceConflictingSpeedEffect() {

        context.addSpeedBonus(2.0);

        context.enableSlowMotion();

        assertFalse(
                timedContext.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertTrue(
                timedContext.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 5 - Unsupported legacy contexts must fail
    // explicitly rather than silently ignore an effect.

    @Test
    void legacyContextShouldRejectUnsupportedEffects() {

        PowerUpContext legacyContext =
                new PowerUpContext() {

                    @Override
                    public void addSpeedBonus(double bonus) {
                    }

                    @Override
                    public void enableBorderWrapping() {
                    }

                    @Override
                    public void generateObstacles() {
                    }
                };

        assertThrows(
                UnsupportedOperationException.class,
                legacyContext::enableShield
        );

        assertThrows(
                UnsupportedOperationException.class,
                legacyContext::enableSlowMotion
        );
    }
}
