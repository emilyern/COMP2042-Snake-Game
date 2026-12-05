
package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class CompletedScoreTest {

    private static final Instant TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    private static final LeaderboardCategory CATEGORY =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    // Test 1

    @Test
    void shouldCaptureCompletedGameResult() {

        CompletedScore result =
                new CompletedScore(
                        CATEGORY,
                        150,
                        20,
                        TIME
                );

        assertEquals(CATEGORY, result.category());

        assertEquals(150, result.score());

        assertEquals(20, result.coinsCollected());

        assertEquals(TIME, result.achievedAt());
    }

    // Test 2

    @Test
    void shouldConvertCompletedResultToNamedEntry() {

        CompletedScore result =
                new CompletedScore(
                        CATEGORY,
                        150,
                        20,
                        TIME
                );

        LeaderboardEntry entry =
                result.toEntry("Player One");

        assertEquals(
                "Player One",
                entry.playerName()
        );

        assertEquals(150, entry.score());

        assertEquals(20, entry.coinsCollected());

        assertEquals(TIME, entry.achievedAt());
    }

    // Test 3

    @Test
    void shouldPreserveAchievementTimeWhenAddingName() {

        CompletedScore result =
                new CompletedScore(
                        CATEGORY,
                        100,
                        10,
                        TIME
                );

        LeaderboardEntry first =
                result.toEntry("Alice");

        LeaderboardEntry second =
                result.toEntry("Bob");

        assertEquals(
                first.achievedAt(),
                second.achievedAt()
        );

        assertEquals(
                TIME,
                second.achievedAt()
        );
    }

    // Test 4

    @Test
    void shouldAcceptZeroScore() {

        CompletedScore result =
                new CompletedScore(
                        CATEGORY,
                        0,
                        0,
                        TIME
                );

        assertEquals(0, result.score());

        assertEquals(0, result.coinsCollected());
    }

    // Test 5

    @Test
    void shouldRejectNegativeScore() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new CompletedScore(
                        CATEGORY,
                        -5,
                        0,
                        TIME
                )
        );
    }

    // Test 6

    @Test
    void shouldRejectNegativeCoinCount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new CompletedScore(
                        CATEGORY,
                        50,
                        -1,
                        TIME
                )
        );
    }

    // Test 7

    @Test
    void shouldRejectNullCategory() {

        assertThrows(
                NullPointerException.class,
                () -> new CompletedScore(
                        null,
                        50,
                        10,
                        TIME
                )
        );
    }

    // Test 8

    @Test
    void shouldRejectNullAchievementTime() {

        assertThrows(
                NullPointerException.class,
                () -> new CompletedScore(
                        CATEGORY,
                        50,
                        10,
                        null
                )
        );
    }

    // Test 9

    @Test
    void shouldRejectInvalidPlayerName() {

        CompletedScore result =
                new CompletedScore(
                        CATEGORY,
                        100,
                        10,
                        TIME
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> result.toEntry(" ")
        );

        assertThrows(
                NullPointerException.class,
                () -> result.toEntry(null)
        );
    }
}
