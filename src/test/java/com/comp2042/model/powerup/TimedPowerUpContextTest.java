
package com.comp2042.model.powerup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TimedPowerUpContextTest {

    private static final double EPSILON = 0.000001;

    private static final double TEST_BONUS = 2.0;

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

    private Duration remaining(
            PowerUpType type) {

        return context.snapshot()
                .find(type)
                .orElseThrow()
                .remainingDuration();
    }

    // =====================================================
    // Rainbow effect tests
    // =====================================================

    // Test 1 - Activate Rainbow.

    @Test
    void rainbowShouldIncreaseMovementSpeed() {

        context.addSpeedBonus(TEST_BONUS);

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.RAINBOW)
        );
    }

    // Test 2 - Rainbow remains active before expiration.

    @Test
    void rainbowShouldRemainActiveBeforeExpiration() {

        context.addSpeedBonus(TEST_BONUS);

        context.advance(
                Duration.ofSeconds(5)
        );

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(1),
                remaining(PowerUpType.RAINBOW)
        );
    }

    // Test 3 - Exact expiration restores speed.

    @Test
    void rainbowExpirationShouldRestoreBaseSpeed() {

        context.addSpeedBonus(TEST_BONUS);

        context.advance(
                Duration.ofSeconds(6)
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );
    }

    // Test 4 - Refresh without accumulating the bonus.

    @Test
    void repeatedRainbowShouldRefreshWithoutStackingSpeed() {

        context.addSpeedBonus(TEST_BONUS);

        context.advance(
                Duration.ofSeconds(4)
        );

        context.addSpeedBonus(TEST_BONUS);

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.RAINBOW)
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );
    }

    // Test 5 - Restore current base speed.

    @Test
    void rainbowShouldRestoreLatestBaseSpeed() {

        context.addSpeedBonus(TEST_BONUS);

        baseSpeed = 12.0;

        context.advance(
                Duration.ofSeconds(6)
        );

        assertEquals(
                12.0,
                effectiveSpeed,
                EPSILON
        );
    }

    // =====================================================
    // Ghost effect tests
    // =====================================================

    // Test 6 - Activate Ghost.

    @Test
    void ghostShouldEnableBorderWrapping() {

        context.enableBorderWrapping();

        assertTrue(
                effectiveWrapping.get()
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.GHOST)
        );
    }

    // Test 7 - Ghost remains active before expiration.

    @Test
    void ghostShouldRemainActiveBeforeExpiration() {

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(7)
        );

        assertTrue(
                effectiveWrapping.get()
        );

        assertEquals(
                Duration.ofSeconds(1),
                remaining(PowerUpType.GHOST)
        );
    }

    // Test 8 - Restore solid boundaries.

    @Test
    void ghostExpirationShouldRestoreSolidBoundaries() {

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(8)
        );

        assertFalse(
                effectiveWrapping.get()
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );
    }

    // Test 9 - Preserve original wrapping.

    @Test
    void ghostExpirationShouldPreserveConfiguredWrapping() {

        baseWrapping.set(true);

        context.clear();

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(8)
        );

        assertTrue(
                effectiveWrapping.get()
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );
    }

    // Test 10 - Refresh Ghost.

    @Test
    void repeatedGhostShouldRefreshDuration() {

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(5)
        );

        context.enableBorderWrapping();

        assertTrue(
                effectiveWrapping.get()
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.GHOST)
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );
    }

    // =====================================================
    // Combined effect tests
    // =====================================================

    // Test 11 - Compatible effects remain active together.

    @Test
    void rainbowAndGhostShouldCoexist() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        assertEquals(
                10.0,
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

    // Test 12 - Independent expiration.

    @Test
    void rainbowAndGhostShouldExpireIndependently() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(6)
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping.get()
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                Duration.ofSeconds(2),
                remaining(PowerUpType.GHOST)
        );

        context.advance(
                Duration.ofSeconds(2)
        );

        assertFalse(
                effectiveWrapping.get()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 13 - Refreshing Rainbow preserves Ghost.

    @Test
    void refreshingRainbowShouldNotResetGhost() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(3)
        );

        context.addSpeedBonus(TEST_BONUS);

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.RAINBOW)
        );

        assertEquals(
                Duration.ofSeconds(5),
                remaining(PowerUpType.GHOST)
        );
    }

    // Test 14 - Refreshing Ghost preserves Rainbow.

    @Test
    void refreshingGhostShouldNotResetRainbow() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(3)
        );

        context.enableBorderWrapping();

        assertEquals(
                Duration.ofSeconds(3),
                remaining(PowerUpType.RAINBOW)
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.GHOST)
        );
    }

    // =====================================================
    // Silver Coin compatibility
    // =====================================================

    // Test 15 - Preserve obstacle generation.

    @Test
    void silverEffectShouldGenerateObstacles() {

        context.generateObstacles();

        assertEquals(
                1,
                obstacleGenerationCount.get()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 16 - Silver must not cancel timed effects.

    @Test
    void generatingObstaclesShouldPreserveTimedEffects() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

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
                10.0,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping.get()
        );
    }

    // =====================================================
    // Lifecycle tests
    // =====================================================

    // Test 17 - Clear all timed effects.

    @Test
    void clearShouldRestoreOriginalGameplaySettings() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        context.clear();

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

    // Test 18 - Reset preserves configured wrapping.

    @Test
    void clearShouldPreserveOriginalBorderWrapping() {

        baseWrapping.set(true);

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        context.clear();

        assertTrue(
                context.snapshot().isEmpty()
        );

        assertTrue(
                effectiveWrapping.get()
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 19 - Effects can be activated after reset.

    @Test
    void contextShouldSupportActivationAfterClear() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        context.clear();

        context.addSpeedBonus(TEST_BONUS);

        assertEquals(
                10.0,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.RAINBOW)
        );

        assertFalse(
                effectiveWrapping.get()
        );
    }

    // Test 20 - No elapsed time means no countdown.

    @Test
    void zeroElapsedTimeShouldPreserveEffects() {

        context.addSpeedBonus(TEST_BONUS);

        context.enableBorderWrapping();

        PowerUpSnapshot before =
                context.snapshot();

        context.advance(Duration.ZERO);

        assertEquals(
                before,
                context.snapshot()
        );
    }

    // =====================================================
    // Validation tests
    // =====================================================

    // Test 21 - Invalid speed bonus.

    @Test
    void shouldRejectInvalidSpeedBonuses() {

        double[] invalidBonuses = {
                0.0,
                -1.0,
                Double.NaN,
                Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY
        };

        for (double bonus : invalidBonuses) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> context.addSpeedBonus(bonus)
            );
        }

        assertTrue(
                context.snapshot().isEmpty()
        );

        assertEquals(
                baseSpeed,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 22 - Invalid elapsed duration.

    @Test
    void shouldRejectInvalidElapsedDuration() {

        context.addSpeedBonus(TEST_BONUS);

        PowerUpSnapshot before =
                context.snapshot();

        assertThrows(
                NullPointerException.class,
                () -> context.advance(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> context.advance(
                        Duration.ofSeconds(-1)
                )
        );

        assertEquals(
                before,
                context.snapshot()
        );
    }

    // Test 23 - Reject missing dependencies.

    @Test
    void shouldRejectNullDependencies() {

        assertAll(

                () -> assertThrows(
                        NullPointerException.class,
                        () -> new TimedPowerUpContext(
                                null,
                                baseWrapping::get,
                                speed -> {},
                                wrapping -> {},
                                () -> {}
                        )
                ),

                () -> assertThrows(
                        NullPointerException.class,
                        () -> new TimedPowerUpContext(
                                () -> baseSpeed,
                                null,
                                speed -> {},
                                wrapping -> {},
                                () -> {}
                        )
                ),

                () -> assertThrows(
                        NullPointerException.class,
                        () -> new TimedPowerUpContext(
                                () -> baseSpeed,
                                baseWrapping::get,
                                null,
                                wrapping -> {},
                                () -> {}
                        )
                ),

                () -> assertThrows(
                        NullPointerException.class,
                        () -> new TimedPowerUpContext(
                                () -> baseSpeed,
                                baseWrapping::get,
                                speed -> {},
                                null,
                                () -> {}
                        )
                ),

                () -> assertThrows(
                        NullPointerException.class,
                        () -> new TimedPowerUpContext(
                                () -> baseSpeed,
                                baseWrapping::get,
                                speed -> {},
                                wrapping -> {},
                                null
                        )
                )
        );
    }
}
