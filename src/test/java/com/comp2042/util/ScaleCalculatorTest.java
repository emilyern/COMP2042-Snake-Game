
package com.comp2042.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScaleCalculatorTest {

    private static final double DELTA = 0.000001;

    // B16 - Incorrect fullscreen sprite scaling

    @Test
    void shouldPreserveOriginalSizeAtNormalScale() {

        assertEquals(
                20.0,
                ScaleCalculator.calculateHeadSize(20, 1.0),
                DELTA
        );
    }

    @Test
    void shouldPreserveSmallerCellSizeAtNormalScale() {

        assertEquals(
                10.0,
                ScaleCalculator.calculateHeadSize(10, 1.0),
                DELTA
        );
    }

    @Test
    void shouldApplyFullscreenScaleOnlyOnce() {

        assertEquals(
                40.0,
                ScaleCalculator.calculateHeadSize(20, 2.0),
                DELTA,
                "Fullscreen scale must only be applied once"
        );
    }

    @Test
    void shouldSupportScaleOfOnePointTwoFive() {

        assertEquals(
                25.0,
                ScaleCalculator.calculateHeadSize(20, 1.25),
                DELTA
        );
    }

    @Test
    void shouldSupportScaleOfOnePointFive() {

        assertEquals(
                30.0,
                ScaleCalculator.calculateHeadSize(20, 1.5),
                DELTA
        );
    }

    @Test
    void shouldSupportLargeFullscreenScale() {

        assertEquals(
                60.0,
                ScaleCalculator.calculateHeadSize(20, 3.0),
                DELTA
        );
    }

    @Test
    void shouldReduceSpriteSizeWhenScaleIsBelowOne() {

        assertEquals(
                10.0,
                ScaleCalculator.calculateHeadSize(20, 0.5),
                DELTA
        );
    }

    @Test
    void shouldSupportDifferentBaseCellSizes() {

        assertEquals(
                20.0,
                ScaleCalculator.calculateHeadSize(10, 2.0),
                DELTA
        );
    }

    @Test
    void shouldPreserveFractionalSpriteDimensions() {

        assertEquals(
                27.5,
                ScaleCalculator.calculateHeadSize(20, 1.375),
                DELTA
        );
    }

    @Test
    void shouldMatchGridCellSizeAfterRepeatedScaling() {

        double baseCellSize = 20.0;

        double[] scales = {2.0, 1.0, 1.5, 1.0, 0.5, 2.0};

        for (double scale : scales) {

            double expectedCellSize =
                    baseCellSize * scale;

            double actualHeadSize =
                    ScaleCalculator.calculateHeadSize(
                            baseCellSize,
                            scale
                    );

            assertEquals(
                    expectedCellSize,
                    actualHeadSize,
                    DELTA,
                    "Head size must match cell size at scale "
                            + scale
            );
        }
    }
}
