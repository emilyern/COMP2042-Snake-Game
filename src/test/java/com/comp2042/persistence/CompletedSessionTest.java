package com.comp2042.persistence;

import com.comp2042.model.GameMode;

import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SaveGameService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CompletedSessionTest {

    @TempDir
    Path tempDirectory;

    private FileSaveGameRepository repository;

    private SaveGameService service;

    private SavedGame savedGame;

    @BeforeEach
    void setUp() {

        repository =
                new FileSaveGameRepository(
                        tempDirectory
                );

        service = new SaveGameService(repository);

        savedGame = SaveGameTestData.endless();
    }

    private SavedGame differentSession(
            SavedGame original) {

        return new SavedGame(
                UUID.randomUUID(),
                original.savedAt(),
                original.snapshot()
        );
    }

    // Test 1

    @Test
    void firstCompletionShouldSucceedOnlyOnce()
            throws IOException {

        UUID sessionId = savedGame.sessionId();

        assertFalse(
                service.isCompleted(sessionId)
        );

        assertTrue(
                service.completeSession(
                        GameMode.ENDLESS,
                        sessionId
                )
        );

        assertTrue(
                service.isCompleted(sessionId)
        );

        assertFalse(
                service.completeSession(
                        GameMode.ENDLESS,
                        sessionId
                )
        );
    }

    // Test 2

    @Test
    void completionShouldSurviveApplicationRestart()
            throws IOException {

        UUID sessionId = savedGame.sessionId();

        assertTrue(
                service.completeSession(
                        GameMode.ENDLESS,
                        sessionId
                )
        );

        SaveGameService reopened =
                new SaveGameService(
                        new FileSaveGameRepository(
                                tempDirectory
                        )
                );

        assertTrue(
                reopened.isCompleted(sessionId)
        );

        assertFalse(
                reopened.completeSession(
                        GameMode.ENDLESS,
                        sessionId
                )
        );
    }

    // Test 3

    @Test
    void completionShouldRemoveAssociatedSave()
            throws IOException {

        repository.save(savedGame);

        assertTrue(
                service.hasValidSave(GameMode.ENDLESS)
        );

        assertTrue(
                service.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        assertFalse(
                service.hasSave(GameMode.ENDLESS)
        );

        assertTrue(
                service.load(GameMode.ENDLESS).isEmpty()
        );

        assertTrue(
                service.isCompleted(
                        savedGame.sessionId()
                )
        );
    }

    // Test 4

    @Test
    void completionShouldPreserveUnrelatedSaveInSameSlot()
            throws IOException {

        SavedGame unrelated =
                differentSession(savedGame);

        repository.save(unrelated);

        assertTrue(
                service.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        assertEquals(
                unrelated,
                service.load(GameMode.ENDLESS)
                        .orElseThrow()
        );

        assertFalse(
                service.isCompleted(
                        unrelated.sessionId()
                )
        );
    }

    // Test 5

    @Test
    void completingEndlessShouldPreserveAdventureSave()
            throws IOException {

        SavedGame adventure =
                differentSession(
                        SaveGameTestData.adventure()
                );

        repository.save(adventure);

        repository.save(savedGame);

        service.completeSession(
                GameMode.ENDLESS,
                savedGame.sessionId()
        );

        assertEquals(
                adventure,
                service.load(GameMode.ADVENTURE)
                        .orElseThrow()
        );

        assertFalse(
                service.hasSave(GameMode.ENDLESS)
        );
    }

    // Test 6

    @Test
    void restoredCopyOfCompletedSaveShouldBeRejected()
            throws IOException {

        repository.save(savedGame);

        Path original =
                repository.getFilePath(
                        GameMode.ENDLESS
                );

        Path backup =
                tempDirectory.resolve("backup.properties");

        Files.copy(original, backup);

        service.completeSession(
                GameMode.ENDLESS,
                savedGame.sessionId()
        );

        assertFalse(Files.exists(original));

        // Simulate restoring an old copy of the save.

        Files.copy(backup, original);

        SaveGameService reopened =
                new SaveGameService(
                        new FileSaveGameRepository(
                                tempDirectory
                        )
                );

        assertThrows(
                IOException.class,
                () -> reopened.load(GameMode.ENDLESS)
        );

        assertThrows(
                IOException.class,
                () -> reopened.hasValidSave(
                        GameMode.ENDLESS
                )
        );

        assertTrue(Files.exists(original));
    }

    // Test 7

    @Test
    void completedSessionShouldNotBeSavedAgain()
            throws IOException {

        service.completeSession(
                GameMode.ENDLESS,
                savedGame.sessionId()
        );

        assertThrows(
                IOException.class,
                () -> service.save(
                        savedGame.sessionId(),
                        savedGame.snapshot(),
                        true
                )
        );

        assertThrows(
                IOException.class,
                () -> repository.save(savedGame)
        );

        assertFalse(
                service.hasSave(GameMode.ENDLESS)
        );
    }

    // Test 8

    @Test
    void completedSessionShouldNotOverwriteNewSave()
            throws IOException {

        service.completeSession(
                GameMode.ENDLESS,
                savedGame.sessionId()
        );

        SavedGame newGame =
                differentSession(savedGame);

        repository.save(newGame);

        assertThrows(
                IOException.class,
                () -> service.save(
                        savedGame.sessionId(),
                        savedGame.snapshot(),
                        true
                )
        );

        assertEquals(
                newGame,
                service.load(GameMode.ENDLESS)
                        .orElseThrow()
        );
    }

    // Test 9

    @Test
    void deletingSavedGameShouldNotRemoveCompletionMarker()
            throws IOException {

        repository.save(savedGame);

        repository.claimCompletion(
                savedGame.sessionId()
        );

        assertTrue(
                service.delete(GameMode.ENDLESS)
        );

        assertTrue(
                service.isCompleted(
                        savedGame.sessionId()
                )
        );

        assertFalse(
                service.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );
    }

    // Test 10

    @Test
    void corruptedSaveShouldNotPreventCompletionClaim()
            throws IOException {

        Path file =
                repository.getFilePath(
                        GameMode.ENDLESS
                );

        Files.writeString(
                file,
                "Corrupted save file"
        );

        assertTrue(
                service.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        assertTrue(
                service.isCompleted(
                        savedGame.sessionId()
                )
        );

        assertEquals(
                "Corrupted save file",
                Files.readString(file)
        );
    }

    // Test 11

    @Test
    void invalidCompletionMarkerShouldPreventSubmissionClaim()
            throws IOException {

        Path marker = tempDirectory
                .resolve("completed-sessions")
                .resolve(
                        savedGame.sessionId()
                                + ".completed"
                );

        // Invalid marker: a directory instead of a file.

        Files.createDirectories(marker);

        assertThrows(
                IOException.class,
                () -> service.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        assertThrows(
                IOException.class,
                () -> service.isCompleted(
                        savedGame.sessionId()
                )
        );

        assertTrue(Files.isDirectory(marker));
    }

    // Test 12

    @Test
    void shouldRejectNullSessionIdentifiersAndModes() {

        assertThrows(
                NullPointerException.class,
                () -> service.isCompleted(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> service.completeSession(
                        null,
                        savedGame.sessionId()
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> service.completeSession(
                        GameMode.ENDLESS,
                        null
                )
        );
    }
}