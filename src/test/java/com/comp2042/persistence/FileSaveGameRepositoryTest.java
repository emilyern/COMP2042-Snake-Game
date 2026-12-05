package com.comp2042.persistence;

import com.comp2042.model.GameMode;
import com.comp2042.model.save.SavedGame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;

import java.nio.charset.StandardCharsets;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FileSaveGameRepositoryTest {

    @TempDir
    Path tempDirectory;

    private FileSaveGameRepository repository;

    @BeforeEach
    void setUp() {

        repository =
                new FileSaveGameRepository(
                        tempDirectory
                );
    }

    private Path adventureFile() {

        return repository.getFilePath(
                GameMode.ADVENTURE
        );
    }

    private Path endlessFile() {

        return repository.getFilePath(
                GameMode.ENDLESS
        );
    }

    private long countTemporaryFiles()
            throws IOException {

        try (Stream<Path> paths =
                     Files.list(tempDirectory)) {

            return paths.filter(path ->
                            path.getFileName()
                                    .toString()
                                    .endsWith(".tmp")
                    )
                    .count();
        }
    }

    // =====================================================
    // Test 1 - Default directory
    // =====================================================

    @Test
    void shouldUseCorrectDefaultDirectory() {

        FileSaveGameRepository defaultRepository =
                new FileSaveGameRepository();

        Path expected =
                Path.of(
                                System.getProperty("user.home"),
                                ".advanced-snake"
                        )
                        .toAbsolutePath()
                        .normalize();

        assertEquals(
                expected,
                defaultRepository.getDirectory()
        );
    }

    // =====================================================
    // Test 2 - Custom directory
    // =====================================================

    @Test
    void shouldSupportCustomSaveDirectory() {

        assertEquals(
                tempDirectory
                        .toAbsolutePath()
                        .normalize(),
                repository.getDirectory()
        );
    }

    // =====================================================
    // Test 3 - Independent file names
    // =====================================================

    @Test
    void shouldUseSeparateFilesForEachGameMode() {

        assertEquals(
                "adventure-save.properties",
                adventureFile()
                        .getFileName()
                        .toString()
        );

        assertEquals(
                "endless-save.properties",
                endlessFile()
                        .getFileName()
                        .toString()
        );

        assertNotEquals(
                adventureFile(),
                endlessFile()
        );
    }

    // =====================================================
    // Test 4 - Null validation
    // =====================================================

    @Test
    void shouldRejectNullArguments() {

        assertThrows(
                NullPointerException.class,
                () -> new FileSaveGameRepository(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> repository.getFilePath(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> repository.load(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> repository.exists(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> repository.delete(null)
        );
    }

    // =====================================================
    // Test 5 - Missing saves
    // =====================================================

    @Test
    void missingSaveShouldReturnEmptyOptional()
            throws IOException {

        for (GameMode mode : GameMode.values()) {

            assertFalse(repository.exists(mode));

            assertTrue(
                    repository.load(mode).isEmpty()
            );
        }
    }

    // =====================================================
    // Test 6 - No unintended file creation
    // =====================================================

    @Test
    void loadingMissingSaveShouldNotCreateDirectories()
            throws IOException {

        Path missingDirectory =
                tempDirectory.resolve("missing");

        FileSaveGameRepository missingRepository =
                new FileSaveGameRepository(
                        missingDirectory
                );

        assertTrue(
                missingRepository.load(
                        GameMode.ADVENTURE
                ).isEmpty()
        );

        assertFalse(
                Files.exists(missingDirectory)
        );
    }

    // =====================================================
    // Test 7 - Save Adventure gameplay
    // =====================================================

    @Test
    void shouldSaveAndLoadAdventureGame()
            throws IOException {

        SavedGame original =
                SaveGameTestData.adventure();

        repository.save(original);

        assertTrue(
                repository.exists(
                        GameMode.ADVENTURE
                )
        );

        assertTrue(
                Files.isRegularFile(adventureFile())
        );

        assertEquals(
                original,
                repository.load(
                        GameMode.ADVENTURE
                ).orElseThrow()
        );

        assertFalse(
                repository.exists(GameMode.ENDLESS)
        );
    }

    // =====================================================
    // Test 8 - Save Endless gameplay
    // =====================================================

    @Test
    void shouldSaveAndLoadEndlessGame()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        repository.save(original);

        assertTrue(
                repository.exists(GameMode.ENDLESS)
        );

        assertEquals(
                original,
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );

        assertFalse(
                repository.exists(
                        GameMode.ADVENTURE
                )
        );
    }

    // =====================================================
    // Test 9 - Independent save slots
    // =====================================================

    @Test
    void savingOneModeShouldNotOverwriteOtherMode()
            throws IOException {

        SavedGame adventure =
                SaveGameTestData.adventure();

        SavedGame endless =
                SaveGameTestData.endless();

        repository.save(adventure);

        repository.save(endless);

        assertEquals(
                adventure,
                repository.load(
                        GameMode.ADVENTURE
                ).orElseThrow()
        );

        assertEquals(
                endless,
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 10 - Overwrite existing save
    // =====================================================

    @Test
    void shouldReplaceExistingSaveInSameSlot()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        SavedGame updated =
                SaveGameTestData.withScore(
                        original,
                        75
                );

        repository.save(original);

        repository.save(updated);

        SavedGame restored =
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow();

        assertEquals(updated, restored);

        assertEquals(75, restored.score());

        assertEquals(
                original.sessionId(),
                restored.sessionId()
        );

        assertNotEquals(original, restored);
    }

    // =====================================================
    // Test 11 - Persistence across repository instances
    // =====================================================

    @Test
    void savedGameShouldSurviveRepositoryRecreation()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endlessWithPowerUps();

        repository.save(original);

        FileSaveGameRepository reopened =
                new FileSaveGameRepository(
                        tempDirectory
                );

        assertEquals(
                original,
                reopened.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 12 - Create missing directories
    // =====================================================

    @Test
    void shouldCreateDirectoriesWhenSaving()
            throws IOException {

        Path nestedDirectory =
                tempDirectory
                        .resolve("nested")
                        .resolve("saves");

        FileSaveGameRepository nestedRepository =
                new FileSaveGameRepository(
                        nestedDirectory
                );

        SavedGame original =
                SaveGameTestData.adventure();

        nestedRepository.save(original);

        assertTrue(
                Files.isDirectory(nestedDirectory)
        );

        assertEquals(
                original,
                nestedRepository.load(
                        GameMode.ADVENTURE
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 13 - Delete existing save
    // =====================================================

    @Test
    void shouldDeleteExistingSavedGame()
            throws IOException {

        repository.save(
                SaveGameTestData.endless()
        );

        assertTrue(
                repository.delete(GameMode.ENDLESS)
        );

        assertFalse(
                repository.exists(GameMode.ENDLESS)
        );

        assertTrue(
                repository.load(
                        GameMode.ENDLESS
                ).isEmpty()
        );

        assertFalse(
                Files.exists(endlessFile())
        );
    }

    // =====================================================
    // Test 14 - Delete missing save
    // =====================================================

    @Test
    void deletingMissingSaveShouldReturnFalse()
            throws IOException {

        assertFalse(
                repository.delete(
                        GameMode.ADVENTURE
                )
        );

        assertFalse(
                repository.delete(
                        GameMode.ENDLESS
                )
        );
    }

    // =====================================================
    // Test 15 - Independent deletion
    // =====================================================

    @Test
    void deletingOneSaveShouldPreserveOtherMode()
            throws IOException {

        SavedGame adventure =
                SaveGameTestData.adventure();

        repository.save(adventure);

        repository.save(
                SaveGameTestData.endless()
        );

        assertTrue(
                repository.delete(GameMode.ENDLESS)
        );

        assertEquals(
                adventure,
                repository.load(
                        GameMode.ADVENTURE
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 16 - Corrupted save file
    // =====================================================

    @Test
    void corruptedSaveShouldReportErrorWithoutDeletingFile()
            throws IOException {

        String corruptedContent =
                "invalid saved game data";

        Files.writeString(
                endlessFile(),
                corruptedContent,
                StandardCharsets.UTF_8
        );

        assertTrue(
                repository.exists(GameMode.ENDLESS)
        );

        assertThrows(
                IOException.class,
                () -> repository.load(GameMode.ENDLESS)
        );

        assertEquals(
                corruptedContent,
                Files.readString(endlessFile())
        );
    }

    // =====================================================
    // Test 17 - Empty save file
    // =====================================================

    @Test
    void shouldRejectEmptySaveFile()
            throws IOException {

        Files.createFile(adventureFile());

        assertThrows(
                IOException.class,
                () -> repository.load(
                        GameMode.ADVENTURE
                )
        );
    }

    // =====================================================
    // Test 18 - Invalid properties format
    // =====================================================

    @Test
    void shouldRejectMalformedPropertiesFile()
            throws IOException {

        String malformed =
                "version=1\nscore="
                        + "\\"
                        + "uZZZZ\n";

        Files.writeString(
                endlessFile(),
                malformed
        );

        assertThrows(
                IOException.class,
                () -> repository.load(
                        GameMode.ENDLESS
                )
        );

        assertEquals(
                malformed,
                Files.readString(endlessFile())
        );
    }

    // =====================================================
    // Test 19 - Unsupported format version
    // =====================================================

    @Test
    void shouldRejectUnsupportedSaveFormat()
            throws IOException {

        Files.writeString(
                adventureFile(),
                "version=999\n"
        );

        assertThrows(
                IOException.class,
                () -> repository.load(
                        GameMode.ADVENTURE
                )
        );
    }

    // =====================================================
    // Test 20 - Incorrect save slot
    // =====================================================

    @Test
    void shouldRejectSaveStoredInWrongModeSlot()
            throws IOException {

        repository.save(
                SaveGameTestData.adventure()
        );

        Files.copy(
                adventureFile(),
                endlessFile()
        );

        assertThrows(
                IOException.class,
                () -> repository.load(
                        GameMode.ENDLESS
                )
        );

        assertTrue(
                repository.load(
                        GameMode.ADVENTURE
                ).isPresent()
        );
    }

    // =====================================================
    // Test 21 - File size protection
    // =====================================================

    @Test
    void shouldRejectExcessivelyLargeSaveFile()
            throws IOException {

        byte[] oversized =
                new byte[1_048_577];

        Files.write(
                endlessFile(),
                oversized
        );

        assertThrows(
                IOException.class,
                () -> repository.load(
                        GameMode.ENDLESS
                )
        );
    }

    // =====================================================
    // Test 22 - Invalid UTF-8
    // =====================================================

    @Test
    void shouldRejectMalformedUtf8Data()
            throws IOException {

        Files.write(
                endlessFile(),
                new byte[]{
                        (byte) 0xC3,
                        (byte) 0x28
                }
        );

        assertThrows(
                IOException.class,
                () -> repository.load(
                        GameMode.ENDLESS
                )
        );
    }

    // =====================================================
    // Test 23 - Successful save cleanup
    // =====================================================

    @Test
    void successfulSaveShouldRemoveTemporaryFiles()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        repository.save(original);

        repository.save(
                SaveGameTestData.withScore(
                        original,
                        80
                )
        );

        assertEquals(
                0L,
                countTemporaryFiles()
        );
    }

    // =====================================================
    // Test 24 - Failed save cleanup
    // =====================================================

    @Test
    void failedSaveShouldRemoveTemporaryFiles()
            throws IOException {

        Files.createDirectories(endlessFile());

        Path existingFile =
                endlessFile().resolve(
                        "preserve.txt"
                );

        Files.writeString(
                existingFile,
                "Existing content"
        );

        assertThrows(
                IOException.class,
                () -> repository.save(
                        SaveGameTestData.endless()
                )
        );

        assertEquals(
                0L,
                countTemporaryFiles()
        );

        assertEquals(
                "Existing content",
                Files.readString(existingFile)
        );
    }

    // =====================================================
    // Test 25 - Blocked storage directory
    // =====================================================

    @Test
    void shouldReportDirectoryCreationFailure()
            throws IOException {

        Path blockingFile =
                tempDirectory.resolve(
                        "blocked"
                );

        Files.writeString(
                blockingFile,
                "Existing file"
        );

        FileSaveGameRepository blockedRepository =
                new FileSaveGameRepository(
                        blockingFile
                );

        assertThrows(
                IOException.class,
                () -> blockedRepository.save(
                        SaveGameTestData.endless()
                )
        );

        assertEquals(
                "Existing file",
                Files.readString(blockingFile)
        );
    }

    // =====================================================
    // Test 26 - Directory instead of save file
    // =====================================================

    @Test
    void shouldNotTreatDirectoryAsSavedGame()
            throws IOException {

        Files.createDirectories(adventureFile());

        assertThrows(
                IOException.class,
                () -> repository.exists(
                        GameMode.ADVENTURE
                )
        );

        assertThrows(
                IOException.class,
                () -> repository.delete(
                        GameMode.ADVENTURE
                )
        );

        assertTrue(
                Files.isDirectory(adventureFile())
        );
    }

    // =====================================================
    // Test 27 - Preserve existing save on invalid input
    // =====================================================

    @Test
    void nullSaveShouldNotModifyExistingFile()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        repository.save(original);

        String previousContent =
                Files.readString(endlessFile());

        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );

        assertEquals(
                previousContent,
                Files.readString(endlessFile())
        );

        assertEquals(
                original,
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 28 - Preserve leaderboard and audio preferences
    // =====================================================

    @Test
    void shouldNotModifyOtherApplicationData()
            throws IOException {

        Path leaderboard =
                tempDirectory.resolve(
                        "leaderboard.tsv"
                );

        Path audioSettings =
                tempDirectory.resolve(
                        "audio-settings.properties"
                );

        Files.writeString(
                leaderboard,
                "Existing leaderboard records"
        );

        Files.writeString(
                audioSettings,
                "Existing audio preferences"
        );

        repository.save(
                SaveGameTestData.adventure()
        );

        repository.save(
                SaveGameTestData.endless()
        );

        repository.load(GameMode.ADVENTURE);

        repository.delete(GameMode.ENDLESS);

        assertEquals(
                "Existing leaderboard records",
                Files.readString(leaderboard)
        );

        assertEquals(
                "Existing audio preferences",
                Files.readString(audioSettings)
        );
    }

    // =====================================================
    // Test 29 - Explicit replacement of corrupted save
    // =====================================================

    @Test
    void shouldAllowExplicitReplacementOfCorruptedSave()
            throws IOException {

        Files.writeString(
                endlessFile(),
                "Corrupted save"
        );

        assertThrows(
                IOException.class,
                () -> repository.load(
                        GameMode.ENDLESS
                )
        );

        SavedGame replacement =
                SaveGameTestData.endless();

        repository.save(replacement);

        assertEquals(
                replacement,
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 30 - Recovery state persistence
    // =====================================================

    @Test
    void shouldPersistShieldRecoveryState()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endlessWithRecovery();

        repository.save(original);

        SavedGame restored =
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow();

        assertEquals(original, restored);

        assertEquals(
                450_000_000L,
                restored.snapshot()
                        .shieldRecoveryNanos()
        );
    }
}