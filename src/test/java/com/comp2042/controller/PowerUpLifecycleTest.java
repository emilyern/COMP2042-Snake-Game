
package com.comp2042.controller;

import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.model.powerup.PowerUpSnapshot;
import com.comp2042.model.powerup.TimedPowerUpContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpLifecycleTest {

    private static final double EPSILON =
            0.000001;

    private AtomicLong clock;

    private TimedPowerUpContext context;

    private PowerUpLifecycle lifecycle;

    private double effectiveSpeed;

    private boolean baseWrapping;

    private boolean effectiveWrapping;

    @BeforeEach
    void setUp() {

        clock = new AtomicLong();

        effectiveSpeed = 8.0;

        baseWrapping = false;

        effectiveWrapping = false;

        context =
                new TimedPowerUpContext(
                        () -> 8.0,
                        () -> baseWrapping,
                        speed -> effectiveSpeed = speed,
                        wrapping -> effectiveWrapping = wrapping,
                        () -> {}
                );

        lifecycle =
                new PowerUpLifecycle(
                        context,
                        clock::get
                );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private void elapse(Duration duration) {

        clock.addAndGet(
                duration.toNanos()
        );
    }

    private void tick(Duration duration) {

        elapse(duration);

        lifecycle.advance();
    }

    private Duration remaining(
            PowerUpType type) {

        return context.snapshot()
                .find(type)
                .orElseThrow()
                .remainingDuration();
    }

    // =====================================================
    // Initial state and elapsed gameplay time
    // =====================================================

    // Test 1 - No countdown before gameplay begins.

    @Test
    void readyLifecycleShouldNotAdvanceEffects() {

        assertFalse(
                lifecycle.isRunning()
        );

        assertFalse(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ZERO,
                lifecycle.remainingRecovery()
        );

        // Artificially activate an effect to verify
        // that the stopped clock cannot advance it.

        context.enableShield();

        tick(
                Duration.ofSeconds(30)
        );

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 2 - Effects expire independently.

    @Test
    void runningLifecycleShouldExpireEffectsIndependently() {

        lifecycle.resume();

        context.addSpeedBonus(5.0);

        context.enableBorderWrapping();

        context.enableShield();

        assertEquals(
                13.0,
                effectiveSpeed,
                EPSILON
        );

        tick(
                Duration.ofSeconds(6)
        );

        // Rainbow expires first.

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                8.0,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping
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

        tick(
                Duration.ofSeconds(2)
        );

        assertFalse(
                effectiveWrapping
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertEquals(
                Duration.ofSeconds(2),
                remaining(PowerUpType.SHIELD)
        );

        // Shield expires last.

        tick(
                Duration.ofSeconds(2)
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // =====================================================
    // Pause and resume
    // =====================================================

    // Test 3 - Account for time between the last
    // scheduled update and the pause operation.

    @Test
    void pauseShouldAccountForElapsedGameplayTime() {

        lifecycle.resume();

        context.enableShield();

        tick(
                Duration.ofSeconds(2)
        );

        // Time passes without a scheduled update.

        elapse(
                Duration.ofMillis(500)
        );

        lifecycle.pause();

        assertFalse(
                lifecycle.isRunning()
        );

        assertEquals(
                Duration.ofMillis(7500),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 4 - Exclude all time spent paused.

    @Test
    void resumeShouldExcludePausedTime() {

        lifecycle.resume();

        context.enableShield();

        context.enableSlowMotion();

        tick(
                Duration.ofSeconds(3)
        );

        lifecycle.pause();

        PowerUpSnapshot pausedSnapshot =
                context.snapshot();

        // Simulate a 30-second pause.

        tick(
                Duration.ofSeconds(30)
        );

        assertEquals(
                pausedSnapshot,
                context.snapshot()
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        lifecycle.resume();

        assertTrue(
                lifecycle.isRunning()
        );

        tick(
                Duration.ofSeconds(2)
        );

        assertEquals(
                Duration.ofSeconds(5),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                Duration.ofSeconds(3),
                remaining(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        // Slow Motion expires after another
        // three seconds of active gameplay.

        tick(
                Duration.ofSeconds(3)
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                8.0,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(2),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 5 - Repeated resume must not reset the clock.

    @Test
    void repeatedResumeShouldNotDiscardElapsedTime() {

        lifecycle.resume();

        context.enableShield();

        elapse(
                Duration.ofSeconds(2)
        );

        lifecycle.resume();

        elapse(
                Duration.ofSeconds(1)
        );

        lifecycle.advance();

        assertEquals(
                Duration.ofSeconds(7),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 6 - Repeated pause must not consume paused time.

    @Test
    void repeatedPauseShouldNotAdvanceEffects() {

        lifecycle.resume();

        context.enableShield();

        tick(
                Duration.ofSeconds(4)
        );

        lifecycle.pause();

        elapse(
                Duration.ofSeconds(20)
        );

        lifecycle.pause();

        lifecycle.advance();

        assertFalse(
                lifecycle.isRunning()
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.SHIELD)
        );
    }

    // Test 7 - Multiple updates at the same timestamp
    // must not charge the same time twice.

    @Test
    void repeatedUpdatesShouldNotDoubleCountTime() {

        lifecycle.resume();

        context.enableShield();

        tick(
                Duration.ofSeconds(2)
        );

        PowerUpSnapshot before =
                context.snapshot();

        lifecycle.advance();

        lifecycle.advance();

        lifecycle.advance();

        assertEquals(
                before,
                context.snapshot()
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.SHIELD)
        );
    }

    // =====================================================
    // Restart, game completion and cleanup
    // =====================================================

    // Test 8 - Stop removes active effects and
    // restores the original gameplay settings.

    @Test
    void stopShouldClearEffectsAndRestoreSettings() {

        lifecycle.resume();

        context.addSpeedBonus(5.0);

        context.enableBorderWrapping();

        context.enableShield();

        assertEquals(
                13.0,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping
        );

        lifecycle.stop();

        assertFalse(
                lifecycle.isRunning()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );

        assertEquals(
                8.0,
                effectiveSpeed,
                EPSILON
        );

        assertFalse(
                effectiveWrapping
        );

        assertFalse(
                context.isShieldActive()
        );
    }

    // Test 9 - Cleanup must preserve the configured
    // border wrapping behaviour.

    @Test
    void stopShouldPreserveConfiguredBorderWrapping() {

        baseWrapping = true;

        lifecycle.resume();

        context.enableBorderWrapping();

        context.enableSlowMotion();

        lifecycle.stop();

        assertTrue(
                effectiveWrapping
        );

        assertEquals(
                8.0,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                context.snapshot().isEmpty()
        );
    }

    // Test 10 - Stop while paused, repeat cleanup,
    // and restart with a clean elapsed-time baseline.

    @Test
    void stoppedLifecycleShouldSupportCleanRestart() {

        lifecycle.resume();

        context.enableShield();

        tick(
                Duration.ofSeconds(3)
        );

        lifecycle.pause();

        lifecycle.stop();

        assertDoesNotThrow(
                lifecycle::stop
        );

        assertTrue(
                context.snapshot().isEmpty()
        );

        // Time between gameplay sessions must not
        // affect power-ups in the next session.

        elapse(
                Duration.ofSeconds(60)
        );

        lifecycle.resume();

        context.enableShield();

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );

        tick(
                Duration.ofSeconds(1)
        );

        assertEquals(
                Duration.ofSeconds(9),
                remaining(PowerUpType.SHIELD)
        );
    }

    // =====================================================
    // Shield recovery lifecycle
    // =====================================================

    // Test 11 - Recovery lasts exactly 750 ms of
    // active gameplay time in the lifecycle model.

    @Test
    void shieldRecoveryShouldLastSevenHundredFiftyMilliseconds() {

        lifecycle.resume();

        // Gameplay time before the collision must not
        // reduce the newly started recovery window.

        elapse(
                Duration.ofSeconds(3)
        );

        lifecycle.beginShieldRecovery();

        assertTrue(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ofMillis(750),
                lifecycle.remainingRecovery()
        );

        tick(
                Duration.ofMillis(749)
        );

        assertTrue(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ofMillis(1),
                lifecycle.remainingRecovery()
        );

        tick(
                Duration.ofMillis(1)
        );

        assertFalse(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ZERO,
                lifecycle.remainingRecovery()
        );
    }

    // Test 12 - Pausing freezes Shield recovery.

    @Test
    void pauseShouldFreezeShieldRecovery() {

        lifecycle.resume();

        lifecycle.beginShieldRecovery();

        tick(
                Duration.ofMillis(250)
        );

        lifecycle.pause();

        assertEquals(
                Duration.ofMillis(500),
                lifecycle.remainingRecovery()
        );

        // Simulate a long pause during recovery.

        tick(
                Duration.ofSeconds(30)
        );

        assertTrue(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ofMillis(500),
                lifecycle.remainingRecovery()
        );

        lifecycle.resume();

        tick(
                Duration.ofMillis(499)
        );

        assertTrue(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ofMillis(1),
                lifecycle.remainingRecovery()
        );

        tick(
                Duration.ofMillis(1)
        );

        assertFalse(
                lifecycle.isRecovering()
        );
    }

    // Test 13 - Other power-ups continue counting
    // down during the Shield recovery window.

    @Test
    void otherEffectsShouldAdvanceDuringShieldRecovery() {

        lifecycle.resume();

        context.enableShield();

        context.enableSlowMotion();

        context.enableBorderWrapping();

        assertTrue(
                context.consumeShield()
        );

        lifecycle.beginShieldRecovery();

        tick(
                Duration.ofMillis(500)
        );

        assertTrue(
                lifecycle.isRecovering()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofMillis(7500),
                remaining(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                Duration.ofMillis(7500),
                remaining(PowerUpType.GHOST)
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping
        );

        tick(
                Duration.ofMillis(250)
        );

        assertFalse(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ofMillis(7250),
                remaining(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                Duration.ofMillis(7250),
                remaining(PowerUpType.GHOST)
        );
    }

    // Test 14 - Ending a session cancels recovery.

    @Test
    void stopShouldCancelShieldRecovery() {

        lifecycle.resume();

        context.enableSlowMotion();

        lifecycle.beginShieldRecovery();

        tick(
                Duration.ofMillis(200)
        );

        assertTrue(
                lifecycle.isRecovering()
        );

        lifecycle.stop();

        assertFalse(
                lifecycle.isRunning()
        );

        assertFalse(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ZERO,
                lifecycle.remainingRecovery()
        );

        assertTrue(
                context.snapshot().isEmpty()
        );

        assertEquals(
                8.0,
                effectiveSpeed,
                EPSILON
        );

        lifecycle.resume();

        assertFalse(
                lifecycle.isRecovering()
        );
    }

    // =====================================================
    // Coin activation timing
    // =====================================================

    // Test 15 - A newly activated effect must not
    // inherit elapsed time from before its collection.

    @Test
    void newlyCollectedEffectShouldReceiveFullDuration() {

        lifecycle.resume();

        context.enableShield();

        tick(
                Duration.ofSeconds(2)
        );

        elapse(
                Duration.ofMillis(350)
        );

        // The controller accounts for elapsed time
        // immediately before applying a coin effect.

        lifecycle.advance();

        context.enableSlowMotion();

        assertEquals(
                Duration.ofMillis(7650),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(PowerUpType.SLOW_MOTION)
        );

        tick(
                Duration.ofMillis(500)
        );

        assertEquals(
                Duration.ofMillis(7150),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                Duration.ofMillis(7500),
                remaining(PowerUpType.SLOW_MOTION)
        );
    }

    // =====================================================
    // Input validation
    // =====================================================

    // Test 16 - Recovery requires running gameplay.

    @Test
    void shouldRejectRecoveryWhenGameplayIsNotRunning() {

        assertThrows(
                IllegalStateException.class,
                lifecycle::beginShieldRecovery
        );

        lifecycle.resume();

        lifecycle.pause();

        assertThrows(
                IllegalStateException.class,
                lifecycle::beginShieldRecovery
        );

        assertFalse(
                lifecycle.isRecovering()
        );

        assertEquals(
                Duration.ZERO,
                lifecycle.remainingRecovery()
        );
    }

    // Test 17 - Required dependencies.

    @Test
    void shouldRejectNullDependencies() {

        assertThrows(
                NullPointerException.class,
                () -> new PowerUpLifecycle(
                        null,
                        clock::get
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new PowerUpLifecycle(
                        context,
                        null
                )
        );
    }
}
