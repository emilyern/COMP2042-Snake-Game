
package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import java.util.Objects;

// F09 - Separate leaderboard records by game mode.
public record LeaderboardCategory(
        GameMode mode,
        Difficulty difficulty,
        int levelNumber) {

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

    public static LeaderboardCategory adventure(
            int levelNumber) {

        return new LeaderboardCategory(
                GameMode.ADVENTURE,
                null,
                levelNumber
        );
    }

    public static LeaderboardCategory endless(
            Difficulty difficulty) {

        return new LeaderboardCategory(
                GameMode.ENDLESS,
                difficulty,
                0
        );
    }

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
