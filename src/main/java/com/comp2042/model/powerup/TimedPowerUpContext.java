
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

        manager.activate(
                PowerUpType.RAINBOW
        );

        applySpeed();
    }

    // =====================================================
    // F06 - Slow Motion effect
    // =====================================================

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

    public void enableShield() {

        // Activate or refresh Shield to its full duration.

        manager.activate(
                PowerUpType.SHIELD
        );
    }

    public boolean isShieldActive() {

        return manager.isActive(
                PowerUpType.SHIELD
        );
    }

    public boolean consumeShield() {

        // Consume Shield only when an eligible
        // fatal collision is detected.

        return manager.consumeShield();
    }

    // =====================================================
    // Silver Coin effect
    // =====================================================

    @Override
    public void generateObstacles() {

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
