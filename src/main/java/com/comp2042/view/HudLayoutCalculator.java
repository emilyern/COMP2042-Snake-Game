
package com.comp2042.view;

public final class HudLayoutCalculator {

    public static final double HUD_HEIGHT = 60.0;
    public static final double PADDING = 20.0;

    private HudLayoutCalculator() {
    }

    public static double availableBoardWidth(
            double windowWidth,
            double padding) {

        // Original behaviour: padding is ignored.
        return windowWidth;
    }

    public static double availableBoardHeight(
            double windowHeight,
            double hudHeight,
            double padding) {

        // Original behaviour: HUD and padding are ignored.
        return windowHeight;
    }

    public static double calculateScale(
            double windowWidth,
            double windowHeight,
            double boardWidth,
            double boardHeight,
            double hudHeight,
            double padding) {

        double availableWidth = availableBoardWidth(
                windowWidth,
                padding
        );

        double availableHeight = availableBoardHeight(
                windowHeight,
                hudHeight,
                padding
        );

        double widthScale = availableWidth / boardWidth;

        double heightScale = availableHeight / boardHeight;

        return Math.min(widthScale, heightScale);
    }

    public static double scoreFontSize(boolean fullscreen) {

        // Preserve original GameController font sizes.
        return fullscreen ? 35.0 : 15.0;
    }

    public static double statusFontSize(boolean fullscreen) {

        // Preserve original GameController font sizes.
        return fullscreen ? 50.0 : 15.0;
    }
}
