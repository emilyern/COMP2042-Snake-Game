
package com.comp2042.controller;

import com.comp2042.model.Difficulty;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;
import com.comp2042.model.leaderboard.LeaderboardService;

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

class LeaderboardSubmissionTest {

    private static final Instant TIME =
            Instant.parse(
                    "2026-12-06T10:00:00Z"
            );

    private static final LeaderboardCategory CATEGORY =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    @TempDir
    Path temporaryDirectory;

    private Path filePath;

    private FileLeaderboardRepository repository;

    private LeaderboardService service;

    private CompletedScore result;

    private LeaderboardSubmission submission;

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

        result =
                new CompletedScore(
                        CATEGORY,
                        150,
                        20,
                        TIME
                );

        submission =
                new LeaderboardSubmission(
                        result,
                        service
                );
    }

    private void fillLeaderboard()
            throws IOException {

        for (int index = 1;
             index <= Leaderboard.MAX_ENTRIES;
             index++) {

            CompletedScore higherScore =
                    new CompletedScore(
                            CATEGORY,
                            200 + index * 10,
                            30 + index,
                            TIME.plusSeconds(index)
                    );

            assertTrue(
                    service.submit(
                            higherScore,
                            "Player " + index
                    )
            );
        }
    }

    // Test 1

    @Test
    void shouldExposeOriginalCompletedScore() {

        assertSame(
                result,
                submission.getResult()
        );
    }

    // Test 2

    @Test
    void newSubmissionShouldNotBeMarkedAsSubmitted() {

        assertFalse(
                submission.isSubmitted()
        );
    }

    // Test 3

    @Test
    void positiveScoreShouldQualifyForEmptyLeaderboard()
            throws IOException {

        assertTrue(
                submission.qualifies()
        );

        assertFalse(
                submission.isSubmitted()
        );

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 4

    @Test
    void qualifyingScoreShouldBeSavedWithPlayerName()
            throws IOException {

        assertTrue(
                submission.submit("Player One")
        );

        assertTrue(
                submission.isSubmitted()
        );

        List<LeaderboardEntry> entries =
                service.getEntries(CATEGORY);

        assertEquals(
                List.of(
                        result.toEntry("Player One")
                ),
                entries
        );

        assertEquals(
                150,
                service.getHighScore(CATEGORY)
        );
    }

    // Test 5

    @Test
    void shouldPreserveOriginalCompletionTimestamp()
            throws IOException {

        submission.submit("Player");

        LeaderboardEntry saved =
                service.getEntries(CATEGORY)
                        .getFirst();

        assertEquals(
                TIME,
                saved.achievedAt()
        );

        assertEquals(
                20,
                saved.coinsCollected()
        );

        assertEquals(
                150,
                saved.score()
        );
    }

    // Test 6

    @Test
    void shouldRejectDuplicateSubmission()
            throws IOException {

        assertTrue(
                submission.submit("Player")
        );

        assertFalse(
                submission.submit("Player")
        );

        assertEquals(
                1,
                service.getEntries(CATEGORY)
                        .size()
        );
    }

    // Test 7

    @Test
    void changingNameShouldNotAllowDuplicateSubmission()
            throws IOException {

        assertTrue(
                submission.submit("First Name")
        );

        assertFalse(
                submission.submit("Second Name")
        );

        assertEquals(
                1,
                service.getEntries(CATEGORY)
                        .size()
        );

        assertEquals(
                "First Name",
                service.getEntries(CATEGORY)
                        .getFirst()
                        .playerName()
        );
    }

    // Test 8

    @Test
    void submittedResultShouldNoLongerQualify()
            throws IOException {

        assertTrue(
                submission.qualifies()
        );

        submission.submit("Player");

        assertFalse(
                submission.qualifies()
        );
    }

    // Test 9

    @Test
    void skippingSubmissionShouldNotCreateFile()
            throws IOException {

        assertTrue(
                submission.qualifies()
        );

        // No submission is performed when Skip is selected.

        assertFalse(
                submission.isSubmitted()
        );

        assertFalse(
                Files.exists(filePath)
        );

        assertTrue(
                service.getEntries(CATEGORY)
                        .isEmpty()
        );
    }

    // Test 10

    @Test
    void zeroScoreShouldNotQualifyOrBeSaved()
            throws IOException {

        CompletedScore zeroScore =
                new CompletedScore(
                        CATEGORY,
                        0,
                        0,
                        TIME
                );

        LeaderboardSubmission zeroSubmission =
                new LeaderboardSubmission(
                        zeroScore,
                        service
                );

        assertFalse(
                zeroSubmission.qualifies()
        );

        assertFalse(
                zeroSubmission.submit("Player")
        );

        assertFalse(
                zeroSubmission.isSubmitted()
        );

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 11

    @Test
    void scoreBelowTopTenShouldNotQualify()
            throws IOException {

        fillLeaderboard();

        assertFalse(
                submission.qualifies()
        );

        assertFalse(
                submission.submit("Player")
        );

        assertFalse(
                submission.isSubmitted()
        );

        assertEquals(
                10,
                service.getEntries(CATEGORY)
                        .size()
        );
    }

    // Test 12

    @Test
    void shouldRecheckQualificationBeforeSaving()
            throws IOException {

        assertTrue(
                submission.qualifies()
        );

        fillLeaderboard();

        assertFalse(
                submission.submit("Player")
        );

        assertFalse(
                submission.isSubmitted()
        );

        assertEquals(
                10,
                service.getEntries(CATEGORY)
                        .size()
        );
    }

    // Test 13

    @Test
    void invalidNameShouldAllowAnotherAttempt()
            throws IOException {

        assertThrows(
                IllegalArgumentException.class,
                () -> submission.submit("   ")
        );

        assertFalse(
                submission.isSubmitted()
        );

        assertFalse(
                Files.exists(filePath)
        );

        assertTrue(
                submission.submit("Valid Player")
        );

        assertTrue(
                submission.isSubmitted()
        );
    }

    // Test 14

    @Test
    void shouldTrimSurroundingWhitespaceFromName()
            throws IOException {

        submission.submit(
                "  Player One  "
        );

        assertEquals(
                "Player One",
                service.getEntries(CATEGORY)
                        .getFirst()
                        .playerName()
        );
    }

    // Test 15

    @Test
    void shouldAcceptUnicodePlayerNames()
            throws IOException {

        submission.submit("小明");

        assertEquals(
                "小明",
                service.getEntries(CATEGORY)
                        .getFirst()
                        .playerName()
        );
    }

    // Test 16

    @Test
    void oversizedNameShouldNotBeSaved() {

        String name =
                "A".repeat(
                        LeaderboardEntry.MAX_NAME_LENGTH + 1
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> submission.submit(name)
        );

        assertFalse(
                submission.isSubmitted()
        );

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 17

    @Test
    void failedSaveShouldAllowRetry()
            throws IOException {

        AtomicInteger attempts =
                new AtomicInteger();

        LeaderboardRepository retryRepository =
                new LeaderboardRepository() {

                    @Override
                    public Leaderboard load()
                            throws IOException {

                        return repository.load();
                    }

                    @Override
                    public void save(
                            Leaderboard leaderboard)
                            throws IOException {

                        if (attempts.incrementAndGet() == 1) {

                            throw new IOException(
                                    "Simulated save failure"
                            );
                        }

                        repository.save(leaderboard);
                    }
                };

        LeaderboardSubmission retrySubmission =
                new LeaderboardSubmission(
                        result,
                        new LeaderboardService(
                                retryRepository
                        )
                );

        assertThrows(
                IOException.class,
                () -> retrySubmission.submit("Player")
        );

        assertFalse(
                retrySubmission.isSubmitted()
        );

        assertTrue(
                retrySubmission.submit("Player")
        );

        assertTrue(
                retrySubmission.isSubmitted()
        );

        assertEquals(
                2,
                attempts.get()
        );

        assertEquals(
                1,
                service.getEntries(CATEGORY)
                        .size()
        );
    }

    // Test 18

    @Test
    void corruptedLeaderboardShouldNotBeOverwritten()
            throws IOException {

        String original =
                "INVALID_LEADERBOARD\n";

        Files.writeString(
                filePath,
                original
        );

        assertThrows(
                IOException.class,
                submission::qualifies
        );

        assertThrows(
                IOException.class,
                () -> submission.submit("Player")
        );

        assertFalse(
                submission.isSubmitted()
        );

        assertEquals(
                original,
                Files.readString(filePath)
        );
    }

    // Test 19

    @Test
    void adventureScoreShouldBeSavedInCorrectCategory()
            throws IOException {

        LeaderboardCategory adventure =
                LeaderboardCategory.adventure(2);

        CompletedScore adventureResult =
                new CompletedScore(
                        adventure,
                        200,
                        20,
                        TIME
                );

        LeaderboardSubmission adventureSubmission =
                new LeaderboardSubmission(
                        adventureResult,
                        service
                );

        assertTrue(
                adventureSubmission.submit("Player")
        );

        assertEquals(
                200,
                service.getHighScore(adventure)
        );

        assertEquals(
                0,
                service.getHighScore(CATEGORY)
        );
    }

    // Test 20

    @Test
    void separateAttemptsShouldAllowSeparateSubmissions()
            throws IOException {

        assertTrue(
                submission.submit("Player")
        );

        CompletedScore secondResult =
                new CompletedScore(
                        CATEGORY,
                        250,
                        30,
                        TIME.plusSeconds(100)
                );

        LeaderboardSubmission secondSubmission =
                new LeaderboardSubmission(
                        secondResult,
                        service
                );

        assertTrue(
                secondSubmission.submit("Player")
        );

        assertEquals(
                List.of(250, 150),
                service.getEntries(CATEGORY)
                        .stream()
                        .map(LeaderboardEntry::score)
                        .toList()
        );
    }

    // Test 21

    @Test
    void shouldRejectNullCompletedScore() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardSubmission(
                        null,
                        service
                )
        );
    }

    // Test 22

    @Test
    void shouldRejectNullLeaderboardService() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardSubmission(
                        result,
                        null
                )
        );
    }
}
