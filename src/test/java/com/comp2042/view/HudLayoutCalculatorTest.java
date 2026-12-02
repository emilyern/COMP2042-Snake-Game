
package com.comp2042.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HudLayoutCalculatorTest {

    private static final double DELTA = 0.000001;

    // B18 - Available board dimensions

    @Test
    void shouldPreserveWidthWithoutPadding() {

        assertEquals(
                800.0,
                HudLayoutCalculator.availableBoardWidth(
                        800, 0
                ),
                DELTA
        );
    }

    @Test
    void shouldPreserveHeightWithoutHudOrPadding() {

        assertEquals(
                600.0,
                HudLayoutCalculator.availableBoardHeight(
                        600, 0, 0
                ),
                DELTA
        );
    }

    @Test
    void shouldReserveHorizontalPadding() {

        assertEquals(
                760.0,
                HudLayoutCalculator.availableBoardWidth(
                        800, 20
                ),
                DELTA
        );
    }

    @Test
    void shouldReserveHudHeight() {

        assertEquals(
                540.0,
                HudLayoutCalculator.availableBoardHeight(
                        600, 60, 0
                ),
                DELTA
        );
    }

    @Test
    void shouldReserveHudHeightAndVerticalPadding() {

        assertEquals(
                500.0,
                HudLayoutCalculator.availableBoardHeight(
                        600, 60, 20
                ),
                DELTA
        );
    }

    // B18 - Board scaling

    @Test
    void shouldCalculateScaleWithoutReservedSpace() {

        assertEquals(
                2.0,
                HudLayoutCalculator.calculateScale(
                        800, 600,
                        300, 300,
                        0, 0
                ),
                DELTA
        );
    }

    @Test
    void shouldCalculateWidthLimitedScale() {

        assertEquals(
                2.4,
                HudLayoutCalculator.calculateScale(
                        1000, 1200,
                        400, 400,
                        60, 20
                ),
                DELTA
        );
    }

    @Test
    void shouldCalculateHeightLimitedScale() {

        assertEquals(
                2.45,
                HudLayoutCalculator.calculateScale(
                        1920, 1080,
                        400, 400,
                        60, 20
                ),
                DELTA
        );
    }

    @Test
    void shouldSupportRectangularBoards() {

        assertEquals(
                1160.0 / 600.0,
                HudLayoutCalculator.calculateScale(
                        1200, 800,
                        600, 300,
                        60, 20
                ),
                DELTA
        );
    }

    @Test
    void shouldPreserveBoardAspectRatio() {

        double boardWidth = 600;
        double boardHeight = 300;

        double scale = HudLayoutCalculator.calculateScale(
                1200, 800,
                boardWidth, boardHeight,
                60, 20
        );

        double scaledWidth = boardWidth * scale;

        double scaledHeight = boardHeight * scale;

        assertEquals(
                boardWidth / boardHeight,
                scaledWidth / scaledHeight,
                DELTA
        );
    }

    // B18 - Invalid layout dimensions

    @Test
    void shouldRejectInsufficientAvailableWidth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> HudLayoutCalculator.calculateScale(
                        30, 600,
                        400, 400,
                        60, 20
                )
        );
    }

    @Test
    void shouldRejectInsufficientAvailableHeight() {

        assertThrows(
                IllegalArgumentException.class,
                () -> HudLayoutCalculator.calculateScale(
                        800, 90,
                        400, 400,
                        60, 20
                )
        );
    }

    @Test
    void shouldRejectZeroBoardWidth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> HudLayoutCalculator.calculateScale(
                        800, 600,
                        0, 400,
                        60, 20
                )
        );
    }

    @Test
    void shouldRejectNegativePadding() {

        assertThrows(
                IllegalArgumentException.class,
                () -> HudLayoutCalculator.calculateScale(
                        800, 600,
                        400, 400,
                        60, -20
                )
        );
    }

    @Test
    void shouldRejectNegativeHudHeight() {

        assertThrows(
                IllegalArgumentException.class,
                () -> HudLayoutCalculator.calculateScale(
                        800, 600,
                        400, 400,
                        -60, 20
                )
        );
    }

    @Test
    void shouldRejectNonFiniteDimensions() {

        assertThrows(
                IllegalArgumentException.class,
                () -> HudLayoutCalculator.calculateScale(
                        Double.NaN, 600,
                        400, 400,
                        60, 20
                )
        );
    }

    // B18 - Consistent HUD fonts

    @Test
    void shouldUseConsistentWindowedScoreFont() {

        assertEquals(
                20.0,
                HudLayoutCalculator.scoreFontSize(false),
                DELTA
        );
    }

    @Test
    void shouldUseConsistentFullscreenScoreFont() {

        assertEquals(
                20.0,
                HudLayoutCalculator.scoreFontSize(true),
                DELTA
        );
    }

    @Test
    void shouldUseConsistentWindowedStatusFont() {

        assertEquals(
                25.0,
                HudLayoutCalculator.statusFontSize(false),
                DELTA
        );
    }

    @Test
    void shouldUseConsistentFullscreenStatusFont() {

        assertEquals(
                25.0,
                HudLayoutCalculator.statusFontSize(true),
                DELTA
        );
    }
}
