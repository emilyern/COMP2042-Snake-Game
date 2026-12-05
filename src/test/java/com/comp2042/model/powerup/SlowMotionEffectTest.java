
package com.comp2042.model.powerup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SlowMotionEffectTest {

    private static final double EPSILON = 0.000001;

    private static final double RAINBOW_BONUS = 2.0;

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
    // Slow Motion activation
    // =====================================================

    // Test 1 - Activate Slow Motion.

    @Test
    void slowMotionShouldReduceMovementSpeed() {

        context.enableSlowMotion();

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );
    }

    // Test 2 - Remain active before expiration.

    @Test
    void slowMotionShouldRemainActiveBeforeExpiration() {

        context.enableSlowMotion();

        context.advance(
                Duration.ofSeconds(7)
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(1),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );
    }

    // Test 3 - Exact expiration restores base speed.

    @Test
    void slowMotionExpirationShouldRestoreBaseSpeed() {

        context.enableSlowMotion();

        context.advance(
                Duration.ofSeconds(8)
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 4 - Refresh without stacking speed reductions.

    @Test
    void repeatedSlowMotionShouldRefreshWithoutStacking() {

        context.enableSlowMotion();

        context.advance(
                Duration.ofSeconds(5)
        );

        assertEquals(
                Duration.ofSeconds(3),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        context.enableSlowMotion();

        // The speed must remain 5.2 instead of
        // being multiplied by 0.65 again.

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );
    }

    // =====================================================
    // Conflicting speed effects
    // =====================================================

    // Test 5 - Slow Motion replaces Rainbow.

    @Test
    void slowMotionShouldReplaceRainbow() {

        context.addSpeedBonus(
                RAINBOW_BONUS
        );

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        context.advance(
                Duration.ofSeconds(2)
        );

        context.enableSlowMotion();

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

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );

        // The previous Rainbow timer must not
        // interrupt the new Slow Motion effect.

        context.advance(
                Duration.ofSeconds(4)
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        context.advance(
                Duration.ofSeconds(4)
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 6 - Rainbow replaces Slow Motion.

    @Test
    void rainbowShouldReplaceSlowMotion() {

        context.enableSlowMotion();

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        context.advance(
                Duration.ofSeconds(3)
        );

        context.addSpeedBonus(
                RAINBOW_BONUS
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );

        // The previous Slow Motion expiry must
        // not interrupt Rainbow.

        context.advance(
                Duration.ofSeconds(5)
        );

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        context.advance(
                Duration.ofSeconds(1)
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );
    }

    // =====================================================
    // Compatible power-up interactions
    // =====================================================

    // Test 7 - Slow Motion and Ghost coexist.

    @Test
    void slowMotionAndGhostShouldCoexist() {

        context.enableSlowMotion();

        context.enableBorderWrapping();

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
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping.get()
        );

        assertEquals(
                2,
                context.snapshot().effects().size()
        );
    }

    // Test 8 - Slow Motion expires before Ghost.

    @Test
    void slowMotionExpirationShouldPreserveGhost() {

        context.enableSlowMotion();

        context.advance(
                Duration.ofSeconds(3)
        );

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(5)
        );

        assertFalse(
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
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping.get()
        );

        assertEquals(
                Duration.ofSeconds(3),
                remaining(
                        PowerUpType.GHOST
                )
        );

        context.advance(
                Duration.ofSeconds(3)
        );

        assertFalse(
                effectiveWrapping.get()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 9 - Silver preserves Slow Motion.

    @Test
    void generatingObstaclesShouldPreserveSlowMotion() {

        context.enableSlowMotion();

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

        assertEquals(
                before,
                context.snapshot()
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );
    }

    // =====================================================
    // Lifecycle tests
    // =====================================================

    // Test 10 - Restore the latest base speed.

    @Test
    void slowMotionShouldRestoreLatestBaseSpeed() {

        context.enableSlowMotion();

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        baseSpeed = 12.0;

        context.advance(
                Duration.ofSeconds(8)
        );

        assertEquals(
                12.0,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 11 - Clear and reactivate Slow Motion.

    @Test
    void clearShouldRemoveSlowMotionAndRestoreSettings() {

        baseWrapping.set(true);

        context.enableSlowMotion();

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(3)
        );

        context.clear();

        assertTrue(
                context.snapshot().isEmpty()
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        // Preserve original wrapping configuration.

        assertTrue(
                effectiveWrapping.get()
        );

        // A restarted game can activate Slow Motion again.

        context.enableSlowMotion();

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );
    }

    // Test 12 - No elapsed time means no countdown.

    @Test
    void zeroElapsedTimeShouldPreserveSlowMotion() {

        context.enableSlowMotion();

        PowerUpSnapshot before =
                context.snapshot();

        context.advance(
                Duration.ZERO
        );

        assertEquals(
                before,
                context.snapshot()
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );
    }

    // Test 13 - Ghost expires before Slow Motion.

    @Test
    void ghostExpirationShouldPreserveSlowMotion() {

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(3)
        );

        context.enableSlowMotion();

        context.advance(
                Duration.ofSeconds(5)
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertFalse(
                effectiveWrapping.get()
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(3),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        context.advance(
                Duration.ofSeconds(3)
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }
}
