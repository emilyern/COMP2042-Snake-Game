
package com.comp2042.model.powerup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ShieldEffectTest {

    private static final double EPSILON = 0.000001;

    private TimedPowerUpContext context;

    private double baseSpeed;

    private double effectiveSpeed;

    private AtomicBoolean baseWrapping;

    private AtomicBoolean effectiveWrapping;

    private AtomicInteger obstacleGenerationCount;

    @BeforeEach
    void setUp() {

        baseSpeed = 8.0;

        effectiveSpeed = baseSpeed;

        baseWrapping =
                new AtomicBoolean(false);

        effectiveWrapping =
                new AtomicBoolean(false);

        obstacleGenerationCount =
                new AtomicInteger();

        context = new TimedPowerUpContext(
                () -> baseSpeed,
                baseWrapping::get,
                speed -> effectiveSpeed = speed,
                effectiveWrapping::set,
                obstacleGenerationCount::incrementAndGet
        );
    }

    // =====================================================
    // Test helper
    // =====================================================

    private Duration remaining(
            PowerUpType type) {

        return context.snapshot()
                .find(type)
                .orElseThrow()
                .remainingDuration();
    }

    // =====================================================
    // Shield activation
    // =====================================================

    // Test 1 - Shield is initially inactive.

    @Test
    void shieldShouldInitiallyBeInactive() {

        assertFalse(
                context.isShieldActive()
        );

        assertFalse(
                context.consumeShield()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 2 - Activate Shield.

    @Test
    void shieldShouldActivateWithFullDuration() {

        context.enableShield();

        assertTrue(
                context.isShieldActive()
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SHIELD
                )
        );

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 3 - Activation must not change gameplay settings.

    @Test
    void shieldShouldNotModifySpeedOrWrapping() {

        context.enableShield();

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        assertFalse(
                effectiveWrapping.get()
        );

        assertEquals(
                0,
                obstacleGenerationCount.get()
        );
    }

    // =====================================================
    // Duration and expiration
    // =====================================================

    // Test 4 - Shield remains active before expiration.

    @Test
    void shieldShouldRemainActiveBeforeExpiration() {

        context.enableShield();

        context.advance(
                Duration.ofSeconds(9)
        );

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(1),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 5 - Exact expiration.

    @Test
    void shieldShouldExpireAfterTenSeconds() {

        context.enableShield();

        context.advance(
                Duration.ofSeconds(10)
        );

        assertFalse(
                context.isShieldActive()
        );

        assertFalse(
                context.consumeShield()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 6 - Refresh without stacking protection.

    @Test
    void repeatedShieldShouldRefreshDuration() {

        context.enableShield();

        context.advance(
                Duration.ofSeconds(6)
        );

        assertEquals(
                Duration.ofSeconds(4),
                remaining(PowerUpType.SHIELD)
        );

        context.enableShield();

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );

        assertTrue(
                context.consumeShield()
        );

        assertFalse(
                context.consumeShield()
        );
    }

    // =====================================================
    // Shield consumption
    // =====================================================

    // Test 7 - Shield can only be consumed once.

    @Test
    void shieldShouldBeConsumedOnlyOnce() {

        context.enableShield();

        assertTrue(
                context.consumeShield()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertFalse(
                context.consumeShield()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 8 - Shield can be collected again after use.

    @Test
    void shieldShouldReactivateAfterConsumption() {

        context.enableShield();

        assertTrue(
                context.consumeShield()
        );

        context.enableShield();

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );

        assertTrue(
                context.consumeShield()
        );

        assertFalse(
                context.isShieldActive()
        );
    }

    // =====================================================
    // Compatible power-up effects
    // =====================================================

    // Test 9 - Shield coexists with Rainbow and Ghost.

    @Test
    void shieldShouldCoexistWithRainbowAndGhost() {

        context.enableShield();

        context.addSpeedBonus(2.0);

        context.enableBorderWrapping();

        assertTrue(
                context.isShieldActive()
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertEquals(
                3,
                context.snapshot().effects().size()
        );

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping.get()
        );
    }

    // Test 10 - Consuming Shield preserves other effects.

    @Test
    void consumingShieldShouldPreserveOtherEffects() {

        context.enableShield();

        context.enableSlowMotion();

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(3)
        );

        assertTrue(
                context.consumeShield()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertEquals(
                Duration.ofSeconds(5),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                Duration.ofSeconds(5),
                remaining(PowerUpType.GHOST)
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping.get()
        );
    }

    // Test 11 - Shield survives speed effect replacement.

    @Test
    void replacingSpeedEffectShouldPreserveShield() {

        context.enableShield();

        context.addSpeedBonus(2.0);

        context.advance(
                Duration.ofSeconds(2)
        );

        context.enableSlowMotion();

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.SHIELD)
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );
    }

    // Test 12 - Shield expiry preserves other effects.

    @Test
    void shieldExpirationShouldPreserveOtherEffects() {

        context.enableShield();

        context.advance(
                Duration.ofSeconds(5)
        );

        context.enableSlowMotion();

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(5)
        );

        assertFalse(
                context.isShieldActive()
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertEquals(
                Duration.ofSeconds(3),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                Duration.ofSeconds(3),
                remaining(PowerUpType.GHOST)
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping.get()
        );
    }

    // Test 13 - Silver does not consume Shield.

    @Test
    void generatingObstaclesShouldPreserveShield() {

        context.enableShield();

        context.advance(
                Duration.ofSeconds(2)
        );

        PowerUpSnapshot before =
                context.snapshot();

        context.generateObstacles();

        assertEquals(
                1,
                obstacleGenerationCount.get()
        );

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                before,
                context.snapshot()
        );
    }

    // =====================================================
    // Lifecycle tests
    // =====================================================

    // Test 14 - Clear removes Shield.

    @Test
    void clearShouldRemoveShield() {

        context.enableShield();

        context.enableSlowMotion();

        context.enableBorderWrapping();

        context.clear();

        assertFalse(
                context.isShieldActive()
        );

        assertFalse(
                context.consumeShield()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        assertFalse(
                effectiveWrapping.get()
        );
    }

    // Test 15 - Zero elapsed time preserves Shield.

    @Test
    void zeroElapsedTimeShouldPreserveShield() {

        context.enableShield();

        PowerUpSnapshot before =
                context.snapshot();

        context.advance(Duration.ZERO);

        assertEquals(
                before,
                context.snapshot()
        );

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 16 - Shield can be activated after expiration.

    @Test
    void shieldShouldReactivateAfterExpiration() {

        context.enableShield();

        context.advance(
                Duration.ofSeconds(10)
        );

        assertFalse(
                context.isShieldActive()
        );

        context.enableShield();

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );
    }
}
