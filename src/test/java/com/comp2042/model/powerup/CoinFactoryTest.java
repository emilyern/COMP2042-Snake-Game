
package com.comp2042.model.powerup;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CoinFactoryTest {

    // =====================================================
    // R07 - Coin type selection
    // F06 - Updated weighted coin generation
    // =====================================================

    @Test
    void shouldSelectRainbowCoinWhenRandomValueIsSeventy() {

        CoinFactory factory =
                new CoinFactory(bound -> 70);

        assertEquals(
                CoinType.RAINBOW,
                factory.selectCoinType(true, false)
        );
    }

    @Test
    void shouldSelectGoldCoinWhenRandomValueIsSixty() {

        CoinFactory factory =
                new CoinFactory(bound -> 60);

        assertEquals(
                CoinType.GOLD,
                factory.selectCoinType(true, false)
        );
    }

    @Test
    void shouldSelectBlueCoinWhenRandomValueIsSeventySix() {

        CoinFactory factory =
                new CoinFactory(bound -> 76);

        assertEquals(
                CoinType.BLUE,
                factory.selectCoinType(true, false)
        );
    }

    @Test
    void shouldSelectSilverCoinWhenNoObstaclesExist() {

        CoinFactory factory =
                new CoinFactory(bound -> 82);

        assertEquals(
                CoinType.SILVER,
                factory.selectCoinType(true, false)
        );
    }

    @Test
    void shouldNotSelectSilverCoinWhenObstaclesExist() {

        CoinFactory factory =
                new CoinFactory(bound -> 82);

        assertEquals(
                CoinType.NORMAL,
                factory.selectCoinType(true, true)
        );
    }

    @Test
    void shouldSelectNormalCoinForNormalRandomValues() {

        for (int roll = 0; roll < 60; roll++) {

            int selectedRoll = roll;

            CoinFactory factory =
                    new CoinFactory(
                            bound -> selectedRoll
                    );

            assertEquals(
                    CoinType.NORMAL,
                    factory.selectCoinType(true, false)
            );
        }
    }

    @Test
    void shouldSelectNormalCoinWhenPowerUpsAreDisabled() {

        for (int roll = 0; roll < 100; roll++) {

            int selectedRoll = roll;

            CoinFactory factory =
                    new CoinFactory(
                            bound -> selectedRoll
                    );

            assertEquals(
                    CoinType.NORMAL,
                    factory.selectCoinType(false, false)
            );

            assertEquals(
                    CoinType.NORMAL,
                    factory.selectCoinType(false, true)
            );
        }
    }

    @Test
    void shouldNotConsumeRandomValueWhenPowerUpsAreDisabled() {

        AtomicInteger calls =
                new AtomicInteger();

        CoinFactory factory =
                new CoinFactory(bound -> {

                    assertEquals(100, bound);

                    calls.incrementAndGet();

                    return 60;
                });

        assertEquals(
                CoinType.NORMAL,
                factory.selectCoinType(false, false)
        );

        assertEquals(
                0,
                calls.get()
        );

        assertEquals(
                CoinType.GOLD,
                factory.selectCoinType(true, false)
        );

        assertEquals(
                1,
                calls.get()
        );
    }

    // =====================================================
    // F06 - New collectible power-ups
    // =====================================================

    @Test
    void shouldSelectShieldCoinWhenRandomValueIsEightyEight() {

        CoinFactory factory =
                new CoinFactory(bound -> 88);

        assertEquals(
                CoinType.SHIELD,
                factory.selectCoinType(true, false)
        );
    }

    @Test
    void shouldSelectSlowMotionCoinWhenRandomValueIsNinetyFour() {

        CoinFactory factory =
                new CoinFactory(bound -> 94);

        assertEquals(
                CoinType.SLOW_MOTION,
                factory.selectCoinType(true, false)
        );
    }
}
