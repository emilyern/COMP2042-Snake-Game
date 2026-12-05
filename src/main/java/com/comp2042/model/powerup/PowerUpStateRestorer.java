package com.comp2042.model.powerup;

import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.PowerUpSaveState;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * F11 - Captures and restores timed power-up states.
 *
 * Restoration reconstructs the remaining durations
 * using the existing power-up activation and timing logic.
 */
public final class PowerUpStateRestorer {

    private static final long RAINBOW_DURATION =
            6_000_000_000L;

    private static final long GHOST_DURATION =
            8_000_000_000L;

    private static final long SHIELD_DURATION =
            10_000_000_000L;

    private static final long SLOW_MOTION_DURATION =
            8_000_000_000L;

    public static final long MAX_SHIELD_RECOVERY_NANOS =
            750_000_000L;

    private static final double SLOW_MOTION_MULTIPLIER =
            0.65;

    private PowerUpStateRestorer() {
    }

    // =====================================================
    // Capture active power-ups
    // =====================================================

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

    public static long maximumDurationNanos(
            PowerUpType type) {

        Objects.requireNonNull(type);

        return switch (type) {

            case RAINBOW -> RAINBOW_DURATION;

            case GHOST -> GHOST_DURATION;

            case SHIELD -> SHIELD_DURATION;

            case SLOW_MOTION -> SLOW_MOTION_DURATION;
        };
    }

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
                    * SLOW_MOTION_MULTIPLIER;
        }

        return baseRate;
    }

    // =====================================================
    // Restore active effects
    // =====================================================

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

    private static void advance(
            TimedPowerUpContext context,
            long elapsedNanos) {

        if (elapsedNanos > 0L) {

            context.advance(
                    Duration.ofNanos(elapsedNanos)
            );
        }
    }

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

    private record Activation(
            PowerUpType type,
            long elapsedNanos) {
    }
}