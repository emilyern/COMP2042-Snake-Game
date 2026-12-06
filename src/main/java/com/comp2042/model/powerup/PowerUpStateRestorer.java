package com.comp2042.model.powerup;

import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.PowerUpSaveState;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * F11 - Captures, validates and restores timed power-up states.
 *
 * <p>Active effects are captured as saved records containing
 * their types and remaining durations in nanoseconds.
 * Saved-state validation checks effect durations, Shield
 * recovery constraints and movement-rate consistency.</p>
 *
 * <p>Restoration reconstructs the remaining durations by
 * replaying effect activations in chronological order using
 * the existing power-up activation and timing logic.</p>
 *
 * <p>This avoids introducing a separate timer implementation
 * specifically for saved games.</p>
 *
 * @see GameSnapshot
 * @see PowerUpSaveState
 * @see TimedPowerUpContext
 */
public final class PowerUpStateRestorer {

    /** Maximum Shield recovery duration, equivalent to 750 milliseconds. */
    public static final long MAX_SHIELD_RECOVERY_NANOS = 750_000_000L;

    /**
     * Prevents instantiation of this utility class.
     */
    private PowerUpStateRestorer() {
    }

    // =====================================================
    // Capture active power-ups
    // =====================================================

    /**
     * Captures the currently active timed effects for persistence.
     *
     * <p>Each active effect is converted into a saved-state
     * record containing the effect type and its remaining
     * duration in nanoseconds.</p>
     *
     * <p>Capturing effects does not modify their remaining
     * durations or change the gameplay context.</p>
     *
     * @param context the current timed power-up context
     * @return an unmodifiable list of saved power-up states
     * @throws NullPointerException if the context is null
     */
    public static List<PowerUpSaveState> capture(
            TimedPowerUpContext context) {

        Objects.requireNonNull(context);

        return context.snapshot()
                .effects()
                .stream()
                .map(effect -> new PowerUpSaveState(
                        effect.type(),
                        effect.remainingDuration().toNanos()
                ))
                .toList();
    }

    // =====================================================
    // Duration validation
    // =====================================================

    /**
     * Returns the maximum configured duration of a power-up
     * expressed in nanoseconds.
     *
     * @param type the power-up type to inspect
     * @return the full activation duration in nanoseconds
     * @throws NullPointerException if the type is null
     */
    public static long maximumDurationNanos(
            PowerUpType type) {

        Objects.requireNonNull(type);

        return type.getDuration().toNanos();
    }

    /**
     * Validates saved timed effects and their consistency
     * with the saved gameplay state.
     *
     * <p>Remaining effect durations must not exceed their
     * configured maximum durations. Shield recovery must
     * not exceed the configured recovery limit, and active
     * Shield protection cannot coexist with a recovery period
     * following consumption.</p>
     *
     * <p>The saved movement rate is compared with the rate
     * calculated from the base configuration and active
     * speed effects. A small numerical tolerance is used
     * for floating-point comparison.</p>
     *
     * @param snapshot the saved gameplay state
     * @throws NullPointerException if the snapshot is null
     * @throws IllegalArgumentException if saved effect durations,
     *         Shield recovery or movement-rate data are inconsistent
     */
    public static void validate(GameSnapshot snapshot) {

        Objects.requireNonNull(snapshot);

        for (PowerUpSaveState effect
                : snapshot.activePowerUps()) {

            if (effect.remainingNanos()
                    > maximumDurationNanos(effect.type())) {

                throw new IllegalArgumentException(
                        "Invalid saved duration for "
                                + effect.type()
                );
            }
        }

        if (snapshot.shieldRecoveryNanos()
                > MAX_SHIELD_RECOVERY_NANOS) {

            throw new IllegalArgumentException(
                    "Invalid shield recovery duration"
            );
        }

        if (snapshot.isShieldRecovering()
                && snapshot.hasActivePowerUp(
                PowerUpType.SHIELD
        )) {

            throw new IllegalArgumentException(
                    "Shield protection cannot remain active "
                            + "after being consumed"
            );
        }

        double expectedRate =
                calculateMovementRate(snapshot);

        if (Math.abs(
                expectedRate - snapshot.movementRate()
        ) > 0.000001) {

            throw new IllegalArgumentException(
                    "Saved movement rate is inconsistent "
                            + "with active power-ups"
            );
        }
    }

    // =====================================================
    // Effective movement rate
    // =====================================================

