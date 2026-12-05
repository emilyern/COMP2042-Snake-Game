
package com.comp2042.model.powerup;

import com.comp2042.util.GameResources;

import java.util.Objects;

public enum CoinType {

    NORMAL(
            5,
            GameResources.NORMAL_COIN,
            PowerUpEffect.NONE
    ),

    GOLD(
            15,
            GameResources.GOLD_COIN,
            PowerUpEffect.NONE
    ),

    RAINBOW(
            5,
            GameResources.RAINBOW_COIN,
            CoinType::applyRainbowEffect
    ),

    BLUE(
            5,
            GameResources.BLUE_COIN,
            PowerUpContext::enableBorderWrapping
    ),

    SILVER(
            5,
            GameResources.SILVER_COIN,
            PowerUpContext::generateObstacles
    ),

    SHIELD(
            5,
            GameResources.SHIELD_COIN,
            PowerUpContext::enableShield
    ),

    SLOW_MOTION(
            5,
            GameResources.SLOW_MOTION_COIN,
            PowerUpContext::enableSlowMotion
    );

    public static final double RAINBOW_SPEED_BONUS =
            5.0;

    private final int points;

    private final String imagePath;

    private final PowerUpEffect effect;

    CoinType(
            int points,
            String imagePath,
            PowerUpEffect effect) {

        this.points = points;

        this.imagePath =
                Objects.requireNonNull(imagePath);

        this.effect =
                Objects.requireNonNull(effect);
    }

    public int getPoints() {

        return points;
    }

    public String getImagePath() {

        return imagePath;
    }

    public void applyEffect(
            PowerUpContext context) {

        Objects.requireNonNull(context);

        effect.apply(context);
    }

    private static void applyRainbowEffect(
            PowerUpContext context) {

        context.addSpeedBonus(
                RAINBOW_SPEED_BONUS
        );
    }
}
