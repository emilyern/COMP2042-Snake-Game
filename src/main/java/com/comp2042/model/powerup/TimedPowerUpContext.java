
package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

// F06 - Apply timed power-up effects to gameplay.

public final class TimedPowerUpContext
        implements PowerUpContext {

    private final PowerUpManager manager =
            new PowerUpManager();

    private final DoubleSupplier baseSpeed;

    private final BooleanSupplier baseBorderWrapping;

    private final DoubleConsumer speedSetter;

    private final Consumer<Boolean> borderWrappingSetter;

    private final Runnable obstacleGenerator;

    private double rainbowSpeedBonus;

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

    @Override
    public void addSpeedBonus(double bonus) {

        if (!Double.isFinite(bonus) || bonus <= 0) {

            throw new IllegalArgumentException(
                    "Speed bonus must be finite and positive"
            );
        }

        rainbowSpeedBonus = bonus;

        // Activating Rainbow automatically removes
        // any active Slow Motion effect.

        manager.activate(
                PowerUpType.RAINBOW
        );

        applySpeed();
    }

    // =====================================================
    // F06 - Slow Motion effect
    // =====================================================

    public void enableSlowMotion() {

        // Rainbow and Slow Motion are mutually exclusive.
        // Discard the previous Rainbow speed bonus.

        rainbowSpeedBonus = 0.0;

        manager.activate(
                PowerUpType.SLOW_MOTION
        );

        // Always calculate from the base movement rate.

        applySpeed();
    }

    // =====================================================
    // Blue Coin / Ghost effect
    // =====================================================

    @Override
    public void enableBorderWrapping() {

        manager.activate(
                PowerUpType.GHOST
        );

        applyBorderWrapping();
    }

    // =====================================================
    // Silver Coin effect
    // =====================================================

    @Override
    public void generateObstacles() {

        // Silver remains an instantaneous effect.

        obstacleGenerator.run();
    }

    // =====================================================
    // Timed effect processing
    // =====================================================

    public void advance(Duration elapsed) {

        boolean speedEffectWasActive =
                isSpeedEffectActive();

        boolean ghostWasActive =
                manager.isActive(
                        PowerUpType.GHOST
                );

        manager.advance(elapsed);

        // F06 - Restore the original movement rate
        // when either speed effect expires.

        if (speedEffectWasActive
                && !isSpeedEffectActive()) {

            rainbowSpeedBonus = 0.0;

            applySpeed();
        }

        // Restore the configured boundary behaviour
        // only when Ghost expires.

        if (ghostWasActive
                && !manager.isActive(
                PowerUpType.GHOST)) {

            applyBorderWrapping();
        }
    }

    // =====================================================
    // F06 - Speed effect queries
    // =====================================================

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

    private void applySpeed() {

        double effectiveSpeed =
                baseSpeed.getAsDouble();

        if (manager.isActive(
                PowerUpType.RAINBOW)) {

            effectiveSpeed += rainbowSpeedBonus;

        } else if (manager.isActive(
                PowerUpType.SLOW_MOTION)) {

            // Slow Motion retains 65% of the
            // original movement rate.

            effectiveSpeed *=
                    PowerUpType.SLOW_MOTION_SPEED_MULTIPLIER;
        }

        speedSetter.accept(effectiveSpeed);
    }

    // =====================================================
    // Effective boundary behaviour
    // =====================================================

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

    public void clear() {

        manager.clear();

        rainbowSpeedBonus = 0.0;

        applySpeed();

        applyBorderWrapping();
    }

    // =====================================================
    // Immutable effect snapshot
    // =====================================================

    public PowerUpSnapshot snapshot() {

        return manager.snapshot();
    }
}
