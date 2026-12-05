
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

public final class CoinMarkerRenderer {

    private CoinMarkerRenderer() {
    }

    public static String markerFor(CoinType type) {

        return switch (type) {

            case SHIELD -> "S";

            case SLOW_MOTION -> "M";

            default -> "";
        };
    }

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
