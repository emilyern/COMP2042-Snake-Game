
package com.comp2042.model.powerup;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoinTest {

    @Test
    void shouldPreserveNormalCoinMetadata() {

        CoinType type = CoinType.NORMAL;

        assertEquals(
                5,
                type.getPoints()
        );

        assertEquals(
                "/resources/views/res/redcoin.png",
                type.getImagePath()
        );
    }

    @Test
    void shouldPreserveGoldCoinMetadata() {

        CoinType type = CoinType.GOLD;

        assertEquals(
                15,
                type.getPoints()
        );

        assertEquals(
                "/resources/views/res/goldcoin.png",
                type.getImagePath()
        );
    }

    @Test
    void shouldPreserveRainbowCoinMetadata() {

        CoinType type = CoinType.RAINBOW;

        assertEquals(
                5,
                type.getPoints()
        );

        assertEquals(
                "/resources/views/res/rainbowcoin.png",
                type.getImagePath()
        );
    }

    @Test
    void shouldPreserveBlueCoinMetadata() {

        CoinType type = CoinType.BLUE;

        assertEquals(
                5,
                type.getPoints()
        );

        assertEquals(
                "/resources/views/res/bluecoin.png",
                type.getImagePath()
        );
    }

    @Test
    void shouldPreserveSilverCoinMetadata() {

        CoinType type = CoinType.SILVER;

        assertEquals(
                5,
                type.getPoints()
        );

        assertEquals(
                "/resources/views/res/silvercoin.png",
                type.getImagePath()
        );
    }
}
