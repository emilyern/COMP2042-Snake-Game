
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
    // Existing Rainbow Coin effect
    // =====================================================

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
    // Existing Blue Coin effect
    // =====================================================

    @Override
    public void enableBorderWrapping() {

        manager.activate(
                PowerUpType.GHOST
        );

        applyBorderWrapping();
    }

    // =====================================================
    // Existing Silver Coin effect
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

        boolean rainbowWasActive =
                manager.isActive(
                        PowerUpType.RAINBOW
                );

        boolean ghostWasActive =
                manager.isActive(
                        PowerUpType.GHOST
                );

        manager.advance(elapsed);

        // Restore speed only when the boost expires.

        if (rainbowWasActive
                && !manager.isActive(
                PowerUpType.RAINBOW)) {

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
    // Effective gameplay settings
    // =====================================================

    private void applySpeed() {

        double effectiveSpeed =
                baseSpeed.getAsDouble();

        if (manager.isActive(
                PowerUpType.RAINBOW)) {

            effectiveSpeed += rainbowSpeedBonus;
        }

        speedSetter.accept(effectiveSpeed);
    }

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

    public PowerUpSnapshot snapshot() {

        return manager.snapshot();
    }
}
