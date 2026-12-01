package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.util.RandomSource;

public class CoinFactory {

    private final RandomSource randomSource;

    public CoinFactory(RandomSource randomSource) {
        this.randomSource = randomSource;
    }

    public CoinType selectCoinType(boolean powerUpEnabled,
                                   boolean hasObstacles) {

        if (!powerUpEnabled) {
            return CoinType.NORMAL;
        }

        int ran = randomSource.nextInt(12);

        if (ran == 1) {
            return CoinType.GOLD;
        } else if (ran == 1) {
            return CoinType.RAINBOW;
        } else if (ran == 3) {
            return CoinType.BLUE;
        } else if (ran == 4 && !hasObstacles) {
            return CoinType.SILVER;
        }

        return CoinType.NORMAL;
    }

    public Coin createCoin(int width, int height,
                           Snake snake, Obstacle obstacle,
                           boolean powerUpEnabled) {

        CoinType type = selectCoinType(
                powerUpEnabled,
                !obstacle.getObstacles().isEmpty()
        );

        return switch (type) {
            case GOLD -> new GoldCoin(
                    width, height, snake, obstacle, randomSource);

            case RAINBOW -> new RainbowCoin(
                    width, height, snake, obstacle, randomSource);

            case BLUE -> new BlueCoin(
                    width, height, snake, obstacle, randomSource);

            case SILVER -> new SilverCoin(
                    width, height, snake, obstacle, randomSource);

            case NORMAL -> new Coin(
                    width, height, snake, obstacle, randomSource);
        };
    }
}