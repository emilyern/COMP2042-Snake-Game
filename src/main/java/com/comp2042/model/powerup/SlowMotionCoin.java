package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

/**
 * Represents a collectible that temporarily reduces
 * the snake's movement rate.
 *
 * <p>The effect retains 65 percent of the configured
 * base movement rate. Slow Motion and Rainbow belong
 * to the same effect group, so the two speed effects
 * cannot remain active simultaneously.</p>
 *
 * <p>Coin metadata and effect execution are delegated
 * to {@link CoinType#SLOW_MOTION}.</p>
 *
 * @see PowerUpType#SLOW_MOTION
 * @see PowerUpType#SLOW_MOTION_SPEED_MULTIPLIER
 */
public class SlowMotionCoin extends Coin {

    /**
     * Creates a Slow Motion Coin using the default random source.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param snake the current snake
     * @param obstacle the current obstacle model
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public SlowMotionCoin(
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
     * Creates a Slow Motion Coin using an injected random source.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param snake the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public SlowMotionCoin(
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
                CoinType.SLOW_MOTION
        );
    }
}