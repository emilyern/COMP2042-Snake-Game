
package com.comp2042.view;

import com.comp2042.model.powerup.CoinType;

import com.comp2042.util.FxTestSupport;
import com.comp2042.util.ResourceLoader;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoinSpriteResourceTest {

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    @Test
    void allCoinSpritesShouldExist() {

        for (CoinType type : CoinType.values()) {

            assertDoesNotThrow(
                    () -> ResourceLoader.requireUrl(
                            type.getImagePath()
                    )
            );
        }
    }

    @Test
    void newCoinsShouldUseDistinctImages() {

        assertNotEquals(
                CoinType.NORMAL.getImagePath(),
                CoinType.SHIELD.getImagePath()
        );

        assertNotEquals(
                CoinType.NORMAL.getImagePath(),
                CoinType.SLOW_MOTION.getImagePath()
        );

        assertNotEquals(
                CoinType.SHIELD.getImagePath(),
                CoinType.SLOW_MOTION.getImagePath()
        );
    }

    @Test
    void shieldShouldPreserveOriginalCoinShape()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            verifyRecolouredSprite(
                    CoinType.SHIELD
            );
        });
    }

    @Test
    void slowMotionShouldPreserveOriginalCoinShape()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            verifyRecolouredSprite(
                    CoinType.SLOW_MOTION
            );
        });
    }

    private void verifyRecolouredSprite(
            CoinType type) {

        Image original =
                ResourceLoader.loadImage(
                        CoinType.NORMAL.getImagePath()
                );

        Image recoloured =
                ResourceLoader.loadImage(
                        type.getImagePath()
                );

        assertEquals(
                original.getWidth(),
                recoloured.getWidth()
        );

        assertEquals(
                original.getHeight(),
                recoloured.getHeight()
        );

        PixelReader originalPixels =
                original.getPixelReader();

        PixelReader recolouredPixels =
                recoloured.getPixelReader();

        assertNotNull(originalPixels);

        assertNotNull(recolouredPixels);

        boolean colourChanged = false;

        for (int y = 0;
             y < original.getHeight();
             y++) {

            for (int x = 0;
                 x < original.getWidth();
                 x++) {

                int originalArgb =
                        originalPixels.getArgb(x, y);

                int recolouredArgb =
                        recolouredPixels.getArgb(x, y);

                int originalAlpha =
                        (originalArgb >>> 24) & 0xFF;

                int recolouredAlpha =
                        (recolouredArgb >>> 24) & 0xFF;

                assertEquals(
                        originalAlpha,
                        recolouredAlpha,
                        "Coin transparency must remain unchanged"
                );

                if (originalAlpha > 0
                        && originalArgb != recolouredArgb) {

                    colourChanged = true;
                }
            }
        }

        assertTrue(
                colourChanged,
                "The new sprite must have a different colour"
        );
    }
}
