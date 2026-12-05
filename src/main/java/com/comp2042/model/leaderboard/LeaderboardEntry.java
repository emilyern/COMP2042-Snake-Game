
package com.comp2042.model.leaderboard;

import java.time.Instant;
import java.util.Objects;

// F09 - Immutable high score record.
public record LeaderboardEntry(
        String playerName,
        int score,
        int coinsCollected,
        Instant achievedAt) {

    public static final int MAX_NAME_LENGTH = 24;

    public LeaderboardEntry {

        Objects.requireNonNull(
                playerName,
                "Player name must not be null"
        );

        Objects.requireNonNull(
                achievedAt,
                "Achievement time must not be null"
        );

        playerName = playerName.strip();

        if (playerName.isBlank()) {

            throw new IllegalArgumentException(
                    "Player name must not be blank"
            );
        }

        if (playerName.length() > MAX_NAME_LENGTH) {

            throw new IllegalArgumentException(
                    "Player name must not exceed "
                            + MAX_NAME_LENGTH
                            + " characters"
            );
        }

        if (playerName.codePoints()
                .anyMatch(Character::isISOControl)) {

            throw new IllegalArgumentException(
                    "Player name contains invalid characters"
            );
        }

        if (score < 0) {

            throw new IllegalArgumentException(
                    "Score must not be negative"
            );
        }

        if (coinsCollected < 0) {

            throw new IllegalArgumentException(
                    "Collected coin count must not be negative"
            );
        }
    }
}
