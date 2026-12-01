
package com.comp2042.model.powerup;

import com.comp2042.util.FakeRandomSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CoinFactoryTest {

    @Test
    void shouldSelectRainbowCoinWhenRandomValueIsTwo() {
        CoinFactory factory =
                new CoinFactory(new FakeRandomSource(2));

        CoinType result = factory.selectCoinType(true, false);

        assertEquals(CoinType.RAINBOW, result);
    }

    @Test
    void shouldSelectGoldCoinWhenRandomValueIsOne() {
        CoinFactory factory =
                new CoinFactory(new FakeRandomSource(1));

        CoinType result = factory.selectCoinType(true, false);

        assertEquals(CoinType.GOLD, result);
    }

    @Test
    void shouldSelectBlueCoinWhenRandomValueIsThree() {
        CoinFactory factory =
                new CoinFactory(new FakeRandomSource(3));

        CoinType result = factory.selectCoinType(true, false);

        assertEquals(CoinType.BLUE, result);
    }

    @Test
    void shouldSelectSilverCoinWhenNoObstaclesExist() {
        CoinFactory factory =
                new CoinFactory(new FakeRandomSource(4));

        CoinType result = factory.selectCoinType(true, false);

        assertEquals(CoinType.SILVER, result);
    }

    @Test
    void shouldSelectNormalCoinWhenObstaclesExist() {
        CoinFactory factory =
                new CoinFactory(new FakeRandomSource(4));

        CoinType result = factory.selectCoinType(true, true);

        assertEquals(CoinType.NORMAL, result);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5, 6, 7, 8, 9, 10, 11})
    void shouldSelectNormalCoinForRemainingRandomValues(int value) {
        CoinFactory factory =
                new CoinFactory(new FakeRandomSource(value));

        CoinType result = factory.selectCoinType(true, false);

        assertEquals(CoinType.NORMAL, result);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11})
    void shouldSelectNormalCoinWhenPowerUpsAreDisabled(int value) {
        CoinFactory factory =
                new CoinFactory(new FakeRandomSource(value));

        CoinType result = factory.selectCoinType(false, false);

        assertEquals(CoinType.NORMAL, result);
    }

    @Test
    void shouldNotConsumeRandomValueWhenPowerUpsAreDisabled() {
        FakeRandomSource randomSource = new FakeRandomSource(1);
        CoinFactory factory = new CoinFactory(randomSource);

        assertEquals(
                CoinType.NORMAL,
                factory.selectCoinType(false, false)
        );

        assertEquals(
                CoinType.GOLD,
                factory.selectCoinType(true, false)
        );
    }
}
