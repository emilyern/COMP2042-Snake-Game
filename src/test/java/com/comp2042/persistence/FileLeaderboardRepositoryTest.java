
package com.comp2042.persistence;

import com.comp2042.model.Difficulty;

import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Instant;

import java.util.Base64;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FileLeaderboardRepositoryTest {

    private static final String HEADER =
            "SNAKE_LEADERBOARD_V1";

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

    private Leaderboard leaderboard;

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

        leaderboard =
                new Leaderboard();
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

    private void recordScore(
            LeaderboardCategory category,
            String name,
            int score,
            int coins,
            long seconds) {

        assertTrue(
                leaderboard.recordScore(
                        category,
                        entry(
                                name,
                                score,
                                coins,
                                seconds
                        )
                )
        );
    }

    private void writeRawFile(String content)
            throws IOException {

        Files.writeString(
                filePath,
                content,
                StandardCharsets.UTF_8
        );
    }

    private String encodeName(String name) {

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        name.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

    private String rawRecord(
            String mode,
            String difficulty,
            String level,
            String name,
            String score,
            String coins,
            String timestamp) {

        return String.join(
                "\t",
                mode,
                difficulty,
                level,
                encodeName(name),
                score,
                coins,
                timestamp
        );
    }

    private String validRecord() {

        return rawRecord(
                "ENDLESS",
                "NORMAL",
                "0",
                "Player",
                "100",
                "10",
                TIME.toString()
        );
    }

    // =====================================================
    // Default storage
    // =====================================================

    // Test 1

    @Test
    void shouldUseUserHomeDirectoryByDefault() {

        Path expected = Path.of(
                System.getProperty("user.home"),
                ".advanced-snake",
                "leaderboard.tsv"
        );

        assertEquals(
                expected,
                FileLeaderboardRepository.defaultFilePath()
        );
    }

    // Test 2

    @Test
    void defaultConstructorShouldUseDefaultFilePath() {

        FileLeaderboardRepository defaultRepository =
                new FileLeaderboardRepository();

        assertEquals(
                FileLeaderboardRepository
                        .defaultFilePath()
                        .toAbsolutePath()
                        .normalize(),
                defaultRepository.getFilePath()
        );
    }

    // Test 3

    @Test
    void shouldAcceptCustomStoragePath() {

        assertEquals(
                filePath.toAbsolutePath().normalize(),
                repository.getFilePath()
        );
    }

    // =====================================================
    // First launch
    // =====================================================

    // Test 4

    @Test
    void missingFileShouldReturnEmptyLeaderboard()
            throws IOException {

        assertFalse(
                Files.exists(filePath)
        );

        Leaderboard loaded =
                repository.load();

        assertTrue(
                loaded.snapshot().isEmpty()
        );

        assertEquals(
                0,
                loaded.getHighScore(ENDLESS)
        );

        assertEquals(
                0,
                loaded.getHighScore(ADVENTURE)
        );
    }

    // Test 5

    @Test
    void loadingMissingFileShouldNotCreateFile()
            throws IOException {

        repository.load();

        assertFalse(
                Files.exists(filePath)
        );
    }

    // Test 6

    @Test
    void missingParentDirectoryShouldReturnEmptyLeaderboard()
            throws IOException {

        Path nestedFile =
                temporaryDirectory
                        .resolve("missing")
                        .resolve("leaderboard.tsv");

        FileLeaderboardRepository nestedRepository =
                new FileLeaderboardRepository(
                        nestedFile
                );

        Leaderboard loaded =
                nestedRepository.load();

        assertTrue(
                loaded.snapshot().isEmpty()
        );

        assertFalse(
                Files.exists(
                        nestedFile.getParent()
                )
        );
    }

    // =====================================================
    // Save and load
    // =====================================================

    // Test 7

    @Test
    void shouldCreateLeaderboardFile()
            throws IOException {

        recordScore(
                ENDLESS,
                "Player",
                100,
                10,
                0
        );

        repository.save(leaderboard);

        assertTrue(
                Files.isRegularFile(filePath)
        );

        assertFalse(
                Files.readString(filePath).isBlank()
        );
    }

    // Test 8

    @Test
    void shouldSaveVersionedFileHeader()
            throws IOException {

        repository.save(leaderboard);

        List<String> lines =
                Files.readAllLines(filePath);

        assertEquals(
                HEADER,
                lines.getFirst()
        );
    }

    // Test 9

    @Test
    void shouldSaveAndLoadSingleEntry()
            throws IOException {

        LeaderboardEntry record =
                entry(
                        "Player",
                        150,
                        20,
                        0
                );

        leaderboard.recordScore(
                ENDLESS,
                record
        );

        repository.save(leaderboard);

        Leaderboard loaded =
                repository.load();

        assertEquals(
                List.of(record),
                loaded.getEntries(ENDLESS)
        );

        assertEquals(
                150,
                loaded.getHighScore(ENDLESS)
        );

        assertEquals(
                1,
                loaded.getEntryCount(ENDLESS)
        );
    }

    // Test 10

    @Test
    void shouldSaveAndLoadEmptyLeaderboard()
            throws IOException {

        repository.save(leaderboard);

        Leaderboard loaded =
                repository.load();

        assertTrue(
                loaded.snapshot().isEmpty()
        );

        assertEquals(
                List.of(HEADER),
                Files.readAllLines(filePath)
        );
    }

    // Test 11

    @Test
    void shouldPreserveAllEntryProperties()
            throws IOException {

        LeaderboardEntry original =
                new LeaderboardEntry(
                        "Player One",
                        250,
                        30,
                        TIME.plusNanos(123456789)
                );

        leaderboard.recordScore(
                ENDLESS,
                original
        );

        repository.save(leaderboard);

        LeaderboardEntry restored =
                repository.load()
                        .getEntries(ENDLESS)
                        .getFirst();

        assertEquals(
                original.playerName(),
                restored.playerName()
        );

        assertEquals(
                original.score(),
                restored.score()
        );

        assertEquals(
                original.coinsCollected(),
                restored.coinsCollected()
        );

        assertEquals(
                original.achievedAt(),
                restored.achievedAt()
        );

        assertEquals(original, restored);
    }

    // =====================================================
    // Ranking preservation
    // =====================================================

    // Test 12

    @Test
    void shouldPreserveRankingOrder()
            throws IOException {

        recordScore(
                ENDLESS,
                "Player A",
                50,
                5,
                0
        );

        recordScore(
                ENDLESS,
                "Player B",
                200,
                20,
                1
        );

        recordScore(
                ENDLESS,
                "Player C",
                100,
                10,
                2
        );

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                List.of(200, 100, 50),
                restored.getEntries(ENDLESS)
                        .stream()
                        .map(LeaderboardEntry::score)
                        .toList()
        );

        assertEquals(
                leaderboard.getEntries(ENDLESS),
                restored.getEntries(ENDLESS)
        );
    }

    // Test 13

    @Test
    void shouldPreserveScoreTieBreakingRules()
            throws IOException {

        recordScore(
                ENDLESS,
                "Player A",
                150,
                10,
                0
        );

        recordScore(
                ENDLESS,
                "Player B",
                150,
                20,
                5
        );

        recordScore(
                ENDLESS,
                "Player C",
                150,
                20,
                1
        );

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                List.of(
                        "Player C",
                        "Player B",
                        "Player A"
                ),
                restored.getEntries(ENDLESS)
                        .stream()
                        .map(LeaderboardEntry::playerName)
                        .toList()
        );
    }

    // Test 14

    @Test
    void shouldPreserveOnlyTopTenScores()
            throws IOException {

        for (int index = 1;
             index <= 20;
             index++) {

            recordScore(
                    ENDLESS,
                    "Player " + index,
                    index * 10,
                    index,
                    index
            );
        }

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                Leaderboard.MAX_ENTRIES,
                restored.getEntryCount(ENDLESS)
        );

        assertEquals(
                200,
                restored.getHighScore(ENDLESS)
        );

        assertEquals(
                110,
                restored.getEntries(ENDLESS)
                        .getLast()
                        .score()
        );
    }

    // =====================================================
    // Category isolation
    // =====================================================

    // Test 15

    @Test
    void shouldPreserveSeparateGameModeRankings()
            throws IOException {

        recordScore(
                ADVENTURE,
                "Adventure Player",
                150,
                10,
                0
        );

        recordScore(
                ENDLESS,
                "Endless Player",
                300,
                30,
                1
        );

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                150,
                restored.getHighScore(ADVENTURE)
        );

        assertEquals(
                300,
                restored.getHighScore(ENDLESS)
        );

        assertEquals(
                leaderboard.snapshot(),
                restored.snapshot()
        );
    }

    // Test 16

    @Test
    void shouldPreserveAllAdventureLevelRankings()
            throws IOException {

        for (int level = 1;
             level <= 5;
             level++) {

            recordScore(
                    LeaderboardCategory.adventure(level),
                    "Player " + level,
                    level * 100,
                    level * 10,
                    level
            );
        }

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                5,
                restored.snapshot().size()
        );

        for (int level = 1;
             level <= 5;
             level++) {

            assertEquals(
                    level * 100,
                    restored.getHighScore(
                            LeaderboardCategory.adventure(
                                    level
                            )
                    )
            );
        }
    }

    // Test 17

    @Test
    void shouldPreserveAllEndlessDifficultyRankings()
            throws IOException {

        recordScore(
                LeaderboardCategory.endless(
                        Difficulty.EASY
                ),
                "Easy Player",
                500,
                60,
                0
        );

        recordScore(
                LeaderboardCategory.endless(
                        Difficulty.NORMAL
                ),
                "Normal Player",
                300,
                40,
                1
        );

        recordScore(
                LeaderboardCategory.endless(
                        Difficulty.HARD
                ),
                "Hard Player",
                200,
                20,
                2
        );

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                leaderboard.snapshot(),
                restored.snapshot()
        );

        assertEquals(
                3,
                restored.snapshot().size()
        );
    }

    // =====================================================
    // Unicode and special characters
    // =====================================================

    // Test 18

    @Test
    void shouldPreserveUnicodePlayerNames()
            throws IOException {

        recordScore(
                ENDLESS,
                "小明",
                150,
                20,
                0
        );

        recordScore(
                ENDLESS,
                "José",
                100,
                10,
                1
        );

        recordScore(
                ENDLESS,
                "プレイヤー",
                50,
                5,
                2
        );

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                List.of(
                        "小明",
                        "José",
                        "プレイヤー"
                ),
                restored.getEntries(ENDLESS)
                        .stream()
                        .map(LeaderboardEntry::playerName)
                        .toList()
        );
    }

    // Test 19

    @Test
    void shouldPreserveNamesContainingSpacesAndPunctuation()
            throws IOException {

        String playerName =
                "Player, \"One\" | #1";

        recordScore(
                ENDLESS,
                playerName,
                100,
                10,
                0
        );

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertEquals(
                playerName,
                restored.getEntries(ENDLESS)
                        .getFirst()
                        .playerName()
        );
    }

    // =====================================================
    // Updating saved records
    // =====================================================

    // Test 20

    @Test
    void shouldReplaceExistingLeaderboardFile()
            throws IOException {

        recordScore(
                ENDLESS,
                "Old Player",
                100,
                10,
                0
        );

        repository.save(leaderboard);

        Leaderboard replacement =
                new Leaderboard();

        replacement.recordScore(
                ENDLESS,
                entry(
                        "New Player",
                        200,
                        20,
                        1
                )
        );

        repository.save(replacement);

        Leaderboard restored =
                repository.load();

        assertEquals(
                1,
                restored.getEntryCount(ENDLESS)
        );

        assertEquals(
                200,
                restored.getHighScore(ENDLESS)
        );

        assertEquals(
                "New Player",
                restored.getEntries(ENDLESS)
                        .getFirst()
                        .playerName()
        );
    }

    // Test 21

    @Test
    void shouldPersistNewScoresAfterReloading()
            throws IOException {

        recordScore(
                ENDLESS,
                "First Player",
                100,
                10,
                0
        );

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        restored.recordScore(
                ENDLESS,
                entry(
                        "Second Player",
                        200,
                        20,
                        1
                )
        );

        repository.save(restored);

        Leaderboard finalLeaderboard =
                repository.load();

        assertEquals(
                2,
                finalLeaderboard.getEntryCount(
                        ENDLESS
                )
        );

        assertEquals(
                200,
                finalLeaderboard.getHighScore(
                        ENDLESS
                )
        );
    }

    // Test 22

    @Test
    void shouldPersistClearedCategory()
            throws IOException {

        recordScore(
                ENDLESS,
                "Endless Player",
                200,
                20,
                0
        );

        recordScore(
                ADVENTURE,
                "Adventure Player",
                100,
                10,
                1
        );

        repository.save(leaderboard);

        leaderboard.clear(ENDLESS);

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertTrue(
                restored.isEmpty(ENDLESS)
        );

        assertEquals(
                100,
                restored.getHighScore(ADVENTURE)
        );
    }

    // Test 23

    @Test
    void shouldPersistClearedLeaderboard()
            throws IOException {

        recordScore(
                ENDLESS,
                "Player",
                200,
                20,
                0
        );

        repository.save(leaderboard);

        leaderboard.clearAll();

        repository.save(leaderboard);

        Leaderboard restored =
                repository.load();

        assertTrue(
                restored.snapshot().isEmpty()
        );
    }

    // =====================================================
    // File handling
    // =====================================================

    // Test 24

    @Test
    void shouldCreateMissingParentDirectories()
            throws IOException {

        Path nestedFile =
                temporaryDirectory
                        .resolve("storage")
                        .resolve("scores")
                        .resolve("leaderboard.tsv");

        FileLeaderboardRepository nestedRepository =
                new FileLeaderboardRepository(
                        nestedFile
                );

        recordScore(
                ENDLESS,
                "Player",
                100,
                10,
                0
        );

        nestedRepository.save(leaderboard);

        assertTrue(
                Files.isRegularFile(nestedFile)
        );

        assertEquals(
                leaderboard.snapshot(),
                nestedRepository.load().snapshot()
        );
    }

    // Test 25

    @Test
    void shouldNotLeaveTemporaryFilesAfterSaving()
            throws IOException {

        recordScore(
                ENDLESS,
                "Player",
                100,
                10,
                0
        );

        repository.save(leaderboard);

        try (Stream<Path> files =
                     Files.list(temporaryDirectory)) {

            assertEquals(
                    List.of(filePath),
                    files.toList()
            );
        }
    }

    // Test 26

    @Test
    void repeatedSavesShouldProduceIdenticalContent()
            throws IOException {

        recordScore(
                ENDLESS,
                "Endless Player",
                300,
                30,
                0
        );

        recordScore(
                ADVENTURE,
                "Adventure Player",
                100,
                10,
                1
        );

        repository.save(leaderboard);

        byte[] firstSave =
                Files.readAllBytes(filePath);

        repository.save(leaderboard);

        byte[] secondSave =
                Files.readAllBytes(filePath);

        assertArrayEquals(
                firstSave,
                secondSave
        );
    }

    // Test 27

    @Test
    void loadingShouldNotModifySavedFile()
            throws IOException {

        recordScore(
                ENDLESS,
                "Player",
                100,
                10,
                0
        );

        repository.save(leaderboard);

        byte[] before =
                Files.readAllBytes(filePath);

        repository.load();

        byte[] after =
                Files.readAllBytes(filePath);

        assertArrayEquals(
                before,
                after
        );
    }

    // =====================================================
    // Invalid file formats
    // =====================================================

    // Test 28

    @Test
    void shouldRejectUnsupportedFileVersion()
            throws IOException {

        writeRawFile(
                "SNAKE_LEADERBOARD_V999\n"
        );

        IOException exception =
                assertThrows(
                        IOException.class,
                        repository::load
                );

        assertTrue(
                exception.getMessage()
                        .contains("unsupported")
        );
    }

    // Test 29

    @Test
    void shouldRejectEmptyExistingFile()
            throws IOException {

        writeRawFile("");

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 30

    @Test
    void shouldRejectInvalidHeader()
            throws IOException {

        writeRawFile(
                "INVALID_FILE\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 31

    @Test
    void shouldRejectIncompleteRecord()
            throws IOException {

        writeRawFile(
                HEADER
                        + "\n"
                        + "ENDLESS\tNORMAL\t0\n"
        );

        IOException exception =
                assertThrows(
                        IOException.class,
                        repository::load
                );

        assertTrue(
                exception.getMessage()
                        .contains("line 2")
        );
    }

    // Test 32

    @Test
    void shouldRejectInvalidGameMode()
            throws IOException {

        String record = rawRecord(
                "UNKNOWN",
                "NORMAL",
                "0",
                "Player",
                "100",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 33

    @Test
    void shouldRejectInvalidDifficulty()
            throws IOException {

        String record = rawRecord(
                "ENDLESS",
                "UNKNOWN",
                "0",
                "Player",
                "100",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 34

    @Test
    void shouldRejectInvalidAdventureLevel()
            throws IOException {

        String record = rawRecord(
                "ADVENTURE",
                "",
                "0",
                "Player",
                "100",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // =====================================================
    // Invalid score records
    // =====================================================

    // Test 35

    @Test
    void shouldRejectNegativeScore()
            throws IOException {

        String record = rawRecord(
                "ENDLESS",
                "NORMAL",
                "0",
                "Player",
                "-100",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 36

    @Test
    void shouldRejectZeroScore()
            throws IOException {

        String record = rawRecord(
                "ENDLESS",
                "NORMAL",
                "0",
                "Player",
                "0",
                "0",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 37

    @Test
    void shouldRejectNonNumericScore()
            throws IOException {

        String record = rawRecord(
                "ENDLESS",
                "NORMAL",
                "0",
                "Player",
                "ABC",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 38

    @Test
    void shouldRejectNegativeCoinCount()
            throws IOException {

        String record = rawRecord(
                "ENDLESS",
                "NORMAL",
                "0",
                "Player",
                "100",
                "-5",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 39

    @Test
    void shouldRejectInvalidAchievementTime()
            throws IOException {

        String record = rawRecord(
                "ENDLESS",
                "NORMAL",
                "0",
                "Player",
                "100",
                "10",
                "INVALID_DATE"
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 40

    @Test
    void shouldRejectInvalidPlayerNameEncoding()
            throws IOException {

        String record = String.join(
                "\t",
                "ENDLESS",
                "NORMAL",
                "0",
                "%%%INVALID%%%",
                "100",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 41

    @Test
    void shouldRejectBlankPlayerName()
            throws IOException {

        String record = rawRecord(
                "ENDLESS",
                "NORMAL",
                "0",
                "   ",
                "100",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 42

    @Test
    void shouldRejectInvalidUtf8PlayerName()
            throws IOException {

        String invalidName =
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(
                                new byte[]{(byte) 0xFF}
                        );

        String record = String.join(
                "\t",
                "ENDLESS",
                "NORMAL",
                "0",
                invalidName,
                "100",
                "10",
                TIME.toString()
        );

        writeRawFile(
                HEADER + "\n" + record + "\n"
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // =====================================================
    // Corrupted file protection
    // =====================================================

    // Test 43

    @Test
    void shouldRejectCategoryExceedingTopTenLimit()
            throws IOException {

        StringBuilder content =
                new StringBuilder(HEADER)
                        .append("\n");

        for (int index = 1;
             index <= 11;
             index++) {

            content.append(
                    rawRecord(
                            "ENDLESS",
                            "NORMAL",
                            "0",
                            "Player " + index,
                            String.valueOf(index * 10),
                            String.valueOf(index),
                            TIME.plusSeconds(index)
                                    .toString()
                    )
            ).append("\n");
        }

        writeRawFile(content.toString());

        IOException exception =
                assertThrows(
                        IOException.class,
                        repository::load
                );

        assertTrue(
                exception.getMessage()
                        .contains("line 12")
        );
    }

    // Test 44

    @Test
    void shouldReportCorrectCorruptedLineNumber()
            throws IOException {

        writeRawFile(
                HEADER
                        + "\n"
                        + validRecord()
                        + "\n"
                        + "INVALID_RECORD\n"
        );

        IOException exception =
                assertThrows(
                        IOException.class,
                        repository::load
                );

        assertTrue(
                exception.getMessage()
                        .contains("line 3")
        );
    }

    // Test 45

    @Test
    void corruptedFileShouldRemainUnchanged()
            throws IOException {

        String corruptedContent =
                HEADER
                        + "\n"
                        + validRecord()
                        + "\n"
                        + "INVALID_RECORD\n";

        writeRawFile(corruptedContent);

        assertThrows(
                IOException.class,
                repository::load
        );

        assertEquals(
                corruptedContent,
                Files.readString(
                        filePath,
                        StandardCharsets.UTF_8
                )
        );
    }

    // Test 46

    @Test
    void shouldIgnoreBlankLines()
            throws IOException {

        writeRawFile(
                HEADER
                        + "\n\n"
                        + validRecord()
                        + "\n\n"
        );

        Leaderboard restored =
                repository.load();

        assertEquals(
                1,
                restored.getEntryCount(ENDLESS)
        );

        assertEquals(
                100,
                restored.getHighScore(ENDLESS)
        );
    }

    // =====================================================
    // Failure handling
    // =====================================================

    // Test 47

    @Test
    void shouldRejectDirectoryInsteadOfFile()
            throws IOException {

        Files.createDirectory(filePath);

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 48

    @Test
    void failedSaveShouldNotLeaveTemporaryFiles()
            throws IOException {

        Files.createDirectory(filePath);

        Path existingFile =
                filePath.resolve("existing.txt");

        Files.writeString(
                existingFile,
                "Preserve this file"
        );

        assertThrows(
                IOException.class,
                () -> repository.save(leaderboard)
        );

        assertEquals(
                "Preserve this file",
                Files.readString(existingFile)
        );

        try (Stream<Path> files =
                     Files.list(temporaryDirectory)) {

            assertEquals(
                    List.of(filePath),
                    files.toList()
            );
        }
    }

    // =====================================================
    // Validation
    // =====================================================

    // Test 49

    @Test
    void shouldRejectNullFilePath() {

        assertThrows(
                NullPointerException.class,
                () -> new FileLeaderboardRepository(null)
        );
    }

    // Test 50

    @Test
    void shouldRejectNullLeaderboard() {

        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );
    }
}
