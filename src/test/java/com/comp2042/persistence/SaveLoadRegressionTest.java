package com.comp2042.persistence;

import com.comp2042.audio.AudioSettings;
import com.comp2042.controller.SaveGameController;

import com.comp2042.model.GameMode;

import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;

import com.comp2042.model.level.AdventureProgressService;

import com.comp2042.model.powerup.PowerUpType;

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

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F11 - Cross-feature regression tests.
 *
 * Verifies that saved gameplay, Adventure progression,
 * leaderboard records and audio preferences can coexist
 * without modifying unrelated application data.
 */
class SaveLoadRegressionTest {

    private static final Instant SAVE_TIME =
            Instant.parse("2026-12-06T12:00:00Z");

    @TempDir
    Path tempDirectory;

    private FileSaveGameRepository saveRepository;

    private SaveGameService saveService;

    private FileLeaderboardRepository leaderboardRepository;

    private FileAudioSettingsRepository audioRepository;

    private FileAdventureProgressRepository progressRepository;

    @BeforeEach
    void setUp() {

        saveRepository =
                new FileSaveGameRepository(
                        tempDirectory
                );

        saveService =
                new SaveGameService(
                        saveRepository,
                        Clock.fixed(
                                SAVE_TIME,
                                ZoneOffset.UTC
                        )
                );

        leaderboardRepository =
                new FileLeaderboardRepository(
                        tempDirectory.resolve(
                                "leaderboard.tsv"
                        )
                );

        audioRepository =
                new FileAudioSettingsRepository(
                        tempDirectory.resolve(
                                "audio-settings.properties"
                        )
                );

        progressRepository =
                new FileAdventureProgressRepository(
                        tempDirectory.resolve(
                                "adventure-progress.properties"
                        )
                );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private SavedGame newSession(
            SavedGame original) {

        return new SavedGame(
                UUID.randomUUID(),
                original.savedAt(),
                original.snapshot()
        );
    }

    private SaveGameService reopenSaveService() {

        return new SaveGameService(
                new FileSaveGameRepository(
                        tempDirectory
                )
        );
    }

    // =====================================================
    // Test 1 - Save workflow and application restart
    // =====================================================

    @Test
    void savedGameplayShouldSurviveApplicationRestart()
            throws IOException {

        SavedGame original =
                newSession(
                        SaveGameTestData.endlessWithPowerUps()
                );

        AtomicBoolean paused =
                new AtomicBoolean(true);

        SaveGameController controller =
                new SaveGameController(
                        saveService,
                        paused::get,
                        original::snapshot,
                        original::sessionId
                );

        assertEquals(
                SaveGameController.Result.SAVED,
                controller.saveCurrentGame(
                        () -> false
                )
        );

        assertTrue(paused.get());

        SaveGameService reopened =
                reopenSaveService();

        SavedGame restored =
                reopened.load(
                        GameMode.ENDLESS
                ).orElseThrow();

        assertEquals(
                original.sessionId(),
                restored.sessionId()
        );

        assertEquals(
                SAVE_TIME,
                restored.savedAt()
        );

        assertEquals(
                original.snapshot(),
                restored.snapshot()
        );

        assertEquals(
                original.snapshot().snake().body(),
                restored.snapshot().snake().body()
        );

        assertEquals(
                original.snapshot().snake().direction(),
                restored.snapshot().snake().direction()
        );

        assertEquals(
                original.snapshot().coin(),
                restored.snapshot().coin()
        );

        assertEquals(
                original.snapshot().obstacles(),
                restored.snapshot().obstacles()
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
                original.snapshot().movementRate(),
                restored.snapshot().movementRate()
        );

        assertEquals(
                original.snapshot().activePowerUps(),
                restored.snapshot().activePowerUps()
        );

        assertTrue(
                restored.snapshot().hasActivePowerUp(
                        PowerUpType.GHOST
                )
        );

        assertTrue(
                restored.snapshot().hasActivePowerUp(
                        PowerUpType.RAINBOW
                )
        );

        assertTrue(
                restored.snapshot().hasActivePowerUp(
                        PowerUpType.SHIELD
                )
        );
    }

    // =====================================================
    // Test 2 - Preserve session identity after resaving
    // =====================================================

    @Test
    void resavingLoadedGameplayShouldPreserveSessionIdentity()
            throws IOException {

        SavedGame original =
                newSession(
                        SaveGameTestData.endless()
                );

        saveRepository.save(original);

        SavedGame loaded =
                reopenSaveService()
                        .load(GameMode.ENDLESS)
                        .orElseThrow();

        SavedGame updated =
                SaveGameTestData.withScore(
                        loaded,
                        75
                );

        GameSnapshot updatedSnapshot =
                updated.snapshot();

        SaveGameController controller =
                new SaveGameController(
                        saveService,
                        () -> true,
                        () -> updatedSnapshot,
                        loaded::sessionId
                );

        assertEquals(
                SaveGameController.Result.SAVED,
                controller.saveCurrentGame(
                        () -> true
                )
        );

        SavedGame restored =
                reopenSaveService()
                        .load(GameMode.ENDLESS)
                        .orElseThrow();

        assertEquals(
                original.sessionId(),
                restored.sessionId()
        );

        assertEquals(
                75,
                restored.score()
        );

        assertEquals(
                updatedSnapshot,
                restored.snapshot()
        );

        assertEquals(
                SAVE_TIME,
                restored.savedAt()
        );
    }

    // =====================================================
    // Test 3 - Independent application persistence
    // =====================================================

    @Test
    void deletingSavedGameplayShouldPreserveAllOtherData()
            throws IOException {

        // Prepare Adventure progression.

        AdventureProgressService progression =
                new AdventureProgressService(
                        progressRepository
                );

        progression.completeLevel(1);

        // Prepare existing leaderboard records.

        Leaderboard leaderboard =
                new Leaderboard();

        LeaderboardCategory category =
                LeaderboardCategory.adventure(1);

        LeaderboardEntry entry =
                new LeaderboardEntry(
                        "Test Player",
                        100,
                        10,
                        SAVE_TIME
                );

        leaderboard.recordScore(
                category,
                entry
        );

        leaderboardRepository.save(
                leaderboard
        );

        // Prepare audio preferences.

        AudioSettings settings =
                new AudioSettings(
                        false,
                        true,
                        0.25,
                        0.80
                );

        audioRepository.save(settings);

        // Save both game modes.

        SavedGame adventure =
                newSession(
                        SaveGameTestData.adventure()
                );

        SavedGame endless =
                newSession(
                        SaveGameTestData.endless()
                );

        saveRepository.save(adventure);

        saveRepository.save(endless);

        // Delete only the Adventure save.

        assertTrue(
                saveService.delete(
                        GameMode.ADVENTURE
                )
        );

        // Recreate the services to simulate restarting.

        SaveGameService reopened =
                reopenSaveService();

        AdventureProgressService restoredProgress =
                new AdventureProgressService(
                        new FileAdventureProgressRepository(
                                tempDirectory.resolve(
                                        "adventure-progress.properties"
                                )
                        )
                );

        Leaderboard restoredLeaderboard =
                new FileLeaderboardRepository(
                        tempDirectory.resolve(
                                "leaderboard.tsv"
                        )
                ).load();

        AudioSettings restoredSettings =
                new FileAudioSettingsRepository(
                        tempDirectory.resolve(
                                "audio-settings.properties"
                        )
                ).load();

        assertTrue(
                reopened.load(
                        GameMode.ADVENTURE
                ).isEmpty()
        );

        assertEquals(
                endless,
                reopened.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );

        assertTrue(
                restoredProgress.getProgression()
                        .isCompleted(1)
        );

        assertTrue(
                restoredProgress.getProgression()
                        .isUnlocked(2)
        );

        assertEquals(
                100,
                restoredLeaderboard.getHighScore(
                        category
                )
        );

        assertEquals(
                entry,
                restoredLeaderboard.getEntries(
                        category
                ).getFirst()
        );

        assertEquals(
                settings,
                restoredSettings
        );
    }

    // =====================================================
    // Test 4 - Completed session protection
    // =====================================================

    @Test
    void completedSessionShouldRejectOldSaveCopies()
            throws IOException {

        SavedGame savedGame =
                newSession(
                        SaveGameTestData.endless()
                );

        saveRepository.save(savedGame);

        Path originalFile =
                saveRepository.getFilePath(
                        GameMode.ENDLESS
                );

        Path backupFile =
                tempDirectory.resolve(
                        "backup.properties"
                );

        Files.copy(
                originalFile,
                backupFile
        );

        assertTrue(
                saveService.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        assertFalse(
                Files.exists(originalFile)
        );

        // Restore an old copy of the completed save.

        Files.copy(
                backupFile,
                originalFile
        );

        SaveGameService reopened =
                reopenSaveService();

        assertTrue(
                reopened.isCompleted(
                        savedGame.sessionId()
                )
        );

        assertThrows(
                IOException.class,
                () -> reopened.load(
                        GameMode.ENDLESS
                )
        );

        assertFalse(
                reopened.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        // The repeated completion may remove
        // the obsolete save, but cannot claim
        // another leaderboard opportunity.

        assertFalse(
                Files.exists(originalFile)
        );
    }

    // =====================================================
    // Test 5 - Completion storage failure
    // =====================================================

    @Test
    void failedCompletionClaimShouldPreserveSavedGameplay()
            throws IOException {

        SavedGame savedGame =
                newSession(
                        SaveGameTestData.endless()
                );

        saveRepository.save(savedGame);

        Path savedFile =
                saveRepository.getFilePath(
                        GameMode.ENDLESS
                );

        String originalContents =
                Files.readString(savedFile);

        // Block creation of the completed-session
        // directory using an existing regular file.

        Path blockingFile =
                tempDirectory.resolve(
                        "completed-sessions"
                );

        Files.writeString(
                blockingFile,
                "Existing file"
        );

        assertThrows(
                IOException.class,
                () -> saveService.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        assertTrue(
                Files.exists(savedFile)
        );

        assertEquals(
                originalContents,
                Files.readString(savedFile)
        );

        assertEquals(
                "Existing file",
                Files.readString(blockingFile)
        );

        // Recover storage and retry.

        Files.delete(blockingFile);

        assertTrue(
                saveService.completeSession(
                        GameMode.ENDLESS,
                        savedGame.sessionId()
                )
        );

        assertTrue(
                saveService.isCompleted(
                        savedGame.sessionId()
                )
        );

        assertFalse(
                Files.exists(savedFile)
        );
    }

    // =====================================================
    // Test 6 - Concurrent completion claims
    // =====================================================

    @Test
    void onlyOneCompletionClaimShouldSucceed()
            throws Exception {

        UUID sessionId =
                UUID.randomUUID();

        CompletedSessionStore firstStore =
                new CompletedSessionStore(
                        tempDirectory.resolve(
                                "completed-sessions"
                        )
                );

        CompletedSessionStore secondStore =
                new CompletedSessionStore(
                        tempDirectory.resolve(
                                "completed-sessions"
                        )
                );

        CountDownLatch startSignal =
                new CountDownLatch(1);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            Future<Boolean> firstResult =
                    executor.submit(() -> {

                        startSignal.await();

                        return firstStore.claimCompletion(
                                sessionId
                        );
                    });

            Future<Boolean> secondResult =
                    executor.submit(() -> {

                        startSignal.await();

                        return secondStore.claimCompletion(
                                sessionId
                        );
                    });

            startSignal.countDown();

            boolean firstClaim =
                    firstResult.get(
                            5,
                            TimeUnit.SECONDS
                    );

            boolean secondClaim =
                    secondResult.get(
                            5,
                            TimeUnit.SECONDS
                    );

            assertTrue(
                    firstClaim ^ secondClaim,
                    "Exactly one completion claim must succeed"
            );

            assertTrue(
                    firstStore.isCompleted(sessionId)
            );

            assertTrue(
                    secondStore.isCompleted(sessionId)
            );

        } finally {

            executor.shutdownNow();
        }
    }
}