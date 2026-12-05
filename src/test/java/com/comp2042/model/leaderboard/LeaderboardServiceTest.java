
package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;

import com.comp2042.persistence.FileLeaderboardRepository;
import com.comp2042.persistence.LeaderboardRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Instant;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardServiceTest {

    private static final Instant TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    private static final LeaderboardCategory ENDLESS =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    private static final LeaderboardCategory ADVENTURE =
            LeaderboardCategory.adventure(1);

    @TempDir
    Path temporaryDirectory;

    private Path filePath;

    private FileLeaderboardRepository repository;

    private LeaderboardService service;

    @BeforeEach
    void setUp() {

        filePath =
                temporaryDirectory.resolve(
                        "leaderboard.tsv"
                );

        repository =
                new FileLeaderboardRepository(
                        filePath
                );

        service =
                new LeaderboardService(repository);
    }

    private CompletedScore result(
            LeaderboardCategory category,
            int score,
            int coins,
            long seconds) {

        return new CompletedScore(
                category,
                score,
                coins,
                TIME.plusSeconds(seconds)
        );
    }

    private void fillLeaderboard()
            throws IOException {

        for (int index = 1;
             index <= 10;
             index++) {

            assertTrue(
                    service.submit(
                            result(
                                    ENDLESS,
                                    index * 10,
                                    index,
                                    index
                            ),
                            "Player " + index
                    )
            );
        }
    }

    // =====================================================
    // Initial state
    // =====================================================

    // Test 1

    @Test
    void missingLeaderboardShouldReturnZeroHighScore()
            throws IOException {

        assertEquals(
                0,
                service.getHighScore(ENDLESS)
        );

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 2

    @Test
    void missingLeaderboardShouldReturnEmptyEntries()
            throws IOException {

        assertTrue(
                service.getEntries(ENDLESS)
                        .isEmpty()
        );
    }

    // =====================================================
    // Qualification
    // =====================================================

    // Test 3

    @Test
    void positiveScoreShouldQualifyForEmptyLeaderboard()
            throws IOException {

        assertTrue(
                service.qualifies(
                        result(
                                ENDLESS,
                                100,
                                10,
                                0
                        )
                )
        );

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 4

    @Test
    void zeroScoreShouldNotQualify()
            throws IOException {

        assertFalse(
                service.qualifies(
                        result(
                                ENDLESS,
                                0,
                                0,
                                0
                        )
                )
        );
    }

    // Test 5

    @Test
    void shouldRejectScoreOutsideTopTen()
            throws IOException {

        fillLeaderboard();

        assertFalse(
                service.qualifies(
                        result(
                                ENDLESS,
                                5,
                                1,
                                100
                        )
                )
        );
    }

    // Test 6

    @Test
    void shouldAcceptScoreAboveTopTenCutoff()
            throws IOException {

        fillLeaderboard();

        assertTrue(
                service.qualifies(
                        result(
                                ENDLESS,
                                500,
                                50,
                                100
                        )
                )
        );
    }

    // Test 7

    @Test
    void higherCoinCountShouldBreakQualificationTie()
            throws IOException {

        fillLeaderboard();

        assertTrue(
                service.qualifies(
                        result(
                                ENDLESS,
                                10,
                                2,
                                100
                        )
                )
        );
    }

    // Test 8

    @Test
    void qualificationShouldNotModifyExistingFile()
            throws IOException {

        fillLeaderboard();

        byte[] before =
                Files.readAllBytes(filePath);

        service.qualifies(
                result(
                        ENDLESS,
                        500,
                        50,
                        100
                )
        );

        assertArrayEquals(
                before,
                Files.readAllBytes(filePath)
        );
    }

    // =====================================================
    // Score submission
    // =====================================================

    // Test 9

    @Test
    void shouldPersistSubmittedScore()
            throws IOException {

        CompletedScore result =
                result(
                        ENDLESS,
                        150,
                        20,
                        0
                );

        assertTrue(
                service.submit(
                        result,
                        "Player One"
                )
        );

        assertTrue(
                Files.isRegularFile(filePath)
        );

        assertEquals(
                150,
                service.getHighScore(ENDLESS)
        );

        assertEquals(
                List.of(
                        result.toEntry("Player One")
                ),
                service.getEntries(ENDLESS)
        );
    }

    // Test 10

    @Test
    void submittedScoreShouldSurviveServiceRecreation()
            throws IOException {

        service.submit(
                result(
                        ENDLESS,
                        150,
                        20,
                        0
                ),
                "Player"
        );

        LeaderboardService restoredService =
                new LeaderboardService(
                        new FileLeaderboardRepository(
                                filePath
                        )
                );

        assertEquals(
                150,
                restoredService.getHighScore(
                        ENDLESS
                )
        );

        assertEquals(
                "Player",
                restoredService
                        .getEntries(ENDLESS)
                        .getFirst()
                        .playerName()
        );
    }

    // Test 11

    @Test
    void shouldPreservePreviousHighScores()
            throws IOException {

        service.submit(
                result(
                        ENDLESS,
                        100,
                        10,
                        0
                ),
                "First Player"
        );

        service.submit(
                result(
                        ENDLESS,
                        200,
                        20,
                        1
                ),
                "Second Player"
        );

        assertEquals(
                List.of(200, 100),
                service.getEntries(ENDLESS)
                        .stream()
                        .map(LeaderboardEntry::score)
                        .toList()
        );
    }

    // Test 12

    @Test
    void shouldReplaceLowestRankedScore()
            throws IOException {

        fillLeaderboard();

        service.submit(
                result(
                        ENDLESS,
                        500,
                        50,
                        100
                ),
                "Winner"
        );

        List<LeaderboardEntry> entries =
                service.getEntries(ENDLESS);

        assertEquals(10, entries.size());

        assertEquals(
                500,
                entries.getFirst().score()
        );

        assertEquals(
                20,
                entries.getLast().score()
        );
    }

    // Test 13

    @Test
    void shouldNotSaveRejectedScore()
            throws IOException {

        fillLeaderboard();

        byte[] before =
                Files.readAllBytes(filePath);

        assertFalse(
                service.submit(
                        result(
                                ENDLESS,
                                5,
                                1,
                                100
                        ),
                        "Low Score"
                )
        );

        assertArrayEquals(
                before,
                Files.readAllBytes(filePath)
        );
    }

    // Test 14

    @Test
    void zeroScoreSubmissionShouldNotCreateFile()
            throws IOException {

        assertFalse(
                service.submit(
                        result(
                                ENDLESS,
                                0,
                                0,
                                0
                        ),
                        "Player"
                )
        );

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 15

    @Test
    void invalidPlayerNameShouldNotCreateFile() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.submit(
                        result(
                                ENDLESS,
                                100,
                                10,
                                0
                        ),
                        " "
                )
        );

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 16

    @Test
    void shouldPreserveOriginalAchievementTime()
            throws IOException {

        CompletedScore completed =
                result(
                        ENDLESS,
                        200,
                        20,
                        60
                );

        service.submit(
                completed,
                "Player"
        );

        assertEquals(
                completed.achievedAt(),
                service.getEntries(ENDLESS)
                        .getFirst()
                        .achievedAt()
        );
    }

    // =====================================================
    // Category isolation
    // =====================================================

    // Test 17

    @Test
    void adventureAndEndlessShouldHaveSeparateHighScores()
            throws IOException {

        service.submit(
                result(
                        ADVENTURE,
                        150,
                        10,
                        0
                ),
                "Adventure Player"
        );

        service.submit(
                result(
                        ENDLESS,
                        300,
                        30,
                        1
                ),
                "Endless Player"
        );

        assertEquals(
                150,
                service.getHighScore(ADVENTURE)
        );

        assertEquals(
                300,
                service.getHighScore(ENDLESS)
        );
    }

    // Test 18

    @Test
    void adventureLevelsShouldRemainIndependent()
            throws IOException {

        LeaderboardCategory levelTwo =
                LeaderboardCategory.adventure(2);

        service.submit(
                result(
                        ADVENTURE,
                        100,
                        10,
                        0
                ),
                "Player"
        );

        service.submit(
                result(
                        levelTwo,
                        250,
                        20,
                        1
                ),
                "Player"
        );

        assertEquals(
                100,
                service.getHighScore(ADVENTURE)
        );

        assertEquals(
                250,
                service.getHighScore(levelTwo)
        );
    }

    // Test 19

    @Test
    void endlessDifficultiesShouldRemainIndependent()
            throws IOException {

        LeaderboardCategory easy =
                LeaderboardCategory.endless(
                        Difficulty.EASY
                );

        LeaderboardCategory hard =
                LeaderboardCategory.endless(
                        Difficulty.HARD
                );

        service.submit(
                result(
                        easy,
                        500,
                        50,
                        0
                ),
                "Player"
        );

        service.submit(
                result(
                        hard,
                        200,
                        20,
                        1
                ),
                "Player"
        );

        assertEquals(
                500,
                service.getHighScore(easy)
        );

        assertEquals(
                200,
                service.getHighScore(hard)
        );

        assertEquals(
                0,
                service.getHighScore(ENDLESS)
        );
    }

    // =====================================================
    // Error handling
    // =====================================================

    // Test 20

    @Test
    void corruptedLeaderboardShouldNotBeOverwritten()
            throws IOException {

        String corruptedContent =
                "INVALID_LEADERBOARD_FILE\n";

        Files.writeString(
                filePath,
                corruptedContent
        );

        assertThrows(
                IOException.class,
                () -> service.submit(
                        result(
                                ENDLESS,
                                100,
                                10,
                                0
                        ),
                        "Player"
                )
        );

        assertEquals(
                corruptedContent,
                Files.readString(filePath)
        );
    }

    // Test 21

    @Test
    void failedLoadShouldNotAttemptSaving() {

        AtomicInteger saveCalls =
                new AtomicInteger();

        LeaderboardRepository failingRepository =
                new LeaderboardRepository() {

                    @Override
                    public Leaderboard load()
                            throws IOException {

                        throw new IOException(
                                "Unable to load leaderboard"
                        );
                    }

                    @Override
                    public void save(
                            Leaderboard leaderboard) {

                        saveCalls.incrementAndGet();
                    }
                };

        LeaderboardService failingService =
                new LeaderboardService(
                        failingRepository
                );

        assertThrows(
                IOException.class,
                () -> failingService.submit(
                        result(
                                ENDLESS,
                                100,
                                10,
                                0
                        ),
                        "Player"
                )
        );

        assertEquals(
                0,
                saveCalls.get()
        );
    }

    // Test 22

    @Test
    void failedSaveShouldPropagateException() {

        LeaderboardRepository failingRepository =
                new LeaderboardRepository() {

                    @Override
                    public Leaderboard load() {

                        return new Leaderboard();
                    }

                    @Override
                    public void save(
                            Leaderboard leaderboard)
                            throws IOException {

                        throw new IOException(
                                "Unable to save leaderboard"
                        );
                    }
                };

        LeaderboardService failingService =
                new LeaderboardService(
                        failingRepository
                );

        IOException exception =
                assertThrows(
                        IOException.class,
                        () -> failingService.submit(
                                result(
                                        ENDLESS,
                                        100,
                                        10,
                                        0
                                ),
                                "Player"
                        )
                );

        assertEquals(
                "Unable to save leaderboard",
                exception.getMessage()
        );
    }

    // Test 23

    @Test
    void failedHighScoreLoadShouldPropagateException()
            throws IOException {

        Files.writeString(
                filePath,
                "INVALID_HEADER\n"
        );

        assertThrows(
                IOException.class,
                () -> service.getHighScore(ENDLESS)
        );
    }

    // =====================================================
    // Validation
    // =====================================================

    // Test 24

    @Test
    void shouldRejectNullRepository() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardService(null)
        );
    }

    // Test 25

    @Test
    void shouldRejectNullCompletedScore() {

        assertThrows(
                NullPointerException.class,
                () -> service.qualifies(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> service.submit(
                        null,
                        "Player"
                )
        );
    }

    // Test 26

    @Test
    void shouldRejectNullCategory() {

        assertThrows(
                NullPointerException.class,
                () -> service.getHighScore(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> service.getEntries(null)
        );
    }

    // Test 27

    @Test
    void returnedEntriesShouldBeImmutable()
            throws IOException {

        service.submit(
                result(
                        ENDLESS,
                        100,
                        10,
                        0
                ),
                "Player"
        );

        List<LeaderboardEntry> entries =
                service.getEntries(ENDLESS);

        assertThrows(
                UnsupportedOperationException.class,
                entries::clear
        );

        assertEquals(
                1,
                service.getEntries(ENDLESS).size()
        );
    }
}
