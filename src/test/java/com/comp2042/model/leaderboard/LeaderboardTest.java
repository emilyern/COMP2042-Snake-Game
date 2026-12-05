
package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardTest {

    private static final Instant TIME =
            Instant.parse(
                    "2026-12-06T10:00:00Z"
            );

    private static final LeaderboardCategory ENDLESS =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    private static final LeaderboardCategory ADVENTURE =
            LeaderboardCategory.adventure(1);

    private Leaderboard leaderboard;

    @BeforeEach
    void setUp() {

        leaderboard = new Leaderboard();
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private LeaderboardEntry entry(
            String name,
            int score,
            int coins,
            long seconds) {

        return new LeaderboardEntry(
                name,
                score,
                coins,
                TIME.plusSeconds(seconds)
        );
    }

    private void fillLeaderboard(
            LeaderboardCategory category) {

        for (int index = 1;
             index <= Leaderboard.MAX_ENTRIES;
             index++) {

            leaderboard.recordScore(
                    category,
                    entry(
                            "Player " + index,
                            index * 10,
                            index,
                            index
                    )
            );
        }
    }

    // =====================================================
    // Initial state
    // =====================================================

    // Test 1

    @Test
    void newLeaderboardShouldBeEmpty() {

        assertTrue(
                leaderboard.isEmpty(ENDLESS)
        );

        assertTrue(
                leaderboard.isEmpty(ADVENTURE)
        );

        assertTrue(
                leaderboard.snapshot().isEmpty()
        );
    }

    // Test 2

    @Test
    void emptyLeaderboardShouldReturnZeroHighScore() {

        assertEquals(
                0,
                leaderboard.getHighScore(ENDLESS)
        );
    }

    // Test 3

    @Test
    void emptyLeaderboardShouldReturnZeroEntryCount() {

        assertEquals(
                0,
                leaderboard.getEntryCount(ENDLESS)
        );
    }

    // =====================================================
    // Score recording
    // =====================================================

    // Test 4

    @Test
    void shouldRecordFirstHighScore() {

        LeaderboardEntry record =
                entry(
                        "Player",
                        100,
                        10,
                        0
                );

        assertTrue(
                leaderboard.recordScore(
                        ENDLESS,
                        record
                )
        );

        assertEquals(
                100,
                leaderboard.getHighScore(ENDLESS)
        );

        assertEquals(
                List.of(record),
                leaderboard.getEntries(ENDLESS)
        );
    }

    // Test 5

    @Test
    void shouldRejectZeroScore() {

        LeaderboardEntry record =
                entry(
                        "Player",
                        0,
                        0,
                        0
                );

        assertFalse(
                leaderboard.qualifies(
                        ENDLESS,
                        record
                )
        );

        assertFalse(
                leaderboard.recordScore(
                        ENDLESS,
                        record
                )
        );

        assertTrue(
                leaderboard.isEmpty(ENDLESS)
        );
    }

    // =====================================================
    // Ranking
    // =====================================================

    // Test 6

    @Test
    void shouldRankHighestScoreFirst() {

        leaderboard.recordScore(
                ENDLESS,
                entry("A", 50, 5, 0)
        );

        leaderboard.recordScore(
                ENDLESS,
                entry("B", 200, 20, 1)
        );

        leaderboard.recordScore(
                ENDLESS,
                entry("C", 100, 10, 2)
        );

        List<LeaderboardEntry> entries =
                leaderboard.getEntries(ENDLESS);

        assertEquals(
                List.of(200, 100, 50),
                entries.stream()
                        .map(LeaderboardEntry::score)
                        .toList()
        );
    }

    // Test 7

    @Test
    void higherCoinCountShouldBreakScoreTie() {

        LeaderboardEntry first =
                entry("A", 100, 10, 0);

        LeaderboardEntry second =
                entry("B", 100, 20, 1);

        leaderboard.recordScore(
                ENDLESS,
                first
        );

        leaderboard.recordScore(
                ENDLESS,
                second
        );

        assertEquals(
                List.of(second, first),
                leaderboard.getEntries(ENDLESS)
        );
    }

    // Test 8

    @Test
    void earlierAchievementShouldBreakRemainingTie() {

        LeaderboardEntry later =
                entry("A", 100, 10, 20);

        LeaderboardEntry earlier =
                entry("B", 100, 10, 5);

        leaderboard.recordScore(
                ENDLESS,
                later
        );

        leaderboard.recordScore(
                ENDLESS,
                earlier
        );

        assertEquals(
                List.of(earlier, later),
                leaderboard.getEntries(ENDLESS)
        );
    }

    // Test 9

    @Test
    void scoreShouldTakePriorityOverCoinCount() {

        LeaderboardEntry higherScore =
                entry("A", 150, 10, 0);

        LeaderboardEntry moreCoins =
                entry("B", 100, 20, 1);

        leaderboard.recordScore(
                ENDLESS,
                moreCoins
        );

        leaderboard.recordScore(
                ENDLESS,
                higherScore
        );

        assertEquals(
                higherScore,
                leaderboard.getEntries(ENDLESS)
                        .getFirst()
        );
    }

    // =====================================================
    // Top 10 limit
    // =====================================================

    // Test 10

    @Test
    void shouldRetainOnlyTopTenEntries() {

        for (int index = 1;
             index <= 20;
             index++) {

            leaderboard.recordScore(
                    ENDLESS,
                    entry(
                            "Player " + index,
                            index * 10,
                            index,
                            index
                    )
            );
        }

        List<LeaderboardEntry> entries =
                leaderboard.getEntries(ENDLESS);

        assertEquals(
                10,
                entries.size()
        );

        assertEquals(
                200,
                entries.getFirst().score()
        );

        assertEquals(
                110,
                entries.getLast().score()
        );
    }

    // Test 11

    @Test
    void shouldRejectScoreBelowTopTen() {

        fillLeaderboard(ENDLESS);

        LeaderboardEntry lowScore =
                entry("Low", 5, 1, 100);

        assertFalse(
                leaderboard.qualifies(
                        ENDLESS,
                        lowScore
                )
        );

        assertFalse(
                leaderboard.recordScore(
                        ENDLESS,
                        lowScore
                )
        );

        assertEquals(
                10,
                leaderboard.getEntryCount(ENDLESS)
        );
    }

    // Test 12

    @Test
    void shouldReplaceLowestRankedEntry() {

        fillLeaderboard(ENDLESS);

        LeaderboardEntry newHighScore =
                entry("Winner", 500, 40, 100);

        assertTrue(
                leaderboard.recordScore(
                        ENDLESS,
                        newHighScore
                )
        );

        List<LeaderboardEntry> entries =
                leaderboard.getEntries(ENDLESS);

        assertEquals(
                10,
                entries.size()
        );

        assertEquals(
                newHighScore,
                entries.getFirst()
        );

        assertEquals(
                20,
                entries.getLast().score()
        );
    }

    // Test 13

    @Test
    void betterCoinCountShouldQualifyAtCutoff() {

        fillLeaderboard(ENDLESS);

        LeaderboardEntry candidate =
                entry("New Player", 10, 2, 100);

        assertTrue(
                leaderboard.qualifies(
                        ENDLESS,
                        candidate
                )
        );

        assertTrue(
                leaderboard.recordScore(
                        ENDLESS,
                        candidate
                )
        );

        assertEquals(
                candidate,
                leaderboard.getEntries(ENDLESS)
                        .getLast()
        );
    }

    // Test 14

    @Test
    void identicalRankingShouldNotDisplaceExistingEntry() {

        fillLeaderboard(ENDLESS);

        LeaderboardEntry candidate =
                entry("New Player", 10, 1, 1);

        assertFalse(
                leaderboard.qualifies(
                        ENDLESS,
                        candidate
                )
        );

        assertFalse(
                leaderboard.recordScore(
                        ENDLESS,
                        candidate
                )
        );
    }

    // Test 15

    @Test
    void qualificationShouldNotModifyLeaderboard() {

        fillLeaderboard(ENDLESS);

        List<LeaderboardEntry> before =
                leaderboard.getEntries(ENDLESS);

        assertTrue(
                leaderboard.qualifies(
                        ENDLESS,
                        entry("Candidate", 500, 40, 100)
                )
        );

        assertEquals(
                before,
                leaderboard.getEntries(ENDLESS)
        );
    }

    // =====================================================
    // Category isolation
    // =====================================================

    // Test 16

    @Test
    void adventureAndEndlessShouldHaveSeparateRankings() {

        leaderboard.recordScore(
                ADVENTURE,
                entry("Adventure Player", 150, 10, 0)
        );

        leaderboard.recordScore(
                ENDLESS,
                entry("Endless Player", 300, 30, 1)
        );

        assertEquals(
                150,
                leaderboard.getHighScore(ADVENTURE)
        );

        assertEquals(
                300,
                leaderboard.getHighScore(ENDLESS)
        );

        assertEquals(
                1,
                leaderboard.getEntryCount(ADVENTURE)
        );

        assertEquals(
                1,
                leaderboard.getEntryCount(ENDLESS)
        );
    }

    // Test 17

    @Test
    void adventureLevelsShouldHaveSeparateHighScores() {

        LeaderboardCategory levelOne =
                LeaderboardCategory.adventure(1);

        LeaderboardCategory levelTwo =
                LeaderboardCategory.adventure(2);

        leaderboard.recordScore(
                levelOne,
                entry("Player", 100, 10, 0)
        );

        leaderboard.recordScore(
                levelTwo,
                entry("Player", 250, 20, 1)
        );

        assertEquals(
                100,
                leaderboard.getHighScore(levelOne)
        );

        assertEquals(
                250,
                leaderboard.getHighScore(levelTwo)
        );
    }

    // Test 18

    @Test
    void endlessDifficultiesShouldHaveSeparateHighScores() {

        LeaderboardCategory easy =
                LeaderboardCategory.endless(
                        Difficulty.EASY
                );

        LeaderboardCategory hard =
                LeaderboardCategory.endless(
                        Difficulty.HARD
                );

        leaderboard.recordScore(
                easy,
                entry("Player", 500, 60, 0)
        );

        leaderboard.recordScore(
                hard,
                entry("Player", 200, 20, 1)
        );

        assertEquals(
                500,
                leaderboard.getHighScore(easy)
        );

        assertEquals(
                200,
                leaderboard.getHighScore(hard)
        );
    }

    // Test 19

    @Test
    void eachCategoryShouldHaveIndependentEntryLimit() {

        fillLeaderboard(ENDLESS);

        fillLeaderboard(ADVENTURE);

        assertEquals(
                10,
                leaderboard.getEntryCount(ENDLESS)
        );

        assertEquals(
                10,
                leaderboard.getEntryCount(ADVENTURE)
        );

        assertEquals(
                2,
                leaderboard.snapshot().size()
        );
    }

    // =====================================================
    // Encapsulation
    // =====================================================

    // Test 20

    @Test
    void returnedEntriesShouldBeImmutable() {

        fillLeaderboard(ENDLESS);

        List<LeaderboardEntry> entries =
                leaderboard.getEntries(ENDLESS);

        assertThrows(
                UnsupportedOperationException.class,
                entries::clear
        );

        assertEquals(
                10,
                leaderboard.getEntryCount(ENDLESS)
        );
    }

    // Test 21

    @Test
    void snapshotMapShouldBeImmutable() {

        fillLeaderboard(ENDLESS);

        Map<
                LeaderboardCategory,
                List<LeaderboardEntry>
                > snapshot = leaderboard.snapshot();

        assertThrows(
                UnsupportedOperationException.class,
                snapshot::clear
        );
    }

    // Test 22

    @Test
    void snapshotEntriesShouldBeImmutable() {

        fillLeaderboard(ENDLESS);

        Map<
                LeaderboardCategory,
                List<LeaderboardEntry>
                > snapshot = leaderboard.snapshot();

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.get(ENDLESS).clear()
        );
    }

    // Test 23

    @Test
    void previousSnapshotShouldRemainUnchanged() {

        leaderboard.recordScore(
                ENDLESS,
                entry("First", 100, 10, 0)
        );

        Map<
                LeaderboardCategory,
                List<LeaderboardEntry>
                > snapshot = leaderboard.snapshot();

        leaderboard.recordScore(
                ENDLESS,
                entry("Second", 200, 20, 1)
        );

        assertEquals(
                1,
                snapshot.get(ENDLESS).size()
        );

        assertEquals(
                2,
                leaderboard.getEntryCount(ENDLESS)
        );
    }

    // =====================================================
    // Clearing records
    // =====================================================

    // Test 24

    @Test
    void shouldClearOnlySelectedCategory() {

        fillLeaderboard(ENDLESS);

        fillLeaderboard(ADVENTURE);

        leaderboard.clear(ENDLESS);

        assertTrue(
                leaderboard.isEmpty(ENDLESS)
        );

        assertEquals(
                0,
                leaderboard.getHighScore(ENDLESS)
        );

        assertEquals(
                10,
                leaderboard.getEntryCount(ADVENTURE)
        );
    }

    // Test 25

    @Test
    void shouldClearAllCategories() {

        fillLeaderboard(ENDLESS);

        fillLeaderboard(ADVENTURE);

        leaderboard.clearAll();

        assertTrue(
                leaderboard.snapshot().isEmpty()
        );

        assertTrue(
                leaderboard.isEmpty(ENDLESS)
        );

        assertTrue(
                leaderboard.isEmpty(ADVENTURE)
        );
    }

    // Test 26

    @Test
    void clearingUnknownCategoryShouldBeSafe() {

        assertDoesNotThrow(
                () -> leaderboard.clear(ENDLESS)
        );

        assertTrue(
                leaderboard.snapshot().isEmpty()
        );
    }

    // =====================================================
    // Validation
    // =====================================================

    // Test 27

    @Test
    void shouldRejectNullCategory() {

        LeaderboardEntry record =
                entry("Player", 100, 10, 0);

        assertThrows(
                NullPointerException.class,
                () -> leaderboard.recordScore(
                        null,
                        record
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> leaderboard.getEntries(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> leaderboard.clear(null)
        );
    }

    // Test 28

    @Test
    void shouldRejectNullEntry() {

        assertThrows(
                NullPointerException.class,
                () -> leaderboard.recordScore(
                        ENDLESS,
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> leaderboard.qualifies(
                        ENDLESS,
                        null
                )
        );
    }
}
