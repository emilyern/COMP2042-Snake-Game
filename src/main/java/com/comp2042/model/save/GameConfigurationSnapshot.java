package com.comp2042.model.save;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import java.util.Objects;

/**
 * F11 - Immutable configuration required to recreate a game.
 *
 * <p>Captures the gameplay settings needed to reconstruct
 * the original game session, including board dimensions,
 * difficulty, game mode, power-up availability and base
 * movement behaviour.</p>
 *
 * <p>Adventure sessions require a positive level number.
 * Endless sessions require a difficulty profile and use
 * zero as their level number.</p>
 *
 * <p>This record stores the original configuration rather
 * than temporary changes caused by active power-ups.</p>
 *
 * @param mode the selected gameplay mode
 * @param width the board width in grid cells
 * @param height the board height in grid cells
 * @param powerUpsEnabled whether special coins are enabled
 * @param noBorder whether base border wrapping is enabled
 * @param baseMovementRate the original movement rate
 * @param difficulty the difficulty profile, required for Endless
 * @param levelNumber the Adventure level number, or zero for Endless
 * @see GameSnapshot
 * @see com.comp2042.model.GameConfig
 * @see com.comp2042.model.BoardStateRestorer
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

    /**
     * Creates and validates a saved game configuration.
     *
     * <p>The board dimensions and movement rate must be
     * positive. The board area must also fit within the
     * supported integer range.</p>
     *
     * @param mode the selected gameplay mode
     * @param width the positive board width
     * @param height the positive board height
     * @param powerUpsEnabled whether special coins are enabled
     * @param noBorder whether base border wrapping is enabled
     * @param baseMovementRate the positive, finite base movement rate
     * @param difficulty the difficulty profile
     * @param levelNumber the mode-specific level number
     * @throws NullPointerException if the mode is null or
     *         an Endless configuration has no difficulty
     * @throws IllegalArgumentException if the board dimensions,
     *         movement rate or mode-specific level number are invalid
     */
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

    /**
     * Calculates the total number of board cells.
     *
     * <p>This value represents the full board area,
     * including cells occupied by the snake and obstacles.</p>
     *
     * @return the board width multiplied by its height
     */
    public int boardCapacity() {

        return width * height;
    }

    /**
     * Determines whether the saved configuration belongs
     * to Adventure Mode.
     *
     * @return {@code true} for Adventure Mode
     */
    public boolean isAdventure() {

        return mode == GameMode.ADVENTURE;
    }

    /**
     * Determines whether the saved configuration belongs
     * to Endless Mode.
     *
     * @return {@code true} for Endless Mode
     */
    public boolean isEndless() {

        return mode == GameMode.ENDLESS;
    }
}