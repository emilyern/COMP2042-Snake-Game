package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.util.RandomSource;

import java.util.Objects;

/**
 * Selects and creates collectible coins for gameplay.
 *
 * <p>This factory centralises weighted random selection,
 * coin eligibility rules and construction of concrete coin
 * implementations. Callers do not need to duplicate the
 * selection logic or instantiate individual coin subclasses.</p>
 *
 * <p>An injected {@link RandomSource} allows selection and
 * placement behaviour to be tested deterministically.</p>
 *
 * @see Coin
 * @see CoinType
 * @see RandomSource
 */
public class CoinFactory {

    // F06 - Centralised weighted coin selection.

    /** Total number of possible weighted selection outcomes. */
    private static final int TOTAL_WEIGHT = 100;

    /** Exclusive upper selection boundary for Normal Coins. */
    private static final int NORMAL_LIMIT = 60;

    /** Exclusive upper selection boundary for Gold Coins. */
    private static final int GOLD_LIMIT = 70;

    /** Exclusive upper selection boundary for Rainbow Coins. */
    private static final int RAINBOW_LIMIT = 76;

    /** Exclusive upper selection boundary for Blue Coins. */
    private static final int BLUE_LIMIT = 82;

    /** Exclusive upper selection boundary for Silver Coins. */
    private static final int SILVER_LIMIT = 88;

    /** Exclusive upper selection boundary for Shield Coins. */
    private static final int SHIELD_LIMIT = 94;

    /** Random source used for coin selection and placement. */
    private final RandomSource randomSource;

    /**
     * Creates a factory using the supplied random source.
     *
     * @param randomSource the random number source
     * @throws NullPointerException if the random source is null
     */
    public CoinFactory(RandomSource randomSource) {

        this.randomSource =
                Objects.requireNonNull(randomSource);
    }

    // =====================================================
    // F06 - Weighted coin type selection
    // =====================================================

    /**
     * Selects a coin type according to the configured weights.
     *
     * <p>When power-ups are enabled and no obstacles exist,
     * Normal Coins have a weight of 60, Gold Coins have a
     * weight of 10 and each remaining coin type has a
     * weight of six.</p>
     *
     * <p>When obstacles already exist, outcomes corresponding
     * to Silver Coins are replaced with Normal Coins.
     * Disabling power-ups always selects a Normal Coin
     * without generating a random selection value.</p>
     *
     * @param powerUpEnabled whether special coins are enabled
     * @param hasObstacles whether the board contains obstacles
     * @return the selected eligible coin type
     */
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

    /**
     * Selects and constructs a new eligible coin.
     *
     * <p>The selected coin is created using the corresponding
     * concrete implementation. The coin constructor determines
     * an available position while avoiding existing occupied cells.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param snake the current snake
     * @param obstacle the current obstacle model
     * @param powerUpEnabled whether special coins are enabled
     * @return a newly constructed coin at an available position
     * @throws Coin.NoAvailablePositionException if no free cell exists
     */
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
                    width, height, snake, obstacle, randomSource
            );

            case GOLD -> new GoldCoin(
                    width, height, snake, obstacle, randomSource
            );

            case RAINBOW -> new RainbowCoin(
                    width, height, snake, obstacle, randomSource
            );

            case BLUE -> new BlueCoin(
                    width, height, snake, obstacle, randomSource
            );

            case SILVER -> new SilverCoin(
                    width, height, snake, obstacle, randomSource
            );

            // F06 - New collectible power-ups.

            case SHIELD -> new ShieldCoin(
                    width, height, snake, obstacle, randomSource
            );

            case SLOW_MOTION -> new SlowMotionCoin(
                    width, height, snake, obstacle, randomSource
            );
        };
    }
}