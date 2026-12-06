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
 * <p>F06 - Advances active effects and Shield recovery
 * using elapsed gameplay time rather than the total
 * time elapsed since the effects were activated.</p>
 *
 * <p>Effect countdowns and recovery time are suspended
 * while gameplay is paused. Resuming establishes a
 * new timing reference so that time spent paused
 * is excluded from subsequent countdown updates.</p>
 *
 * <p>An injected {@link LongSupplier} provides time
 * measurements in nanoseconds. This allows lifecycle
 * timing to be tested deterministically without waiting
 * for real-time countdowns.</p>
 *
 * <p>F11 adds paused restoration of saved effects and
 * shield recovery time.</p>
 *
 * @see TimedPowerUpContext
 * @see PowerUpStateRestorer
 * @see PlaybackControl
 * @see GameSnapshot
 */
final class PowerUpLifecycle {

    /**
     * Full Shield recovery duration in nanoseconds,
     * obtained from the shared saved-state definition.
     */
    private static final long SHIELD_RECOVERY_NANOS =
            PowerUpStateRestorer
                    .MAX_SHIELD_RECOVERY_NANOS;

    /** Context responsible for managing active gameplay effects. */
    private final TimedPowerUpContext context;

    /** Injected supplier of time measurements in nanoseconds. */
    private final LongSupplier nanoTime;

    /** Whether gameplay-related timing is currently active. */
    private boolean running;

    /** Timestamp of the most recent accepted timing update. */
    private long lastUpdateNanos;

    /** Remaining Shield recovery duration in nanoseconds. */
    private long recoveryNanos;

    /**
     * Creates a lifecycle coordinator for timed power-ups.
     *
     * <p>The supplied power-up context manages effect
     * activation, expiration and gameplay property changes.
     * This class determines when and by how much the
     * context's timers should advance.</p>
     *
     * <p>The time source should provide monotonic time
     * measurements in nanoseconds, such as
     * {@link System#nanoTime()}.</p>
     *
     * @param context the context managing active timed power-ups
     * @param nanoTime the supplier of nanosecond time measurements
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Starts or resumes gameplay-related countdowns.
     *
     * <p>If timing is already active, the request is
     * ignored without changing the existing timing reference.</p>
     *
     * <p>Otherwise, the current time becomes the new
     * reference timestamp. Existing effect durations
     * and Shield recovery time remain unchanged.</p>
     *
     * <p>This prevents time spent outside active gameplay
     * from being deducted from remaining effect durations.</p>
     */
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

    /**
     * Suspends active power-up and Shield recovery countdowns.
     *
     * <p>Before suspending timing, the remaining elapsed
     * gameplay time is processed through {@link #advance()}.</p>
     *
     * <p>Subsequent countdown updates are ignored until
     * timing is resumed. Calling this method while timing
     * is already suspended has no effect.</p>
     */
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

    /**
     * Advances countdowns using the elapsed gameplay time.
     *
     * <p>The elapsed duration is calculated by subtracting
     * the previous timing reference from the current
     * nanosecond measurement.</p>
     *
     * <p>Updates are ignored while timing is suspended.
     * Zero or negative elapsed durations are also ignored
     * without replacing the existing timing reference.</p>
     *
     * <p>For a positive elapsed duration, the timing
     * reference is updated and all active power-ups
     * are advanced through the associated context.</p>
     *
     * <p>Shield recovery time is reduced by the same
     * elapsed duration and is bounded at zero.</p>
     */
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

    /**
     * Begins the Shield recovery period following
     * a protected collision.
     *
     * <p>Pending elapsed gameplay time is processed before
     * the full configured recovery duration is assigned.</p>
     *
     * <p>The recovery period requires active gameplay.
     * Calling this method while timing is suspended
     * is rejected.</p>
     *
     * <p>This operation manages recovery timing only.
     * Shield consumption, collision validation and
     * recovery movement are handled separately.</p>
     *
     * @throws IllegalStateException if gameplay timing
     *         is not currently active
     */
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

    /**
     * Determines whether Shield recovery time remains.
     *
     * <p>The recovery state may remain active while
     * gameplay timing is suspended.</p>
     *
     * @return {@code true} if the remaining recovery
     *         duration is greater than zero
     */
    boolean isRecovering() {

        return recoveryNanos > 0L;
    }

    /**
     * Returns the remaining Shield recovery duration.
     *
     * <p>This query does not advance or modify the
     * current recovery countdown.</p>
     *
     * @return the remaining recovery time, or
     *         {@link Duration#ZERO} when recovery has ended
     */
    Duration remainingRecovery() {

        return Duration.ofNanos(
                recoveryNanos
        );
    }

    // =====================================================
    // F11 - Restore saved power-up lifecycle
    // =====================================================

    /**
     * Restores saved power-up effects and Shield recovery
     * while keeping gameplay timing suspended.
     *
     * <p>The snapshot is validated before the existing
     * power-up state is modified. Effect reconstruction
     * is delegated to {@link PowerUpStateRestorer}.</p>
     *
     * <p>The remaining Shield recovery duration is then
     * restored directly from the validated snapshot.</p>
     *
     * <p>The timing reference is cleared and timing
     * remains suspended. A new reference is established
     * when {@link #resume()} is subsequently invoked.</p>
     *
     * <p>Consequently, time spent while the game was
     * saved, closed or paused is not deducted from
     * the restored remaining durations.</p>
     *
     * @param snapshot the saved gameplay state containing
     *                 active effects and recovery time
     * @throws NullPointerException if the snapshot is null
     * @throws IllegalStateException if gameplay timing
     *         is currently active
     * @throws IllegalArgumentException if the saved
     *         power-up state fails validation
     */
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

    /**
     * Stops timing and clears the current power-up lifecycle.
     *
     * <p>The timing reference and Shield recovery duration
     * are reset to zero. All active effects are cleared
     * through the associated power-up context.</p>
     *
     * <p>The context is also responsible for restoring
     * the base gameplay properties affected by power-ups.</p>
     *
     * <p>Unlike {@link #pause()}, this operation discards
     * the active effects and remaining recovery duration.</p>
     */
    void stop() {

        running = false;

        lastUpdateNanos = 0L;

        recoveryNanos = 0L;

        context.clear();
    }

    /**
     * Determines whether gameplay-related timing is active.
     *
     * @return {@code true} if elapsed time is currently
     *         being counted towards active gameplay
     */
    boolean isRunning() {

        return running;
    }
}