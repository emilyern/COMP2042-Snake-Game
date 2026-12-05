
package com.comp2042.model.powerup;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpManagerTest {

    private PowerUpManager manager;

    @BeforeEach
    void setUp() {

        manager = new PowerUpManager();
    }

    // =====================================================
    // Test helper
    // =====================================================

    private Duration remaining(
            PowerUpType type) {

        return manager.snapshot()
                .find(type)
                .orElseThrow()
                .remainingDuration();
    }

    // =====================================================
    // Activation tests
    // =====================================================

    // Test 1 - Initial state.

    @Test
    void newManagerShouldHaveNoActiveEffects() {

        assertTrue(
                manager.snapshot().isEmpty()
        );

        for (PowerUpType type : PowerUpType.values()) {

            assertFalse(
                    manager.isActive(type)
            );
        }
    }

    // Test 2 - Activate each effect type.

    @Test
    void shouldActivateEffectsWithFullDuration() {

        for (PowerUpType type : PowerUpType.values()) {

            manager.clear();

            manager.activate(type);

            assertTrue(
                    manager.isActive(type)
            );

            assertEquals(
                    type.getDuration(),
                    remaining(type)
            );

            assertEquals(
                    1,
                    manager.snapshot().effects().size()
            );
        }
    }

    // Test 3 - Refresh existing effect.

    @Test
    void repeatedActivationShouldRefreshDuration() {

        manager.activate(PowerUpType.SHIELD);

        manager.advance(
                Duration.ofSeconds(4)
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.SHIELD)
        );

        manager.activate(PowerUpType.SHIELD);

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                1,
                manager.snapshot().effects().size()
        );
    }

    // Test 4 - Rainbow replaces Slow Motion.

    @Test
    void rainbowShouldReplaceSlowMotion() {

        manager.activate(PowerUpType.SLOW_MOTION);

        manager.activate(PowerUpType.RAINBOW);

        assertFalse(
                manager.isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(
                manager.isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.RAINBOW)
        );

        assertEquals(
                1,
                manager.snapshot().effects().size()
        );
    }

    // Test 5 - Slow Motion replaces Rainbow.

    @Test
    void slowMotionShouldReplaceRainbow() {

        manager.activate(PowerUpType.RAINBOW);

        manager.activate(PowerUpType.SLOW_MOTION);

        assertFalse(
                manager.isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertTrue(
                manager.isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                1,
                manager.snapshot().effects().size()
        );
    }

    // Test 6 - Compatible effects coexist.

    @Test
    void compatibleEffectsShouldRemainActiveTogether() {

        manager.activate(PowerUpType.SHIELD);

        manager.activate(PowerUpType.GHOST);

        manager.activate(PowerUpType.RAINBOW);

        assertTrue(
                manager.isActive(PowerUpType.SHIELD)
        );

        assertTrue(
                manager.isActive(PowerUpType.GHOST)
        );

        assertTrue(
                manager.isActive(PowerUpType.RAINBOW)
        );

        assertEquals(
                3,
                manager.snapshot().effects().size()
        );

        // Replacing the speed effect must not remove
        // the Shield or Ghost effects.

        manager.activate(PowerUpType.SLOW_MOTION);

        assertTrue(
                manager.isActive(PowerUpType.SHIELD)
        );

        assertTrue(
                manager.isActive(PowerUpType.GHOST)
        );

        assertTrue(
                manager.isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertFalse(
                manager.isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                3,
                manager.snapshot().effects().size()
        );
    }

    // =====================================================
    // Duration and expiration tests
    // =====================================================

    // Test 7 - Advance remaining duration.

    @Test
    void shouldDecreaseRemainingDuration() {

        manager.activate(PowerUpType.RAINBOW);

        manager.advance(
                Duration.ofMillis(1500)
        );

        assertTrue(
                manager.isActive(PowerUpType.RAINBOW)
        );

        assertEquals(
                Duration.ofMillis(4500),
                remaining(PowerUpType.RAINBOW)
        );
    }

    // Test 8 - Exact expiration.

    @Test
    void shouldExpireEffectAtExactDuration() {

        for (PowerUpType type : PowerUpType.values()) {

            manager.clear();

            manager.activate(type);

            manager.advance(
                    type.getDuration()
            );

            assertFalse(
                    manager.isActive(type)
            );

            assertTrue(
                    manager.snapshot().isEmpty()
            );
        }
    }

    // Test 9 - Elapsed time exceeds effect duration.

    @Test
    void shouldRemoveEffectsWhenElapsedTimeExceedsDuration() {

        manager.activate(PowerUpType.SHIELD);

        manager.activate(PowerUpType.GHOST);

        manager.activate(PowerUpType.RAINBOW);

        manager.advance(
                Duration.ofSeconds(60)
        );

        assertTrue(
                manager.snapshot().isEmpty()
        );
    }

    // Test 10 - Independent effect expiration.

    @Test
    void effectsShouldExpireIndependently() {

        manager.activate(PowerUpType.RAINBOW);

        manager.activate(PowerUpType.GHOST);

        manager.activate(PowerUpType.SHIELD);

        manager.advance(
                Duration.ofSeconds(6)
        );

        // Rainbow has expired.

        assertFalse(
                manager.isActive(PowerUpType.RAINBOW)
        );

        assertEquals(
                Duration.ofSeconds(2),
                remaining(PowerUpType.GHOST)
        );

        assertEquals(
                Duration.ofSeconds(4),
                remaining(PowerUpType.SHIELD)
        );

        // Ghost expires after another two seconds.

        manager.advance(
                Duration.ofSeconds(2)
        );

        assertFalse(
                manager.isActive(PowerUpType.GHOST)
        );

        assertEquals(
                Duration.ofSeconds(2),
                remaining(PowerUpType.SHIELD)
        );

        // Shield expires last.

        manager.advance(
                Duration.ofSeconds(2)
        );

        assertTrue(
                manager.snapshot().isEmpty()
        );
    }

    // Test 11 - Zero elapsed gameplay time.

    @Test
    void zeroElapsedTimeShouldNotChangeEffects() {

        manager.activate(PowerUpType.SHIELD);

        manager.activate(PowerUpType.GHOST);

        PowerUpSnapshot before =
                manager.snapshot();

        manager.advance(Duration.ZERO);

        assertEquals(
                before,
                manager.snapshot()
        );
    }

    // Test 12 - No active effects.

    @Test
    void advancingEmptyManagerShouldBeSafe() {

        assertDoesNotThrow(
                () -> manager.advance(
                        Duration.ofSeconds(30)
                )
        );

        assertTrue(
                manager.snapshot().isEmpty()
        );
    }

    // Test 13 - Fractional duration accumulation.

    @Test
    void repeatedSmallAdvancesShouldAccumulateCorrectly() {

        manager.activate(PowerUpType.RAINBOW);

        for (int index = 0; index < 59; index++) {

            manager.advance(
                    Duration.ofMillis(100)
            );
        }

        assertTrue(
                manager.isActive(PowerUpType.RAINBOW)
        );

        assertEquals(
                Duration.ofMillis(100),
                remaining(PowerUpType.RAINBOW)
        );

        manager.advance(
                Duration.ofMillis(100)
        );

        assertFalse(
                manager.isActive(PowerUpType.RAINBOW)
        );
    }

    // =====================================================
    // Shield consumption tests
    // =====================================================

    // Test 14 - Consume Shield only once.

    @Test
    void activeShieldShouldBeConsumedOnlyOnce() {

        manager.activate(PowerUpType.SHIELD);

        assertTrue(
                manager.consumeShield()
        );

        assertFalse(
                manager.isActive(PowerUpType.SHIELD)
        );

        assertFalse(
                manager.consumeShield()
        );
    }

    // Test 15 - Shield consumption preserves other effects.

    @Test
    void consumingShieldShouldNotRemoveOtherEffects() {

        manager.activate(PowerUpType.SHIELD);

        manager.activate(PowerUpType.GHOST);

        manager.activate(PowerUpType.SLOW_MOTION);

        assertTrue(
                manager.consumeShield()
        );

        assertFalse(
                manager.isActive(PowerUpType.SHIELD)
        );

        assertTrue(
                manager.isActive(PowerUpType.GHOST)
        );

        assertTrue(
                manager.isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                2,
                manager.snapshot().effects().size()
        );
    }

    // Test 16 - Expired Shield cannot be consumed.

    @Test
    void expiredShieldShouldNotProvideProtection() {

        manager.activate(PowerUpType.SHIELD);

        manager.advance(
                Duration.ofSeconds(10)
        );

        assertFalse(
                manager.consumeShield()
        );

        assertFalse(
                manager.isActive(PowerUpType.SHIELD)
        );
    }

    // =====================================================
    // Lifecycle and snapshot tests
    // =====================================================

    // Test 17 - Clear all effects.

    @Test
    void clearShouldRemoveEveryActiveEffect() {

        manager.activate(PowerUpType.SHIELD);

        manager.activate(PowerUpType.GHOST);

        manager.activate(PowerUpType.RAINBOW);

        manager.clear();

        assertTrue(
                manager.snapshot().isEmpty()
        );

        for (PowerUpType type : PowerUpType.values()) {

            assertFalse(
                    manager.isActive(type)
            );
        }

        // Repeated cleanup must remain safe.

        assertDoesNotThrow(
                manager::clear
        );

        assertTrue(
                manager.snapshot().isEmpty()
        );

        // Allow reuse during a new gameplay session.

        manager.activate(PowerUpType.SHIELD);

        assertTrue(
                manager.isActive(PowerUpType.SHIELD)
        );

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 18 - Snapshots must not change retroactively.

    @Test
    void previousSnapshotShouldRemainUnchanged() {

        manager.activate(PowerUpType.SHIELD);

        PowerUpSnapshot original =
                manager.snapshot();

        manager.advance(
                Duration.ofSeconds(3)
        );

        manager.activate(PowerUpType.GHOST);

        PowerUpSnapshot updated =
                manager.snapshot();

        assertEquals(
                Duration.ofSeconds(10),
                original.find(
                        PowerUpType.SHIELD
                ).orElseThrow().remainingDuration()
        );

        assertEquals(
                Duration.ofSeconds(7),
                updated.find(
                        PowerUpType.SHIELD
                ).orElseThrow().remainingDuration()
        );

        assertFalse(
                original.isActive(PowerUpType.GHOST)
        );

        assertTrue(
                updated.isActive(PowerUpType.GHOST)
        );

        manager.clear();

        assertTrue(
                manager.snapshot().isEmpty()
        );

        assertTrue(
                original.isActive(PowerUpType.SHIELD)
        );

        assertTrue(
                updated.isActive(PowerUpType.GHOST)
        );
    }

    // =====================================================
    // Input validation tests
    // =====================================================

    // Test 19 - Reject null arguments.

    @Test
    void shouldRejectNullArguments() {

        assertThrows(
                NullPointerException.class,
                () -> manager.activate(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> manager.isActive(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> manager.advance(null)
        );
    }

    // Test 20 - Reject negative elapsed time.

    @Test
    void shouldRejectNegativeElapsedTime() {

        manager.activate(PowerUpType.SHIELD);

        PowerUpSnapshot before =
                manager.snapshot();

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.advance(
                        Duration.ofSeconds(-1)
                )
        );

        // Invalid input must not modify active effects.

        assertEquals(
                before,
                manager.snapshot()
        );
    }

    // Test 21 - Refresh only the collected effect.

    @Test
    void refreshingEffectShouldNotResetOtherDurations() {

        manager.activate(PowerUpType.SHIELD);

        manager.activate(PowerUpType.GHOST);

        manager.activate(PowerUpType.RAINBOW);

        manager.advance(
                Duration.ofSeconds(3)
        );

        manager.activate(PowerUpType.SHIELD);

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                Duration.ofSeconds(5),
                remaining(PowerUpType.GHOST)
        );

        assertEquals(
                Duration.ofSeconds(3),
                remaining(PowerUpType.RAINBOW)
        );
    }

    // Test 22 - Replacement preserves other timers.

    @Test
    void replacingSpeedEffectShouldPreserveOtherDurations() {

        manager.activate(PowerUpType.SHIELD);

        manager.activate(PowerUpType.GHOST);

        manager.activate(PowerUpType.RAINBOW);

        manager.advance(
                Duration.ofSeconds(2)
        );

        manager.activate(PowerUpType.SLOW_MOTION);

        assertFalse(
                manager.isActive(PowerUpType.RAINBOW)
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.GHOST)
        );
    }
}
