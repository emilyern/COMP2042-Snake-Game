
package com.comp2042.util;

public final class ScaleCalculator {

    private ScaleCalculator() {
    }

    public static double calculateHeadSize(
            double baseCellSize,
            double scale) {

        return baseCellSize * scale * scale;
    }
}
