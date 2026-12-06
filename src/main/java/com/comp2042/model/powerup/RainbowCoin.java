package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

/**
 * Represents a collectible that activates a temporary
 * movement-rate increase.
 *
 * <p>The Rainbow Coin delegates its score, image and
 * effect to {@link CoinType#RAINBOW}. Its timed behaviour
 * is managed externally by {@link TimedPowerUpContext}.</p>
 *
 * @see PowerUpType#RAINBOW
 * @see CoinType#RAINBOW
 */
public class RainbowCoin extends Coin {

    /**
     * Creates a Rainbow Coin using the default random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public RainbowCoin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle) {

        this(
                x,
                y,
                snek,
                obstacle,
                new DefaultRandomSource()
        );
    }

    /**
     * Creates a Rainbow Coin using an injected random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public RainbowCoin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle,
            RandomSource randomSource) {

        super(
                x,
                y,
                snek,
                obstacle,
                randomSource,
                CoinType.RAINBOW
        );
    }

    // R07 - Preserve compatibility with existing callers.

    /**
     * Returns the configured Rainbow movement-rate increase.
     *
     * <p>This method retains compatibility with callers
     * requiring direct access to the speed bonus.</p>
     *
     * @return the movement-rate bonus defined by {@link CoinType}
     */
    public double getSpeedBonus() {
        return CoinType.RAINBOW_SPEED_BONUS;
    }
}