    /**
     * Calculates the expected movement rate of a saved session.
     *
     * <p>The calculation starts with the saved base movement
     * rate. Rainbow adds the configured speed bonus, while
     * Slow Motion applies its configured multiplier.</p>
     *
     * <p>If neither effect is active, the base movement
     * rate is returned unchanged.</p>
     *
     * @param snapshot the saved gameplay state
     * @return the calculated effective movement rate
     * @throws NullPointerException if the snapshot is null
     */
    public static double calculateMovementRate(
            GameSnapshot snapshot) {

        Objects.requireNonNull(snapshot);

        double baseRate =
                snapshot.configuration()
                        .baseMovementRate();

        if (snapshot.hasActivePowerUp(
                PowerUpType.RAINBOW)) {

            return baseRate
                    + CoinType.RAINBOW_SPEED_BONUS;
        }

        if (snapshot.hasActivePowerUp(
                PowerUpType.SLOW_MOTION)) {

            return baseRate
                    * PowerUpType.SLOW_MOTION_SPEED_MULTIPLIER;
        }

        return baseRate;
    }

    // =====================================================
    // Restore active effects
    // =====================================================

    /**
     * Restores active timed effects into a gameplay context.
     *
     * <p>The snapshot is validated before the live context
     * is modified. The elapsed duration of each effect is
     * calculated by subtracting its saved remaining duration
     * from its full configured duration.</p>
     *
     * <p>Activations are then sorted from oldest to newest.
     * The context is cleared before replaying each activation
     * and advancing simulated gameplay time between them.</p>
     *
     * <p>After the final activation, the context is advanced
     * to the original saved moment, reconstructing the
     * remaining durations and associated gameplay effects.</p>
     *
     * <p>Shield recovery duration is validated here but is
     * restored separately by the gameplay lifecycle logic.</p>
     *
     * @param context the timed context to restore
     * @param snapshot the saved gameplay state
     * @throws NullPointerException if either argument is null
     * @throws IllegalArgumentException if saved power-up state
     *         fails validation
     */
    public static void restore(
            TimedPowerUpContext context,
            GameSnapshot snapshot) {

        Objects.requireNonNull(context);

        validate(snapshot);

        // Validate before changing the live context.

        List<Activation> activations =
                new ArrayList<>();

        for (PowerUpSaveState effect
                : snapshot.activePowerUps()) {

            long elapsedNanos =
                    maximumDurationNanos(effect.type())
                            - effect.remainingNanos();

            activations.add(
                    new Activation(
                            effect.type(),
                            elapsedNanos
                    )
            );
        }

        // Restore the oldest activation first.

        activations.sort(
                Comparator.comparingLong(
                        Activation::elapsedNanos
                ).reversed()
        );

        context.clear();

        if (activations.isEmpty()) {

            return;
        }

        long previousElapsed =
                activations.getFirst().elapsedNanos();

        for (Activation activation : activations) {

            long elapsed =
                    previousElapsed
                            - activation.elapsedNanos();

            advance(context, elapsed);

            activate(
                    context,
                    activation.type()
            );

            previousElapsed =
                    activation.elapsedNanos();
        }

        // Advance from the most recent activation
        // to the original saved moment.

        advance(context, previousElapsed);
    }

    /**
     * Advances the context by a positive elapsed duration.
     *
     * <p>Zero or negative values are ignored by this helper.</p>
     *
     * @param context the timed power-up context
     * @param elapsedNanos the elapsed duration in nanoseconds
     */
    private static void advance(
            TimedPowerUpContext context,
            long elapsedNanos) {

        if (elapsedNanos > 0L) {

            context.advance(
                    Duration.ofNanos(elapsedNanos)
            );
        }
    }

    /**
     * Activates a saved effect through the existing
     * gameplay context operations.
     *
     * <p>Using the normal activation operations preserves
     * the established effect compatibility and gameplay
     * property recalculation rules.</p>
     *
     * @param context the timed power-up context
     * @param type the saved effect type to activate
     */
    private static void activate(
            TimedPowerUpContext context,
            PowerUpType type) {

        switch (type) {

            case RAINBOW ->
                    context.addSpeedBonus(
                            CoinType.RAINBOW_SPEED_BONUS
                    );

            case GHOST ->
                    context.enableBorderWrapping();

            case SHIELD ->
                    context.enableShield();

            case SLOW_MOTION ->
                    context.enableSlowMotion();
        }
    }

    /**
     * Represents a reconstructed activation event.
     *
     * @param type the power-up type activated
     * @param elapsedNanos the time elapsed since activation
     *                     at the original saved moment
     */
    private record Activation(
            PowerUpType type,
            long elapsedNanos) {
    }
}