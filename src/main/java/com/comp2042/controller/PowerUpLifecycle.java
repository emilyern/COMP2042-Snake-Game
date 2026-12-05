package com.comp2042.controller;

import com.comp2042.model.powerup.PowerUpStateRestorer;
import com.comp2042.model.powerup.TimedPowerUpContext;

import com.comp2042.model.save.GameSnapshot;

import java.time.Duration;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * Controls timed power-up advancement according to
 * the current gameplay lifecycle.
 *
 * F11 adds paused restoration of saved effects and
 * shield recovery time.
 */
final class PowerUpLifecycle {

    private static final long SHIELD_RECOVERY_NANOS =
            PowerUpStateRestorer
                    .MAX_SHIELD_RECOVERY_NANOS;

    private final TimedPowerUpContext context;

    private final LongSupplier nanoTime;

    private boolean running;

    private long lastUpdateNanos;

    private long recoveryNanos;

    PowerUpLifecycle(
            TimedPowerUpContext context,
            LongSupplier nanoTime) {

        this.context =
                Objects.requireNonNull(
                        context,
                        "Power-up context must not be null"
                );

        this.nanoTime =
                Objects.requireNonNull(
                        nanoTime,
                        "Time source must not be null"
                );
    }

    // =====================================================
    // Resume timing
    // =====================================================

    void resume() {

        if (running) {

            return;
        }

        lastUpdateNanos =
                nanoTime.getAsLong();

        running = true;
    }

    // =====================================================
    // Pause timing
    // =====================================================

    void pause() {

        if (!running) {

            return;
        }

        advance();

        running = false;
    }

    // =====================================================
    // Advance active effects
    // =====================================================

    void advance() {

        if (!running) {

            return;
        }

        long now =
                nanoTime.getAsLong();

        long elapsedNanos =
                now - lastUpdateNanos;

        if (elapsedNanos <= 0L) {

            return;
        }

        lastUpdateNanos = now;

        context.advance(
                Duration.ofNanos(elapsedNanos)
        );

        recoveryNanos =
                Math.max(
                        0L,
                        recoveryNanos - elapsedNanos
                );
    }

    // =====================================================
    // F06 - Shield recovery
    // =====================================================

    void beginShieldRecovery() {

        if (!running) {

            throw new IllegalStateException(
                    "Shield recovery requires running gameplay"
            );
        }

        advance();

        recoveryNanos =
                SHIELD_RECOVERY_NANOS;
    }

    boolean isRecovering() {

        return recoveryNanos > 0L;
    }

    Duration remainingRecovery() {

        return Duration.ofNanos(
                recoveryNanos
        );
    }

    // =====================================================
    // F11 - Restore saved power-up lifecycle
    // =====================================================

    void restorePaused(GameSnapshot snapshot) {

        Objects.requireNonNull(
                snapshot,
                "Game snapshot must not be null"
        );

        if (running) {

            throw new IllegalStateException(
                    "Cannot restore power-ups while "
                            + "gameplay is running"
            );
        }

        // Validate before modifying existing state.

        PowerUpStateRestorer.validate(snapshot);

        PowerUpStateRestorer.restore(
                context,
                snapshot
        );

        recoveryNanos =
                snapshot.shieldRecoveryNanos();

        // The saved game must remain paused.
        // Time spent outside gameplay is not deducted.

        lastUpdateNanos = 0L;

        running = false;
    }

    // =====================================================
    // Stop and clear
    // =====================================================

    void stop() {

        running = false;

        lastUpdateNanos = 0L;

        recoveryNanos = 0L;

        context.clear();
    }

    boolean isRunning() {

        return running;
    }
}