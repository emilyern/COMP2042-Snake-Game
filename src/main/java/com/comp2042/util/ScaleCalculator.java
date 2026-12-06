package com.comp2042.util;

/**
 * Provides reusable graphical scaling calculations.
 *
 * <p>Separates sprite-size calculations from JavaFX
 * rendering components, allowing the mathematical
 * behaviour to be tested independently.</p>
 *
 * <p>This utility performs numerical calculations only
 * and does not modify graphical components or load
 * application resources.</p>
 */
public final class ScaleCalculator {

    /**
     * Prevents instantiation of this utility class.
     */
    private ScaleCalculator() {
    }

    /**
     * Calculates the scaled size of the snake's head.
     *
     * <p>The resulting size is obtained by multiplying
     * the base grid-cell size by the supplied scale factor.</p>
     *
     * <p>A scale factor of one preserves the original size.
     * Factors greater than one enlarge a positive base size,
     * while positive factors below one reduce it.</p>
     *
     * <p>This method performs multiplication directly
     * without validating or restricting its arguments.</p>
     *
     * @param baseCellSize the original grid-cell size
     * @param scale the scaling multiplier
     * @return the calculated scaled head size
     */
    public static double calculateHeadSize(
            double baseCellSize,
            double scale) {

        return baseCellSize * scale;
    }
}