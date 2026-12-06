package com.comp2042.model.leaderboard;

import java.time.Instant;
import java.util.Objects;

// F09 - Immutable result captured when gameplay finishes.

/**
 * Represents the immutable result of a completed gameplay session.
 *
 * <p>The result captures the leaderboard category, final score,
 * collected coin count and achievement timestamp before the
 * player enters a name for leaderboard submission.</p>
 *
 * <p>Separating completed gameplay results from named leaderboard
 * entries allows qualification to be checked before requesting
 * the player's name.</p>
 *
 * @param category the leaderboard category for the completed game
 * @param score the final accumulated score
 * @param coinsCollected the number of collected coins
 * @param achievedAt the time at which the result was achieved
 * @see LeaderboardEntry
 * @see LeaderboardService
 */
public record CompletedScore(
        LeaderboardCategory category,
        int score,
        int coinsCollected,
        Instant achievedAt) {

    /**
     * Creates and validates a completed gameplay result.
     *
     * @param category the leaderboard category
     * @param score the non-negative final score
     * @param coinsCollected the non-negative collected coin count
     * @param achievedAt the achievement timestamp
     * @throws NullPointerException if the category or
     *         achievement time is null
     * @throws IllegalArgumentException if the score or
     *         collected coin count is negative
     */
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

    /**
     * Converts this completed result into a named
     * leaderboard entry.
     *
     * <p>The original score, collected coin count and
     * achievement timestamp are retained. Player name
     * validation is delegated to {@link LeaderboardEntry}.</p>
     *
     * @param playerName the name associated with the result
     * @return a new leaderboard entry representing this result
     * @throws NullPointerException if the player name is null
     * @throws IllegalArgumentException if the player name
     *         fails leaderboard entry validation
     */
    public LeaderboardEntry toEntry(String playerName) {

        return new LeaderboardEntry(
                playerName,
                score,
                coinsCollected,
                achievedAt
        );
    }
}