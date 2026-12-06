package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

/**
 * Represents a collectible that activates temporary
 * one-hit collision protection.
 *
 * <p>The Shield effect remains active until consumed
 * by an eligible collision or until its configured
 * duration expires. Collecting another Shield Coin
 * refreshes the effect rather than stacking protection.</p>
 *
 * <p>The coin delegates its effect to {@link CoinType#SHIELD}.
 * Protection state is maintained by the timed power-up system.</p>
 *
 * @see PowerUpType#SHIELD
 * @see PowerUpManager#consumeShield()
 */
public class ShieldCoin extends Coin {

    /**
     * Creates a Shield Coin using the default random source.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param snake the current snake
     * @param obstacle the current obstacle model
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public ShieldCoin(
            int width,
            int height,
            Snake snake,
            Obstacle obstacle) {

        this(
                width,
                height,
                snake,
                obstacle,
                new DefaultRandomSource()
        );
    }

    /**
     * Creates a Shield Coin using an injected random source.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param snake the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public ShieldCoin(
            int width,
            int height,
            Snake snake,
            Obstacle obstacle,
            RandomSource randomSource) {

        super(
                width,
                height,
                snake,
                obstacle,
                randomSource,
                CoinType.SHIELD
        );
    }
}