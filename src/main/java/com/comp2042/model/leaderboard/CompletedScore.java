
package com.comp2042.model.leaderboard;

import java.time.Instant;
import java.util.Objects;

// F09 - Immutable result captured when gameplay finishes.
public record CompletedScore(
        LeaderboardCategory category,
        int score,
        int coinsCollected,
        Instant achievedAt) {

    public CompletedScore {

        Objects.requireNonNull(category);
        Objects.requireNonNull(achievedAt);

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

    public LeaderboardEntry toEntry(String playerName) {

        return new LeaderboardEntry(
                playerName,
                score,
                coinsCollected,
                achievedAt
        );
    }
}
