package com.comp2042.view;

/**
 * Provides layout and scaling calculations for gameplay presentation.
 *
 * <p>Calculates the available board space after accounting
 * for window dimensions, padding and HUD height.</p>
 *
 * <p>A uniform scale is calculated using the more restrictive
 * of the horizontal and vertical dimensions, preserving
 * the original board aspect ratio.</p>
 *
 * <p>This utility contains no JavaFX dependencies, allowing
 * layout calculations to be tested independently of
 * graphical components.</p>
 *
 * @see BoardRenderer
 * @see HudView
 */
public final class HudLayoutCalculator {

    /** Reserved height of the main HUD in pixels. */
    public static final double HUD_HEIGHT = 60.0;

    /** Standard layout padding in pixels. */
    public static final double PADDING = 20.0;

    /** Font size used for score presentation. */
    private static final double SCORE_FONT_SIZE = 20.0;

    /** Font size used for status presentation. */
    private static final double STATUS_FONT_SIZE = 25.0;

    /**
     * Prevents instantiation of this utility class.
     */
    private HudLayoutCalculator() {
    }

    /**
     * Calculates the horizontal space available for the board.
     *
     * <p>Padding is deducted from both sides of the window.</p>
     *
     * @param windowWidth the total window width in pixels
     * @param padding the padding on each side in pixels
     * @return the available board width
     * @throws IllegalArgumentException if the inputs are invalid
     *         or the remaining board width is not positive
     */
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

    /**
     * Calculates the vertical space available for the board.
     *
     * <p>The reserved HUD height and padding at both
     * vertical edges are deducted from the window height.</p>
     *
     * @param windowHeight the total window height in pixels
     * @param hudHeight the combined reserved HUD height
     * @param padding the padding at each vertical edge
     * @return the available board height
     * @throws IllegalArgumentException if the inputs are invalid
     *         or the remaining board height is not positive
     */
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

    /**
     * Calculates a uniform graphical board scaling factor.
     *
     * <p>The available width and height are divided by
     * the corresponding unscaled board dimensions.
     * The smaller ratio is selected so that the scaled
     * board fits within both available dimensions.</p>
     *
     * <p>A scale greater than one enlarges the board,
     * while a scale below one reduces its displayed size.</p>
     *
     * @param windowWidth the total window width
     * @param windowHeight the total window height
     * @param boardWidth the unscaled board width
     * @param boardHeight the unscaled board height
     * @param hudHeight the reserved HUD height
     * @param padding the padding at each window edge
     * @return the positive uniform scaling factor
     * @throws IllegalArgumentException if any required
     *         dimension, padding or calculated scale is invalid
     */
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

    /**
     * Returns the configured score font size.
     *
     * <p>The current implementation uses the same font
     * size in windowed and fullscreen modes. The display
     * mode parameter is retained in the method contract.</p>
     *
     * @param fullscreen whether fullscreen mode is active
     * @return the configured score font size in pixels
     */
    public static double scoreFontSize(
            boolean fullscreen) {

        return SCORE_FONT_SIZE;
    }

    /**
     * Returns the configured status font size.
     *
     * <p>The current implementation uses a fixed font
     * size regardless of the requested display mode.</p>
     *
     * @param fullscreen whether fullscreen mode is active
     * @return the configured status font size in pixels
     */
    public static double statusFontSize(
            boolean fullscreen) {

        return STATUS_FONT_SIZE;
    }

    /**
     * Requires a finite numerical value greater than zero.
     *
     * @param value the value to validate
     * @param name the descriptive name used in error messages
     * @throws IllegalArgumentException if the value is
     *         non-finite, zero or negative
     */
    private static void validatePositive(
            double value,
            String name) {

        if (!Double.isFinite(value) || value <= 0) {

            throw new IllegalArgumentException(
                    name + " must be finite and positive"
            );
        }
    }

    /**
     * Requires a finite numerical value that is not negative.
     *
     * @param value the value to validate
     * @param name the descriptive name used in error messages
     * @throws IllegalArgumentException if the value is
     *         non-finite or negative
     */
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