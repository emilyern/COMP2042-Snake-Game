package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

/**
 * Represents a higher-value collectible worth fifteen points.
 *
 * <p>The Gold Coin does not activate a special power-up effect.
 * Its score and image are defined by {@link CoinType#GOLD},
 * while placement behaviour is inherited from {@link Coin}.</p>
 *
 * @see CoinType#GOLD
 */
public class GoldCoin extends Coin {

    /**
     * Creates a Gold Coin using the default random source.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param snake the current snake
     * @param obstacle the current obstacle model
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public GoldCoin(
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
     * Creates a Gold Coin using an injected random source.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param snake the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public GoldCoin(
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
                CoinType.GOLD
        );
    }
}