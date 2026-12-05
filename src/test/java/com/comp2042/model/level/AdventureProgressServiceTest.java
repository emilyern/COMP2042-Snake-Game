package com.comp2042.model.level;

import com.comp2042.persistence.AdventureProgressRepository;
import com.comp2042.persistence.FileAdventureProgressRepository;
import com.comp2042.persistence.FileSaveGameRepository;

import com.comp2042.model.GameMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AdventureProgressServiceTest {

    @TempDir
    Path tempDirectory;

    private MemoryRepository repository;

    private AdventureProgressService service;

    private static final class MemoryRepository
            implements AdventureProgressRepository {

        private int completedLevel;

        private int loadCount;

        private int saveCount;

        private boolean failLoad;

        private boolean failSave;

        @Override
        public int load() throws IOException {

            loadCount++;

            if (failLoad) {

                throw new IOException(
                        "Simulated progression load failure"
                );
            }

            return completedLevel;
        }

        @Override
        public void save(int highestCompletedLevel)
                throws IOException {

            if (failSave) {

                throw new IOException(
                        "Simulated progression save failure"
                );
            }

            completedLevel =
                    highestCompletedLevel;

            saveCount++;
        }
    }

    @BeforeEach
    void setUp() {

        repository = new MemoryRepository();

        service = new AdventureProgressService(
                repository
        );
    }

    // =====================================================
    // Initial progression
    // =====================================================

    // Test 1

    @Test
    void newAdventureShouldUnlockOnlyFirstLevel() {

        LevelProgression progression =
                service.getProgression();

        assertTrue(progression.isUnlocked(1));

        assertFalse(progression.isCompleted(1));

        assertEquals(
                0,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                1,
                progression.getHighestUnlockedLevel()
        );

        assertTrue(
                service.isPersistenceAvailable()
        );

        assertFalse(service.hasUnsavedProgress());

        assertEquals(1, repository.loadCount);

        assertEquals(0, repository.saveCount);
    }

    // Test 2

    @Test
    void shouldRestorePreviouslyCompletedLevels() {

        repository.completedLevel = 3;

        AdventureProgressService restored =
                new AdventureProgressService(
                        repository
                );

        LevelProgression progression =
                restored.getProgression();

        for (int level = 1; level <= 3; level++) {

            assertTrue(progression.isCompleted(level));

            assertTrue(progression.isUnlocked(level));
        }

        assertTrue(progression.isUnlocked(4));

        assertFalse(progression.isUnlocked(5));

        assertEquals(
                3,
                progression.getHighestCompletedLevel()
        );

        assertFalse(restored.hasUnsavedProgress());

        assertEquals(0, repository.saveCount);
    }

    // =====================================================
    // Level completion
    // =====================================================

    // Test 3

    @Test
    void completingLevelShouldUnlockNextLevelAndSave()
            throws IOException {

        assertTrue(service.completeLevel(1));

        assertTrue(
                service.getProgression().isCompleted(1)
        );

        assertTrue(
                service.getProgression().isUnlocked(2)
        );

        assertEquals(1, repository.completedLevel);

        assertEquals(1, repository.saveCount);

        assertFalse(service.hasUnsavedProgress());
    }

    // Test 4

    @Test
    void shouldSaveSequentialLevelCompletion()
            throws IOException {

        service.completeLevel(1);

        service.completeLevel(2);

        service.completeLevel(3);

        assertEquals(3, repository.completedLevel);

        assertEquals(3, repository.saveCount);

        assertTrue(
                service.getProgression().isUnlocked(4)
        );
    }

    // Test 5

    @Test
    void replayingCompletedLevelShouldNotReduceProgress()
            throws IOException {

        service.completeLevel(1);

        service.completeLevel(2);

        assertFalse(service.completeLevel(1));

        assertEquals(2, repository.completedLevel);

        assertEquals(2, repository.saveCount);

        assertTrue(
                service.getProgression().isUnlocked(3)
        );
    }

    // Test 6

    @Test
    void shouldRejectCompletionOfLockedLevel() {

        assertThrows(
                IllegalStateException.class,
                () -> service.completeLevel(2)
        );

        assertEquals(0, repository.completedLevel);

        assertEquals(0, repository.saveCount);

        assertFalse(service.hasUnsavedProgress());
    }

    // Test 7

    @Test
    void completingFinalLevelShouldPersistFullAdventure()
            throws IOException {

        int levelCount =
                LevelRepository.getLevelCount();

        for (int level = 1;
             level <= levelCount;
             level++) {

            assertTrue(
                    service.completeLevel(level)
            );
        }

        assertTrue(
                service.getProgression()
                        .isAdventureCompleted()
        );

        assertEquals(
                levelCount,
                repository.completedLevel
        );

        assertFalse(service.hasUnsavedProgress());

        AdventureProgressService reopened =
                new AdventureProgressService(
                        repository
                );

        assertTrue(
                reopened.getProgression()
                        .isAdventureCompleted()
        );
    }

    // =====================================================
    // Loading and saving failures
    // =====================================================

    // Test 8

    @Test
    void loadingFailureShouldAllowTemporaryGameplay() {

        repository.failLoad = true;

        AdventureProgressService fallback =
                new AdventureProgressService(
                        repository
                );

        assertTrue(
                fallback.getProgression().isUnlocked(1)
        );

        assertFalse(
                fallback.isPersistenceAvailable()
        );

        assertTrue(
                fallback.getLoadFailure().isPresent()
        );

        assertEquals(0, repository.saveCount);
    }

    // Test 9

    @Test
    void failedLoadShouldNotOverwriteOriginalProgress() {

        repository.completedLevel = 3;

        repository.failLoad = true;

        AdventureProgressService fallback =
                new AdventureProgressService(
                        repository
                );

        assertThrows(
                IOException.class,
                () -> fallback.completeLevel(1)
        );

        assertTrue(
                fallback.getProgression().isCompleted(1)
        );

        assertTrue(
                fallback.getProgression().isUnlocked(2)
        );

        assertTrue(fallback.hasUnsavedProgress());

        assertEquals(3, repository.completedLevel);

        assertEquals(0, repository.saveCount);
    }

    // Test 10

    @Test
    void invalidRepositoryValuesShouldBeRejected() {

        for (int invalid : new int[]{
                -1,
                LevelRepository.getLevelCount() + 1
        }) {

            repository.completedLevel = invalid;

            AdventureProgressService restored =
                    new AdventureProgressService(
                            repository
                    );

            assertFalse(
                    restored.isPersistenceAvailable()
            );

            assertEquals(
                    0,
                    restored.getProgression()
                            .getHighestCompletedLevel()
            );

            assertTrue(
                    restored.getLoadFailure().isPresent()
            );
        }

        assertEquals(0, repository.saveCount);
    }

    // Test 11

    @Test
    void savingFailureShouldPreserveInMemoryCompletion() {

        repository.failSave = true;

        assertThrows(
                IOException.class,
                () -> service.completeLevel(1)
        );

        assertTrue(
                service.getProgression().isCompleted(1)
        );

        assertTrue(
                service.getProgression().isUnlocked(2)
        );

        assertTrue(service.hasUnsavedProgress());

        assertEquals(0, repository.completedLevel);

        assertEquals(0, repository.saveCount);
    }

    // Test 12

    @Test
    void shouldRetryUnsavedProgressAfterSaveFailure()
            throws IOException {

        repository.failSave = true;

        assertThrows(
                IOException.class,
                () -> service.completeLevel(1)
        );

        repository.failSave = false;

        service.savePendingProgress();

        assertEquals(1, repository.completedLevel);

        assertEquals(1, repository.saveCount);

        assertFalse(service.hasUnsavedProgress());
    }

    // Test 13

    @Test
    void nextLevelCompletionShouldPersistPendingProgress()
            throws IOException {

        repository.failSave = true;

        assertThrows(
                IOException.class,
                () -> service.completeLevel(1)
        );

        repository.failSave = false;

        assertTrue(service.completeLevel(2));

        assertEquals(2, repository.completedLevel);

        assertFalse(service.hasUnsavedProgress());
    }

    // Test 14

    @Test
    void replayShouldRetryPreviouslyFailedSave()
            throws IOException {

        repository.failSave = true;

        assertThrows(
                IOException.class,
                () -> service.completeLevel(1)
        );

        repository.failSave = false;

        assertFalse(service.completeLevel(1));

        assertEquals(1, repository.completedLevel);

        assertEquals(1, repository.saveCount);

        assertFalse(service.hasUnsavedProgress());
    }

    // Test 15

    @Test
    void unchangedProgressShouldNotWriteToRepository()
            throws IOException {

        service.savePendingProgress();

        service.completeLevel(1);

        service.savePendingProgress();

        service.savePendingProgress();

        assertEquals(1, repository.saveCount);
    }

    // =====================================================
    // Actual file persistence integration
    // =====================================================

    // Test 16

    @Test
    void unlockedLevelsShouldSurviveApplicationRestart()
            throws IOException {

        Path progressFile = tempDirectory.resolve(
                "adventure-progress.properties"
        );

        AdventureProgressService firstApplication =
                new AdventureProgressService(
                        new FileAdventureProgressRepository(
                                progressFile
                        )
                );

        firstApplication.completeLevel(1);

        firstApplication.completeLevel(2);

        AdventureProgressService reopened =
                new AdventureProgressService(
                        new FileAdventureProgressRepository(
                                progressFile
                        )
                );

        assertTrue(
                reopened.getProgression().isCompleted(1)
        );

        assertTrue(
                reopened.getProgression().isCompleted(2)
        );

        assertTrue(
                reopened.getProgression().isUnlocked(3)
        );

        assertFalse(
                reopened.getProgression().isUnlocked(4)
        );

        assertFalse(reopened.hasUnsavedProgress());
    }

    // Test 17

    @Test
    void deletingAdventureSaveShouldPreserveUnlockedLevels()
            throws IOException {

        Path progressFile = tempDirectory.resolve(
                "adventure-progress.properties"
        );

        AdventureProgressService persistentService =
                new AdventureProgressService(
                        new FileAdventureProgressRepository(
                                progressFile
                        )
                );

        persistentService.completeLevel(1);

        persistentService.completeLevel(2);

        FileSaveGameRepository saveRepository =
                new FileSaveGameRepository(
                        tempDirectory
                );

        // Create a placeholder to represent an existing
        // unfinished Adventure save.

        Files.writeString(
                saveRepository.getFilePath(
                        GameMode.ADVENTURE
                ),
                "Unfinished Adventure save"
        );

        assertTrue(
                saveRepository.delete(GameMode.ADVENTURE)
        );

        AdventureProgressService reopened =
                new AdventureProgressService(
                        new FileAdventureProgressRepository(
                                progressFile
                        )
                );

        assertFalse(
                saveRepository.exists(GameMode.ADVENTURE)
        );

        assertEquals(
                2,
                reopened.getProgression()
                        .getHighestCompletedLevel()
        );

        assertTrue(
                reopened.getProgression().isUnlocked(3)
        );
    }

    // Test 18

    @Test
    void corruptedFileShouldRemainUnchangedAfterCompletion()
            throws IOException {

        Path progressFile = tempDirectory.resolve(
                "adventure-progress.properties"
        );

        String original =
                "Corrupted progression";

        Files.writeString(
                progressFile,
                original
        );

        AdventureProgressService fallback =
                new AdventureProgressService(
                        new FileAdventureProgressRepository(
                                progressFile
                        )
                );

        assertFalse(
                fallback.isPersistenceAvailable()
        );

        assertThrows(
                IOException.class,
                () -> fallback.completeLevel(1)
        );

        assertEquals(
                original,
                Files.readString(progressFile)
        );

        assertTrue(
                fallback.getProgression().isUnlocked(2)
        );
    }

    // Test 19

    @Test
    void shouldRejectNullRepository() {

        assertThrows(
                NullPointerException.class,
                () -> new AdventureProgressService(null)
        );
    }
}