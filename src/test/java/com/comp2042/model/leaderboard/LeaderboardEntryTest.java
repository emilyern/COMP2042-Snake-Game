
package com.comp2042.model.leaderboard;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardEntryTest {

    private static final Instant TIME =
            Instant.parse(
                    "2026-12-06T10:00:00Z"
            );

    // Test 1

    @Test
    void shouldCreateValidLeaderboardEntry() {

        LeaderboardEntry entry =
                new LeaderboardEntry(
                        "Player One",
                        150,
                        20,
                        TIME
                );

        assertEquals(
                "Player One",
                entry.playerName()
        );

        assertEquals(150, entry.score());

        assertEquals(20, entry.coinsCollected());

        assertEquals(TIME, entry.achievedAt());
    }

    // Test 2

    @Test
    void shouldRemoveSurroundingWhitespace() {

        LeaderboardEntry entry =
                new LeaderboardEntry(
                        "  Player One  ",
                        100,
                        10,
                        TIME
                );

        assertEquals(
                "Player One",
                entry.playerName()
        );
    }

    // Test 3

    @Test
    void shouldRejectNullPlayerName() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardEntry(
                        null,
                        100,
                        10,
                        TIME
                )
        );
    }

    // Test 4

    @Test
    void shouldRejectBlankPlayerName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(
                        "",
                        100,
                        10,
                        TIME
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(
                        "   ",
                        100,
                        10,
                        TIME
                )
        );
    }

    // Test 5

    @Test
    void shouldAcceptMaximumNameLength() {

        String name = "A".repeat(
                LeaderboardEntry.MAX_NAME_LENGTH
        );

        LeaderboardEntry entry =
                new LeaderboardEntry(
                        name,
                        100,
                        10,
                        TIME
                );

        assertEquals(
                name,
                entry.playerName()
        );
    }

    // Test 6

    @Test
    void shouldRejectExcessiveNameLength() {

        String name = "A".repeat(
                LeaderboardEntry.MAX_NAME_LENGTH + 1
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(
                        name,
                        100,
                        10,
                        TIME
                )
        );
    }

    // Test 7

    @Test
    void shouldRejectControlCharactersInName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(
                        "Player\nOne",
                        100,
                        10,
                        TIME
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(
                        "Player\tOne",
                        100,
                        10,
                        TIME
                )
        );
    }

    // Test 8

    @Test
    void shouldRejectNegativeScore() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(
                        "Player",
                        -1,
                        10,
                        TIME
                )
        );
    }

    // Test 9

    @Test
    void shouldRejectNegativeCoinCount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardEntry(
                        "Player",
                        100,
                        -1,
                        TIME
                )
        );
    }

    // Test 10

    @Test
    void shouldRejectNullAchievementTime() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardEntry(
                        "Player",
                        100,
                        10,
                        null
                )
        );
    }

    // Test 11

    @Test
    void shouldAcceptZeroScoreAndCoins() {

        LeaderboardEntry entry =
                new LeaderboardEntry(
                        "Player",
                        0,
                        0,
                        TIME
                );

        assertEquals(0, entry.score());

        assertEquals(0, entry.coinsCollected());
    }

    // Test 12

    @Test
    void identicalEntriesShouldBeEqual() {

        LeaderboardEntry first =
                new LeaderboardEntry(
                        "Player",
                        100,
                        10,
                        TIME
                );

        LeaderboardEntry second =
                new LeaderboardEntry(
                        "Player",
                        100,
                        10,
                        TIME
                );

        assertEquals(first, second);

        assertEquals(
                first.hashCode(),
                second.hashCode()
        );
    }
}
