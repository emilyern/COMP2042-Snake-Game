package com.comp2042.model.powerup;

import com.comp2042.util.GameResources;

import java.util.Objects;

/**
 * Defines the supported collectible coin types.
 *
 * <p>Each type centralises its score value, graphical
 * resource path and associated {@link PowerUpEffect}.
 * This prevents duplication of coin metadata across
 * model, controller and presentation classes.</p>
 *
 * <p>Effects are represented by interchangeable strategies
 * that operate through {@link PowerUpContext}. Normal and
 * Gold Coins use a no-operation effect, while special coins
 * invoke their corresponding gameplay operations.</p>
 *
 * @see Coin
 * @see CoinFactory
 * @see PowerUpEffect
 */
public enum CoinType {

    /** Standard collectible worth five points. */
    NORMAL(
            5,
            GameResources.NORMAL_COIN,
            PowerUpEffect.NONE
    ),

    /** Higher-value collectible worth fifteen points. */
    GOLD(
            15,
            GameResources.GOLD_COIN,
            PowerUpEffect.NONE
    ),

    /** Collectible that temporarily increases movement speed. */
    RAINBOW(
            5,
            GameResources.RAINBOW_COIN,
            CoinType::applyRainbowEffect
    ),

    /** Collectible that activates temporary border wrapping. */
    BLUE(
            5,
            GameResources.BLUE_COIN,
            PowerUpContext::enableBorderWrapping
    ),

    /** Collectible that requests additional obstacle generation. */
    SILVER(
            5,
            GameResources.SILVER_COIN,
            PowerUpContext::generateObstacles
    ),

    /** Collectible that activates one-hit collision protection. */
    SHIELD(
            5,
            GameResources.SHIELD_COIN,
            PowerUpContext::enableShield
    ),

    /** Collectible that temporarily reduces movement speed. */
    SLOW_MOTION(
            5,
            GameResources.SLOW_MOTION_COIN,
            PowerUpContext::enableSlowMotion
    );

    /** Movement-rate increase applied by the Rainbow Coin. */
    public static final double RAINBOW_SPEED_BONUS = 5.0;

    /** Number of points awarded upon collection. */
    private final int points;

    /** Classpath resource path of the coin image. */
    private final String imagePath;

    /** Strategy executed when the coin is collected. */
    private final PowerUpEffect effect;

    /**
     * Defines the metadata and effect of a coin type.
     *
     * @param points the score awarded upon collection
     * @param imagePath the associated image resource path
     * @param effect the strategy executed upon collection
     * @throws NullPointerException if the image path or effect is null
     */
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

    /**
     * Returns the score awarded by this coin type.
     *
     * @return the configured score points
     */
    public int getPoints() {
        return points;
    }

    /**
     * Returns the associated image resource path.
     *
     * @return the classpath location of the coin image
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Executes the effect associated with this coin type.
     *
     * @param context the context receiving the effect
     * @throws NullPointerException if the context is null
     */
    public void applyEffect(PowerUpContext context) {

        Objects.requireNonNull(context);

        effect.apply(context);
    }

    /**
     * Applies the configured Rainbow movement-rate bonus.
     *
     * @param context the context receiving the speed increase
     */
    private static void applyRainbowEffect(
            PowerUpContext context) {

        context.addSpeedBonus(
                RAINBOW_SPEED_BONUS
        );
    }
}