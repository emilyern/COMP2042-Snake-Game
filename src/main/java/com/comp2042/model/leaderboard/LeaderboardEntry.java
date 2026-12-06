package com.comp2042.model.leaderboard;

import java.time.Instant;
import java.util.Objects;

// F09 - Immutable high score record.

/**
 * Represents an immutable named leaderboard record.
 *
 * <p>Each entry contains the player's name, achieved
 * score, collected coin count and achievement timestamp.</p>
 *
 * <p>Player names are stripped of surrounding whitespace
 * and validated during construction. Scores and collected
 * coin counts must not be negative.</p>
 *
 * <p>Ranking and score qualification are handled by
 * {@link Leaderboard}, rather than by individual entries.</p>
 *
 * @param playerName the validated player name
 * @param score the accumulated score points
 * @param coinsCollected the number of collected coins
 * @param achievedAt the time at which the score was achieved
 * @see CompletedScore
 * @see Leaderboard
 */
public record LeaderboardEntry(
        String playerName,
        int score,
        int coinsCollected,
        Instant achievedAt) {

    /** Maximum permitted player name length. */
    public static final int MAX_NAME_LENGTH = 24;

    /**
     * Creates and validates a leaderboard entry.
     *
     * <p>Names are stripped of leading and trailing
     * whitespace before validation. A name must not be
     * blank, exceed the configured maximum length or
     * contain ISO control characters.</p>
     *
     * <p>Zero-score entries are valid records at this level,
     * but are rejected by leaderboard qualification rules.</p>
     *
     * @param playerName the player's name
     * @param score the non-negative score
     * @param coinsCollected the non-negative collected coin count
     * @param achievedAt the achievement timestamp
     * @throws NullPointerException if the player name
     *         or achievement time is null
     * @throws IllegalArgumentException if the name is invalid
     *         or either numerical result is negative
     */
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