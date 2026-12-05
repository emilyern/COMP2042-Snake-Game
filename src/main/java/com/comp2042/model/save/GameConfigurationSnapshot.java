
package com.comp2042.model.save;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import java.util.Objects;

/**
 * F11 - Immutable configuration required to recreate a game.
 */
public record GameConfigurationSnapshot(

        GameMode mode,

        int width,

        int height,

        boolean powerUpsEnabled,

        boolean noBorder,

        double baseMovementRate,

        Difficulty difficulty,

        int levelNumber) {

    public GameConfigurationSnapshot {

        Objects.requireNonNull(
                mode,
                "Game mode must not be null"
        );

        if (width <= 0 || height <= 0) {

            throw new IllegalArgumentException(
                    "Board dimensions must be positive"
            );
        }

        if ((long) width * height > Integer.MAX_VALUE) {

            throw new IllegalArgumentException(
                    "Board dimensions are too large"
            );
        }

        if (!Double.isFinite(baseMovementRate)
                || baseMovementRate <= 0.0) {

            throw new IllegalArgumentException(
                    "Base movement rate must be finite and positive"
            );
        }

        switch (mode) {

            case ADVENTURE -> {

                if (levelNumber <= 0) {

                    throw new IllegalArgumentException(
                            "Adventure level must be positive"
                    );
                }
            }

            case ENDLESS -> {

                Objects.requireNonNull(
                        difficulty,
                        "Endless difficulty must not be null"
                );

                if (levelNumber != 0) {

                    throw new IllegalArgumentException(
                            "Endless games must not have a level number"
                    );
                }
            }
        }
    }

    public int boardCapacity() {

        return width * height;
    }

    public boolean isAdventure() {

        return mode == GameMode.ADVENTURE;
    }

    public boolean isEndless() {

        return mode == GameMode.ENDLESS;
    }
}
