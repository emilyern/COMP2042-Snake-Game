package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

// F06 - Apply timed power-up effects to gameplay.

/**
 * Applies timed power-up effects to the current gameplay session.
 *
 * <p>This class implements {@link PowerUpContext} and delegates
 * effect lifecycle management to {@link PowerUpManager}.
 * It translates active effects into effective movement rates,
 * border-wrapping behaviour and collision protection state.</p>
 *
 * <p>Gameplay properties are accessed through injected
 * suppliers, consumers and callbacks. This reduces coupling
 * to the concrete controller and JavaFX animation classes,
 * while allowing independent unit testing.</p>
 *
 * <p>Rainbow and Slow Motion are mutually exclusive speed
 * effects. Ghost and Shield may coexist with either speed
 * effect. Repeated activation refreshes the relevant duration.</p>
 *
 * @see PowerUpContext
 * @see PowerUpManager
 * @see PowerUpType
 */
public final class TimedPowerUpContext
        implements PowerUpContext {

    /** Manages active effects and their remaining durations. */
    private final PowerUpManager manager =
            new PowerUpManager();

    /** Supplies the configured base movement rate. */
    private final DoubleSupplier baseSpeed;

    /** Supplies the configured base border-wrapping setting. */
    private final BooleanSupplier baseBorderWrapping;

    /** Applies the calculated effective movement rate. */
    private final DoubleConsumer speedSetter;

    /** Applies the calculated effective border-wrapping setting. */
    private final Consumer<Boolean> borderWrappingSetter;

    /** Requests obstacle generation for the Silver Coin effect. */
    private final Runnable obstacleGenerator;

    /** Movement-rate increase associated with the current Rainbow effect. */
    private double rainbowSpeedBonus;

    /**
     * Creates a timed power-up context using injected
     * gameplay operations.
     *
     * @param baseSpeed the supplier of the base movement rate
     * @param baseBorderWrapping the supplier of the base wrapping setting
     * @param speedSetter the operation that applies effective movement rate
     * @param borderWrappingSetter the operation that applies wrapping
     * @param obstacleGenerator the operation that generates obstacles
     * @throws NullPointerException if any supplied operation is null
     */
    public TimedPowerUpContext(
            DoubleSupplier baseSpeed,
            BooleanSupplier baseBorderWrapping,
            DoubleConsumer speedSetter,
            Consumer<Boolean> borderWrappingSetter,
            Runnable obstacleGenerator) {

        this.baseSpeed =
                Objects.requireNonNull(baseSpeed);

        this.baseBorderWrapping =
                Objects.requireNonNull(baseBorderWrapping);

        this.speedSetter =
                Objects.requireNonNull(speedSetter);

        this.borderWrappingSetter =
                Objects.requireNonNull(borderWrappingSetter);

        this.obstacleGenerator =
                Objects.requireNonNull(obstacleGenerator);
    }

    // =====================================================
    // Rainbow Coin effect
    // =====================================================

    /**
     * Activates or refreshes the Rainbow speed effect.
     *
     * <p>The supplied bonus replaces the previous bonus
     * rather than accumulating. Any active Slow Motion
     * effect is removed by the power-up manager.</p>
     *
     * @param bonus the positive movement-rate increase
     * @throws IllegalArgumentException if the bonus is not finite
     *         or is not positive
     */
    @Override
    public void addSpeedBonus(double bonus) {

        if (!Double.isFinite(bonus) || bonus <= 0) {

            throw new IllegalArgumentException(
                    "Speed bonus must be finite and positive"
            );
        }

        rainbowSpeedBonus = bonus;

        manager.activate(
                PowerUpType.RAINBOW
        );

        applySpeed();
    }

    // =====================================================
    // F06 - Slow Motion effect
    // =====================================================

    /**
     * Activates or refreshes the Slow Motion effect.
     *
     * <p>The Rainbow bonus is cleared and any conflicting
     * Rainbow effect is removed. The movement rate is then
     * recalculated using the configured Slow Motion multiplier.</p>
     */
    public void enableSlowMotion() {

        rainbowSpeedBonus = 0.0;

        manager.activate(
                PowerUpType.SLOW_MOTION
        );

        applySpeed();
    }

    // =====================================================
    // Blue Coin / Ghost effect
    // =====================================================

    /**
     * Activates or refreshes the Ghost effect and applies
     * temporary border wrapping.
     */
    @Override
    public void enableBorderWrapping() {

        manager.activate(
                PowerUpType.GHOST
        );

        applyBorderWrapping();
    }

    // =====================================================
    // F06 - Shield effect
    // =====================================================

    /**
     * Activates or refreshes one-hit collision protection.
     *
     * <p>Repeated activation restores the full duration
     * without increasing the number of protected collisions.</p>
     */
    public void enableShield() {

        // Activate or refresh Shield to its full duration.

        manager.activate(
                PowerUpType.SHIELD
        );
    }

    /**
     * Determines whether Shield protection is currently active.
     *
     * @return {@code true} if Shield protection is available
     */
    public boolean isShieldActive() {

        return manager.isActive(
                PowerUpType.SHIELD
        );
    }

    /**
     * Attempts to consume the active Shield effect.
     *
     * <p>The caller should invoke this method when an eligible
     * fatal collision occurs. The context itself does not
     * perform collision detection or manage recovery movement.</p>
     *
     * @return {@code true} if Shield protection was consumed
     */
    public boolean consumeShield() {

        // Consume Shield only when an eligible
        // fatal collision is detected.

        return manager.consumeShield();
    }

    // =====================================================
    // Silver Coin effect
    // =====================================================

    /**
     * Executes the injected obstacle generation operation.
     *
     * <p>Obstacle generation is an immediate effect and
     * does not create an active timed power-up entry.</p>
     */
    @Override
    public void generateObstacles() {

        obstacleGenerator.run();
    }

    // =====================================================
    // Timed effect processing
    // =====================================================

    /**
     * Advances active effect countdowns by the supplied duration.
     *
     * <p>If a speed effect expires, the movement rate is
     * restored to its configured base value. If Ghost expires,
     * border behaviour is restored according to the base
     * game configuration.</p>
     *
     * <p>Shield expiration requires no movement-rate or
     * boundary changes and is handled by the manager.</p>
     *
     * @param elapsed the gameplay duration to advance
     * @throws NullPointerException if the elapsed duration is null
     * @throws IllegalArgumentException if the elapsed duration is negative
     */
    public void advance(Duration elapsed) {

        boolean speedEffectWasActive =
                isSpeedEffectActive();

        boolean ghostWasActive =
                manager.isActive(
                        PowerUpType.GHOST
                );

        manager.advance(elapsed);

        // Restore movement rate after speed effect expiry.

        if (speedEffectWasActive
                && !isSpeedEffectActive()) {

            rainbowSpeedBonus = 0.0;

            applySpeed();
        }

        // Restore configured boundary behaviour.

        if (ghostWasActive
                && !manager.isActive(
                PowerUpType.GHOST)) {

            applyBorderWrapping();
        }

        // Shield expiry is handled by PowerUpManager.
        // No movement speed or boundary changes are needed.
    }

    // =====================================================
    // Speed effect queries
    // =====================================================

    /**
     * Determines whether a temporary movement-rate effect
     * is currently active.
     *
     * @return {@code true} if Rainbow or Slow Motion is active
     */
    private boolean isSpeedEffectActive() {

        return manager.isActive(
                PowerUpType.RAINBOW
        ) || manager.isActive(
                PowerUpType.SLOW_MOTION
        );
    }

    // =====================================================
    // Effective movement rate
    // =====================================================

    /**
     * Calculates and applies the effective movement rate.
     *
     * <p>Rainbow adds its configured bonus to the supplied
     * base rate. Slow Motion multiplies the base rate by
     * its configured multiplier. Without either effect,
     * the base rate is applied unchanged.</p>
     *
     * <p>Recalculating from the base value prevents
     * repeated effect activation from accumulating
     * unintended speed changes.</p>
     */
    private void applySpeed() {

        double effectiveSpeed =
                baseSpeed.getAsDouble();

        if (manager.isActive(
                PowerUpType.RAINBOW)) {

            effectiveSpeed += rainbowSpeedBonus;

        } else if (manager.isActive(
                PowerUpType.SLOW_MOTION)) {

            effectiveSpeed *=
                    PowerUpType.SLOW_MOTION_SPEED_MULTIPLIER;
        }

        speedSetter.accept(effectiveSpeed);
    }

    // =====================================================
    // Effective boundary behaviour
    // =====================================================

    /**
     * Calculates and applies the effective border behaviour.
     *
     * <p>Border wrapping remains enabled whenever it is
     * permitted by the base configuration or the Ghost
     * effect is active.</p>
     *
     * <p>Ghost expiration therefore does not disable wrapping
     * in games that already allow it by default.</p>
     */
    private void applyBorderWrapping() {

        boolean wrappingEnabled =
                baseBorderWrapping.getAsBoolean()
                        || manager.isActive(
                        PowerUpType.GHOST
                );

        borderWrappingSetter.accept(
                wrappingEnabled
        );
    }

    // =====================================================
    // Lifecycle management
    // =====================================================

    /**
     * Clears all active effects and restores the base
     * movement rate and border behaviour.
     *
     * <p>This operation is suitable for session reset,
     * completion and disposal.</p>
     */
    public void clear() {

        manager.clear();

        rainbowSpeedBonus = 0.0;

        applySpeed();

        applyBorderWrapping();
    }

    // =====================================================
    // Immutable effect snapshot
    // =====================================================

    /**
     * Returns an immutable representation of the current effects.
     *
     * @return the active power-up snapshot
     */
    public PowerUpSnapshot snapshot() {

        return manager.snapshot();
    }
}