package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

/**
 * Represents the collectible that activates the Ghost effect.
 *
 * <p>The effect temporarily enables border wrapping,
 * allowing the snake to cross the board boundaries.
 * It does not provide protection against self-collision
 * or obstacles.</p>
 *
 * <p>Coin metadata and effect execution are delegated
 * to {@link CoinType#BLUE}.</p>
 *
 * @see PowerUpType#GHOST
 * @see CoinType#BLUE
 */
public class BlueCoin extends Coin {

    /**
     * Creates a Blue Coin using the default random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public BlueCoin(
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
     * Creates a Blue Coin using an injected random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
    public BlueCoin(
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
                CoinType.BLUE
        );
    }
}