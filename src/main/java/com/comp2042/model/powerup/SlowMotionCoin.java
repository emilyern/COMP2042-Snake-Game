
package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

public class SlowMotionCoin extends Coin {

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
