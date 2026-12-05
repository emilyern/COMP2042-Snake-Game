
package com.comp2042.controller;

import com.comp2042.model.powerup.TimedPowerUpContext;

import java.time.Duration;
import java.util.Objects;
import java.util.function.LongSupplier;

// F06 - Coordinate power-up timing with gameplay playback.

final class PowerUpLifecycle {

    private static final long SHIELD_RECOVERY_NANOS =
            750_000_000L;

    private final TimedPowerUpContext context;

    private final LongSupplier nanoTime;

    private boolean running;

    private long lastUpdateNanos;

    private long recoveryNanos;

    PowerUpLifecycle(
            TimedPowerUpContext context,
            LongSupplier nanoTime) {

        this.context =
                Objects.requireNonNull(context);

        this.nanoTime =
                Objects.requireNonNull(nanoTime);
    }

    // =====================================================
    // Gameplay start and resume
    // =====================================================

    void resume() {

        // Repeated resume requests must not reset
        // the elapsed-time measurement.

        if (running) {

            return;
        }

        lastUpdateNanos =
                nanoTime.getAsLong();

        running = true;
    }

    // =====================================================
    // Gameplay pause
    // =====================================================

    void pause() {

        if (!running) {

            return;
        }

        // Account for gameplay time up to
        // the exact pause operation.

        advance();

        running = false;
    }

    // =====================================================
    // Timed effect processing
    // =====================================================

    void advance() {

        if (!running) {

            return;
        }

        long now =
                nanoTime.getAsLong();

        long elapsedNanos =
                now - lastUpdateNanos;

        if (elapsedNanos <= 0) {

            return;
        }

        lastUpdateNanos = now;

        // Advance all active power-up effects.

        context.advance(
                Duration.ofNanos(elapsedNanos)
        );

        // Advance the Shield recovery window
        // independently of the movement rate.

        if (recoveryNanos > 0) {

            recoveryNanos =
                    Math.max(
                            0L,
                            recoveryNanos - elapsedNanos
                    );
        }
    }

    // =====================================================
    // Shield recovery
    // =====================================================

    void beginShieldRecovery() {

        if (!running) {

            throw new IllegalStateException(
                    "Shield recovery requires running gameplay"
            );
        }

        // Account for elapsed time before starting
        // the new recovery window.

        advance();

        recoveryNanos =
                SHIELD_RECOVERY_NANOS;
    }

    boolean isRecovering() {

        return recoveryNanos > 0;
    }

    Duration remainingRecovery() {

        return Duration.ofNanos(
                recoveryNanos
        );
    }

    // =====================================================
    // Restart, completion and disposal
    // =====================================================

    void stop() {

        running = false;

        lastUpdateNanos = 0L;

        recoveryNanos = 0L;

        // Remove active effects and restore
        // the original gameplay settings.

        context.clear();
    }

    boolean isRunning() {

        return running;
    }
}

