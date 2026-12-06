package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

/**
 * Represents a collectible that requests additional
 * obstacle generation when collected.
 *
 * <p>The effect is immediate rather than timed. Actual
 * obstacle placement is handled by the associated
 * gameplay context.</p>
 *
 * <p>Selection eligibility is controlled by {@link CoinFactory},
 * which substitutes Normal Coins for Silver Coins when
 * obstacles are already present.</p>
 *
 * @see CoinType#SILVER
 * @see PowerUpContext#generateObstacles()
 */
public class SilverCoin extends Coin {

    /**
     * Creates a Silver Coin using the default random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public SilverCoin(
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
     * Creates a Silver Coin using an injected random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public SilverCoin(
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
                CoinType.SILVER
        );
    }
}