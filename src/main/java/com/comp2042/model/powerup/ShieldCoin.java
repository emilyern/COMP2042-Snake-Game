
package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

// F06 - Collectible Shield power-up.

public class ShieldCoin extends Coin {

    public ShieldCoin(
            int x,
            int y,
            Snake snake,
            Obstacle obstacle) {

        this(
                x,
                y,
                snake,
                obstacle,
                new DefaultRandomSource()
        );
    }

    public ShieldCoin(
            int x,
            int y,
            Snake snake,
            Obstacle obstacle,
            RandomSource randomSource) {

        super(
                x,
                y,
                snake,
                obstacle,
                randomSource,
                CoinType.SHIELD
        );
    }
}
