package com.comp2042.view;

import com.comp2042.model.powerup.CoinType;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

// F06 - Identify additional power-ups while
// preserving existing coin artwork.

/**
 * Provides graphical identification markers for special coins.
 *
 * <p>Shield and Slow Motion Coins can be identified
 * using letter markers drawn over their existing artwork.
 * Other coin types do not receive additional markers.</p>
 *
 * <p>The original graphics context state is preserved
 * when drawing a marker, preventing marker-specific
 * styles from affecting subsequent rendering operations.</p>
 *
 * @see CoinType
 */
public final class CoinMarkerRenderer {

    /**
     * Prevents instantiation of this utility class.
     */
    private CoinMarkerRenderer() {
    }

    /**
     * Returns the identification marker for a coin type.
     *
     * @param type the coin type to identify
     * @return S for Shield, M for Slow Motion,
     *         or an empty string for other coin types
     * @throws NullPointerException if the coin type is null
     */
    public static String markerFor(CoinType type) {

        return switch (type) {

            case SHIELD -> "S";

            case SLOW_MOTION -> "M";

            default -> "";
        };
    }

    /**
     * Draws a centred identification marker over a coin.
     *
     * <p>The marker consists of a dark circular background
     * and a white identification letter. Its dimensions
     * are proportional to the supplied coin size.</p>
     *
     * <p>No marker is drawn for unsupported coin types
     * or non-positive sizes.</p>
     *
     * <p>The graphics context is saved before drawing
     * and restored in a finally block to preserve its
     * previous rendering settings.</p>
     *
     * @param gc the graphics context used for drawing
     * @param type the coin type being displayed
     * @param x the horizontal position of the coin
     * @param y the vertical position of the coin
     * @param size the displayed coin size in pixels
     * @throws NullPointerException if the coin type is null,
     *         or the graphics context is null when drawing is required
     */
    public static void draw(
            GraphicsContext gc,
            CoinType type,
            double x,
            double y,
            double size) {

        String marker =
                markerFor(type);

        // Original coin types remain unchanged.

        if (marker.isEmpty() || size <= 0) {

            return;
        }

        double centerX =
                x + size / 2.0;

        double centerY =
                y + size / 2.0;

        double diameter =
                size * 0.80;

        // Preserve the existing graphics state.

        gc.save();

        try {

            gc.setFill(
                    Color.rgb(20, 30, 24, 0.85)
            );

            gc.fillOval(
                    centerX - diameter / 2.0,
                    centerY - diameter / 2.0,
                    diameter,
                    diameter
            );

            gc.setFill(Color.WHITE);

            gc.setFont(
                    Font.font(
                            "Arial",
                            FontWeight.BOLD,
                            Math.max(1.0, size * 0.55)
                    )
            );

            gc.setTextAlign(
                    TextAlignment.CENTER
            );

            gc.setTextBaseline(
                    VPos.CENTER
            );

            gc.fillText(
                    marker,
                    centerX,
                    centerY
            );

        } finally {

            gc.restore();
        }
    }
}