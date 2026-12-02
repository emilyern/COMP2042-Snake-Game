
package com.comp2042.view;

public final class HudLayoutCalculator {

    public static final double HUD_HEIGHT = 60.0;
    public static final double PADDING = 20.0;

    private static final double SCORE_FONT_SIZE = 20.0;
    private static final double STATUS_FONT_SIZE = 25.0;

    private HudLayoutCalculator() {
    }

    public static double availableBoardWidth(
            double windowWidth,
            double padding) {

        validatePositive(windowWidth, "Window width");
        validateNonNegative(padding, "Padding");

        double availableWidth =
                windowWidth - 2 * padding;

        validatePositive(
                availableWidth,
                "Available board width"
        );

        return availableWidth;
    }

    public static double availableBoardHeight(
            double windowHeight,
            double hudHeight,
            double padding) {

        validatePositive(windowHeight, "Window height");
        validateNonNegative(hudHeight, "HUD height");
        validateNonNegative(padding, "Padding");

        double availableHeight =
                windowHeight - hudHeight - 2 * padding;

        validatePositive(
                availableHeight,
                "Available board height"
        );

        return availableHeight;
    }

    public static double calculateScale(
            double windowWidth,
            double windowHeight,
            double boardWidth,
            double boardHeight,
            double hudHeight,
            double padding) {

        validatePositive(boardWidth, "Board width");
        validatePositive(boardHeight, "Board height");

        double availableWidth = availableBoardWidth(
                windowWidth,
                padding
        );

        double availableHeight = availableBoardHeight(
                windowHeight,
                hudHeight,
                padding
        );

        double widthScale =
                availableWidth / boardWidth;

        double heightScale =
                availableHeight / boardHeight;

        double scale = Math.min(
                widthScale,
                heightScale
        );

        validatePositive(scale, "Board scale");

        return scale;
    }

    public static double scoreFontSize(
            boolean fullscreen) {

        return SCORE_FONT_SIZE;
    }

    public static double statusFontSize(
            boolean fullscreen) {

        return STATUS_FONT_SIZE;
    }

    private static void validatePositive(
            double value,
            String name) {

        if (!Double.isFinite(value) || value <= 0) {

            throw new IllegalArgumentException(
                    name + " must be finite and positive"
            );
        }
    }

    private static void validateNonNegative(
            double value,
            String name) {

        if (!Double.isFinite(value) || value < 0) {

            throw new IllegalArgumentException(
                    name + " must be finite and non-negative"
            );
        }
    }
}
