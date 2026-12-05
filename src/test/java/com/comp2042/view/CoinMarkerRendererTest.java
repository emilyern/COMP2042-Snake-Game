
package com.comp2042.view;

import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoinMarkerRendererTest {

    @Test
    void shieldShouldUseShieldMarker() {

        assertEquals(
                "S",
                CoinMarkerRenderer.markerFor(
                        CoinType.SHIELD
                )
        );
    }

    @Test
    void slowMotionShouldUseSlowMotionMarker() {

        assertEquals(
                "M",
                CoinMarkerRenderer.markerFor(
                        CoinType.SLOW_MOTION
                )
        );
    }

    @Test
    void originalCoinsShouldNotHaveMarkers() {

        CoinType[] originalTypes = {
                CoinType.NORMAL,
                CoinType.GOLD,
                CoinType.RAINBOW,
                CoinType.BLUE,
                CoinType.SILVER
        };

        for (CoinType type : originalTypes) {

            assertEquals(
                    "",
                    CoinMarkerRenderer.markerFor(type)
            );
        }
    }

    @Test
    void newPowerUpsShouldHaveDifferentMarkers() {

        assertNotEquals(

                CoinMarkerRenderer.markerFor(
                        CoinType.SHIELD
                ),

                CoinMarkerRenderer.markerFor(
                        CoinType.SLOW_MOTION
                )
        );
    }
}
