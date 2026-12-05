
package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.util.RandomSource;

import java.util.Objects;

public class CoinFactory {

    // F06 - Centralised weighted coin selection.

    private static final int TOTAL_WEIGHT = 100;

    private static final int NORMAL_LIMIT = 60;

    private static final int GOLD_LIMIT = 70;

    private static final int RAINBOW_LIMIT = 76;

    private static final int BLUE_LIMIT = 82;

    private static final int SILVER_LIMIT = 88;

    private static final int SHIELD_LIMIT = 94;

    private final RandomSource randomSource;

    public CoinFactory(RandomSource randomSource) {

        this.randomSource =
                Objects.requireNonNull(randomSource);
    }

    // =====================================================
    // F06 - Weighted coin type selection
    // =====================================================

    public CoinType selectCoinType(
            boolean powerUpEnabled,
            boolean hasObstacles) {

        // Preserve normal-only gameplay when
        // power-ups are disabled.

        if (!powerUpEnabled) {

            return CoinType.NORMAL;
        }

        int roll =
                randomSource.nextInt(TOTAL_WEIGHT);

        if (roll < NORMAL_LIMIT) {

            return CoinType.NORMAL;

        } else if (roll < GOLD_LIMIT) {

            return CoinType.GOLD;

        } else if (roll < RAINBOW_LIMIT) {

            return CoinType.RAINBOW;

        } else if (roll < BLUE_LIMIT) {

            return CoinType.BLUE;

        } else if (roll < SILVER_LIMIT) {

            // Preserve the original Silver eligibility rule.

            return hasObstacles
                    ? CoinType.NORMAL
                    : CoinType.SILVER;

        } else if (roll < SHIELD_LIMIT) {

            return CoinType.SHIELD;
        }

        return CoinType.SLOW_MOTION;
    }

    // =====================================================
    // Coin creation
    // =====================================================

    public Coin createCoin(
            int width,
            int height,
            Snake snake,
            Obstacle obstacle,
            boolean powerUpEnabled) {

        CoinType type = selectCoinType(
                powerUpEnabled,
                !obstacle.getObstacles().isEmpty()
        );

        return switch (type) {

            case NORMAL -> new Coin(
                    width,
                    height,
                    snake,
                    obstacle,
                    randomSource
            );

            case GOLD -> new GoldCoin(
                    width,
                    height,
                    snake,
                    obstacle,
                    randomSource
            );

            case RAINBOW -> new RainbowCoin(
                    width,
                    height,
                    snake,
                    obstacle,
                    randomSource
            );

            case BLUE -> new BlueCoin(
                    width,
                    height,
                    snake,
                    obstacle,
                    randomSource
            );

            case SILVER -> new SilverCoin(
                    width,
                    height,
                    snake,
                    obstacle,
                    randomSource
            );

            // F06 - New collectible power-ups.

            case SHIELD -> new ShieldCoin(
                    width,
                    height,
                    snake,
                    obstacle,
                    randomSource
            );

            case SLOW_MOTION -> new SlowMotionCoin(
                    width,
                    height,
                    snake,
                    obstacle,
                    randomSource
            );
        };
    }
}
