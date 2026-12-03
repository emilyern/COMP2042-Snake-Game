
package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

public class RainbowCoin extends Coin {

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
    public double getSpeedBonus() {

        return CoinType.RAINBOW_SPEED_BONUS;
    }
}
