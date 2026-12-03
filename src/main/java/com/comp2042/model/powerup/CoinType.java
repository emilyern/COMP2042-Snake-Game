
package com.comp2042.model.powerup;

import java.util.Objects;

public enum CoinType {

    NORMAL(
            5,
            "/resources/views/res/redcoin.png",
            PowerUpEffect.NONE
    ),

    GOLD(
            15,
            "/resources/views/res/goldcoin.png",
            PowerUpEffect.NONE
    ),

    RAINBOW(
            5,
            "/resources/views/res/rainbowcoin.png",
            CoinType::applyRainbowEffect
    ),

    BLUE(
            5,
            "/resources/views/res/bluecoin.png",
            PowerUpContext::enableBorderWrapping
    ),

    SILVER(
            5,
            "/resources/views/res/silvercoin.png",
            PowerUpContext::generateObstacles
    );

    public static final double RAINBOW_SPEED_BONUS = 5.0;

    private final int points;

    private final String imagePath;

    private final PowerUpEffect effect;

    CoinType(
            int points,
            String imagePath,
            PowerUpEffect effect) {

        this.points = points;

        this.imagePath = imagePath;

        this.effect = effect;
    }

    public int getPoints() {

        return points;
    }

    public String getImagePath() {

        return imagePath;
    }

    public void applyEffect(PowerUpContext context) {

        effect.apply(
                Objects.requireNonNull(
                        context,
                        "Power-up context must not be null"
                )
        );
    }

    private static void applyRainbowEffect(
            PowerUpContext context) {

        context.addSpeedBonus(
                RAINBOW_SPEED_BONUS
        );
    }
}
