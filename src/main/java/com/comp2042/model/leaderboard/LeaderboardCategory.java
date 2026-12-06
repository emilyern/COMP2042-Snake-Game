package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import java.util.Objects;

// F09 - Separate leaderboard records by game mode.

/**
 * Identifies an independent leaderboard ranking category.
 *
 * <p>Adventure rankings are separated by level number,
 * while Endless rankings are separated by difficulty.</p>
 *
 * <p>Using an immutable record provides value-based equality,
 * allowing categories with equivalent settings to be used
 * as equivalent keys in leaderboard maps.</p>
 *
 * <p>Adventure categories must not contain a difficulty
 * profile. Endless categories must contain a difficulty
 * and use zero as their level number.</p>
 *
 * @param mode the associated gameplay mode
 * @param difficulty the Endless difficulty, or null for Adventure
 * @param levelNumber the positive Adventure level number,
 *                    or zero for Endless
 * @see Leaderboard
 * @see LeaderboardCategories
 * @see GameMode
 * @see Difficulty
 */
public record LeaderboardCategory(
        GameMode mode,
        Difficulty difficulty,
        int levelNumber) {

    /**
     * Creates and validates a leaderboard category.
     *
     * <p>Validation enforces the required combination
     * of mode, difficulty and level number. Adventure
     * level numbers must be positive; this constructor
     * does not check the upper limit of configured levels.</p>
     *
     * @param mode the gameplay mode
     * @param difficulty the Endless difficulty profile
     * @param levelNumber the mode-specific level number
     * @throws NullPointerException if the mode is null
     *         or an Endless difficulty is missing
     * @throws IllegalArgumentException if the supplied
     *         mode-specific properties are incompatible
     */
    public LeaderboardCategory {

        Objects.requireNonNull(
                mode,
                "Game mode must not be null"
        );

        switch (mode) {

            case ADVENTURE -> {

                if (levelNumber < 1) {

                    throw new IllegalArgumentException(
                            "Adventure level must be positive"
                    );
                }

                if (difficulty != null) {

                    throw new IllegalArgumentException(
                            "Adventure rankings do not use difficulty"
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
                            "Endless rankings do not use level numbers"
                    );
                }
            }
        }
    }

    /**
     * Creates a leaderboard category for an Adventure level.
     *
     * @param levelNumber the positive Adventure level number
     * @return the corresponding Adventure leaderboard category
     * @throws IllegalArgumentException if the level number
     *         is zero or negative
     */
    public static LeaderboardCategory adventure(
            int levelNumber) {

        return new LeaderboardCategory(
                GameMode.ADVENTURE,
                null,
                levelNumber
        );
    }

    /**
     * Creates a leaderboard category for an Endless difficulty.
     *
     * @param difficulty the selected Endless difficulty
     * @return the corresponding Endless leaderboard category
     * @throws NullPointerException if the difficulty is null
     */
    public static LeaderboardCategory endless(
            Difficulty difficulty) {

        return new LeaderboardCategory(
                GameMode.ENDLESS,
                difficulty,
                0
        );
    }

    /**
     * Returns the user-facing name of the category.
     *
     * <p>Adventure category names include the level number.
     * Endless category names include the selected
     * difficulty name.</p>
     *
     * @return the formatted category display name
     */
    public String getDisplayName() {

        return switch (mode) {

            case ADVENTURE ->
                    "Adventure - Level " + levelNumber;

            case ENDLESS ->
                    "Endless - " + switch (difficulty) {

                        case EASY -> "Easy";

                        case NORMAL -> "Normal";

                        case HARD -> "Hard";
                    };
        };
    }
}