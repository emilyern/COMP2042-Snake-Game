package com.comp2042.persistence;

import com.comp2042.controller.SaveGameController;

import com.comp2042.model.GameMode;

import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SaveGameService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SaveGameWorkflowTest {

    private static final Instant SAVE_TIME =
            Instant.parse("2026-12-06T12:00:00Z");

    @TempDir
    Path tempDirectory;

    private FileSaveGameRepository repository;

    private SaveGameService service;

    private GameSnapshot snapshot;

    private UUID sessionId;

    private AtomicBoolean paused;

    private AtomicInteger captureCount;

    private SaveGameController controller;

    @BeforeEach
    void setUp() {

        repository =
                new FileSaveGameRepository(
                        tempDirectory
                );

        service = new SaveGameService(
                repository,
                Clock.fixed(
                        SAVE_TIME,
                        ZoneOffset.UTC
                )
        );

        snapshot =
                SaveGameTestData.endless()
                        .snapshot();

        sessionId =
                UUID.randomUUID();

        paused =
                new AtomicBoolean(true);

        captureCount =
                new AtomicInteger();

        controller =
                new SaveGameController(
                        service,
                        paused::get,
                        () -> {

                            captureCount.incrementAndGet();

                            return snapshot;
                        },
                        () -> sessionId
                );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private SavedGame existingSave() {

        return SaveGameTestData.endless();
    }

    private SavedGame readEndlessSave()
            throws IOException {

        return service.load(
                GameMode.ENDLESS
        ).orElseThrow();
    }

    // =====================================================
    // Test 1 - First save
    // =====================================================

    @Test
    void shouldSaveNewGameWithoutOverwriteConfirmation()
            throws IOException {

        assertEquals(
                SaveGameService.SaveResult.SAVED,
                service.save(
                        sessionId,
                        snapshot,
                        false
                )
        );

        SavedGame saved =
                readEndlessSave();

        assertEquals(sessionId, saved.sessionId());

        assertEquals(snapshot, saved.snapshot());

        assertEquals(SAVE_TIME, saved.savedAt());
    }

    // =====================================================
    // Test 2 - Independent game modes
    // =====================================================

    @Test
    void savingAdventureShouldPreserveEndlessSave()
            throws IOException {

        service.save(
                sessionId,
                snapshot,
                false
        );

        SavedGame endless =
                readEndlessSave();

        SavedGame adventure =
                SaveGameTestData.adventure();

        service.save(
                UUID.randomUUID(),
                adventure.snapshot(),
                false
        );

        assertEquals(
                endless,
                readEndlessSave()
        );

        assertTrue(
                service.hasValidSave(
                        GameMode.ADVENTURE
                )
        );
    }

    // =====================================================
    // Test 3 - Prevent unconfirmed overwrite
    // =====================================================

    @Test
    void shouldRequireConfirmationForExistingSave()
            throws IOException {

        SavedGame original =
                existingSave();

        repository.save(original);

        assertEquals(
                SaveGameService.SaveResult
                        .OVERWRITE_REQUIRED,
                service.save(
                        sessionId,
                        snapshot,
                        false
                )
        );

        assertEquals(
                original,
                readEndlessSave()
        );
    }

    // =====================================================
    // Test 4 - Confirmed overwrite
    // =====================================================

    @Test
    void confirmedOverwriteShouldReplacePreviousSave()
            throws IOException {

        repository.save(existingSave());

        assertEquals(
                SaveGameService.SaveResult.SAVED,
                service.save(
                        sessionId,
                        snapshot,
                        true
                )
        );

        SavedGame saved =
                readEndlessSave();

        assertEquals(
                sessionId,
                saved.sessionId()
        );

        assertEquals(
                snapshot,
                saved.snapshot()
        );
    }

    // =====================================================
    // Test 5 - Cancel overwrite
    // =====================================================

    @Test
    void cancellingOverwriteShouldPreserveOriginalSave()
            throws IOException {

        SavedGame original =
                existingSave();

        repository.save(original);

        assertEquals(
                SaveGameController.Result.CANCELLED,
                controller.saveCurrentGame(
                        () -> false
                )
        );

        assertEquals(
                original,
                readEndlessSave()
        );

        assertEquals(1, captureCount.get());

        assertTrue(paused.get());
    }

    // =====================================================
    // Test 6 - Save through controller
    // =====================================================

    @Test
    void controllerShouldSaveWithoutChangingPauseState()
            throws IOException {

        AtomicInteger confirmationCount =
                new AtomicInteger();

        SaveGameController.Result result =
                controller.saveCurrentGame(
                        () -> {

                            confirmationCount.incrementAndGet();

                            return true;
                        }
                );

        assertEquals(
                SaveGameController.Result.SAVED,
                result
        );

        assertEquals(
                0,
                confirmationCount.get()
        );

        assertEquals(1, captureCount.get());

        assertTrue(paused.get());

        assertEquals(
                snapshot,
                readEndlessSave().snapshot()
        );
    }

    // =====================================================
    // Test 7 - Capture exactly once
    // =====================================================

    @Test
    void confirmedOverwriteShouldCaptureOnlyOneSnapshot()
            throws IOException {

        repository.save(existingSave());

        AtomicInteger confirmationCount =
                new AtomicInteger();

        assertEquals(
                SaveGameController.Result.SAVED,
                controller.saveCurrentGame(
                        () -> {

                            confirmationCount.incrementAndGet();

                            return true;
                        }
                )
        );

        assertEquals(
                1,
                confirmationCount.get()
        );

        assertEquals(
                1,
                captureCount.get()
        );

        assertEquals(
                sessionId,
                readEndlessSave().sessionId()
        );

        assertTrue(paused.get());
    }

    // =====================================================
    // Test 8 - Reject active gameplay
    // =====================================================

    @Test
    void runningGameplayShouldNotBeSaved()
            throws IOException {

        paused.set(false);

        assertFalse(controller.canSave());

        assertEquals(
                SaveGameController.Result.NOT_PAUSED,
                controller.saveCurrentGame(
                        () -> {

                            fail(
                                    "Confirmation must not "
                                            + "be requested"
                            );

                            return false;
                        }
                )
        );

        assertEquals(
                0,
                captureCount.get()
        );

        assertFalse(
                service.hasSave(GameMode.ENDLESS)
        );
    }

    // =====================================================
    // Test 9 - Pause state changes during confirmation
    // =====================================================

    @Test
    void shouldRecheckPauseStateBeforeOverwriting()
            throws IOException {

        SavedGame original =
                existingSave();

        repository.save(original);

        assertEquals(
                SaveGameController.Result.NOT_PAUSED,
                controller.saveCurrentGame(
                        () -> {

                            paused.set(false);

                            return true;
                        }
                )
        );

        assertEquals(
                original,
                readEndlessSave()
        );
    }

    // =====================================================
    // Test 10 - Session changes during confirmation
    // =====================================================

    @Test
    void shouldRejectOverwriteFromAnObsoleteSession()
            throws IOException {

        SavedGame original =
                existingSave();

        repository.save(original);

        AtomicReference<UUID> activeSession =
                new AtomicReference<>(
                        sessionId
                );

        SaveGameController sessionController =
                new SaveGameController(
                        service,
                        paused::get,
                        () -> snapshot,
                        activeSession::get
                );

        assertEquals(
                SaveGameController.Result.NOT_PAUSED,
                sessionController.saveCurrentGame(
                        () -> {

                            activeSession.set(
                                    UUID.randomUUID()
                            );

                            return true;
                        }
                )
        );

        assertEquals(
                original,
                readEndlessSave()
        );
    }

    // =====================================================
    // Test 11 - Corrupted save cancellation
    // =====================================================

    @Test
    void cancellingCorruptedSaveOverwriteShouldPreserveFile()
            throws IOException {

        Path file =
                repository.getFilePath(
                        GameMode.ENDLESS
                );

        String original =
                "Corrupted saved game";

        Files.writeString(
                file,
                original
        );

        assertEquals(
                SaveGameController.Result.CANCELLED,
                controller.saveCurrentGame(
                        () -> false
                )
        );

        assertEquals(
                original,
                Files.readString(file)
        );
    }

    // =====================================================
    // Test 12 - Explicit corrupted save replacement
    // =====================================================

    @Test
    void confirmedOverwriteShouldReplaceCorruptedSave()
            throws IOException {

        Path file =
                repository.getFilePath(
                        GameMode.ENDLESS
                );

        Files.writeString(
                file,
                "Corrupted saved game"
        );

        assertEquals(
                SaveGameController.Result.SAVED,
                controller.saveCurrentGame(
                        () -> true
                )
        );

        assertEquals(
                snapshot,
                readEndlessSave().snapshot()
        );
    }

    // =====================================================
    // Test 13 - Load and delete operations
    // =====================================================

    @Test
    void shouldLoadAndDeleteSavedGameplay()
            throws IOException {

        assertFalse(
                service.hasSave(GameMode.ENDLESS)
        );

        assertTrue(
                service.load(
                        GameMode.ENDLESS
                ).isEmpty()
        );

        controller.saveCurrentGame(
                () -> true
        );

        assertTrue(
                service.hasSave(GameMode.ENDLESS)
        );

        assertTrue(
                service.hasValidSave(GameMode.ENDLESS)
        );

        assertTrue(
                service.delete(GameMode.ENDLESS)
        );

        assertFalse(
                service.hasSave(GameMode.ENDLESS)
        );

        assertFalse(
                service.delete(GameMode.ENDLESS)
        );
    }

    // =====================================================
    // Test 14 - File access failure
    // =====================================================

    @Test
    void failedSaveShouldNotResumeGameplay()
            throws IOException {

        Path blockedDirectory =
                tempDirectory.resolve("blocked");

        Files.writeString(
                blockedDirectory,
                "Existing file"
        );

        SaveGameService failingService =
                new SaveGameService(
                        new FileSaveGameRepository(
                                blockedDirectory
                        )
                );

        SaveGameController failingController =
                new SaveGameController(
                        failingService,
                        paused::get,
                        () -> snapshot,
                        () -> sessionId
                );

        assertThrows(
                IOException.class,
                () -> failingController.saveCurrentGame(
                        () -> true
                )
        );

        assertTrue(paused.get());

        assertEquals(
                "Existing file",
                Files.readString(blockedDirectory)
        );
    }

    // =====================================================
    // Test 15 - Validation
    // =====================================================

    @Test
    void shouldRejectNullDependenciesAndArguments() {

        assertThrows(
                NullPointerException.class,
                () -> new SaveGameService(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> new SaveGameService(
                        repository,
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> service.save(
                        null,
                        snapshot,
                        false
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> service.save(
                        sessionId,
                        null,
                        false
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> service.load(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> service.delete(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> controller.saveCurrentGame(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> new SaveGameController(
                        null,
                        paused::get,
                        () -> snapshot,
                        () -> sessionId
                )
        );
    }

    // =====================================================
    // Test 16 - Persistent save metadata
    // =====================================================

    @Test
    void saveShouldPreserveSessionIdentityAndClockTime()
            throws IOException {

        controller.saveCurrentGame(
                () -> true
        );

        SaveGameService reopened =
                new SaveGameService(
                        new FileSaveGameRepository(
                                tempDirectory
                        )
                );

        SavedGame restored =
                reopened.load(
                        GameMode.ENDLESS
                ).orElseThrow();

        assertEquals(
                sessionId,
                restored.sessionId()
        );

        assertEquals(
                SAVE_TIME,
                restored.savedAt()
        );

        assertEquals(
                snapshot,
                restored.snapshot()
        );
    }

    // =====================================================
    // Test 17 - Invalid save availability
    // =====================================================

    @Test
    void shouldDistinguishExistingFileFromValidSave()
            throws IOException {

        Path file =
                repository.getFilePath(
                        GameMode.ENDLESS
                );

        Files.writeString(
                file,
                "Invalid saved game"
        );

        assertTrue(
                service.hasSave(GameMode.ENDLESS)
        );

        assertThrows(
                IOException.class,
                () -> service.hasValidSave(
                        GameMode.ENDLESS
                )
        );

        assertEquals(
                "Invalid saved game",
                Files.readString(file)
        );
    }
}