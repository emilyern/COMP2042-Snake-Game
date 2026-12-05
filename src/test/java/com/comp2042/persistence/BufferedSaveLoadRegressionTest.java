package com.comp2042.persistence;

import com.comp2042.controller.InputState;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SnakeSnapshot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F13 - Disk-based regression tests for buffered
 * movement and backward-compatible saved games.
 */
class BufferedSaveLoadRegressionTest {

    @TempDir
    Path directory;

    // =====================================================
    // Test fixture helpers
    // =====================================================

    private SavedGame withSnake(
            SavedGame original,
            SnakeSnapshot snake) {

        GameSnapshot old = original.snapshot();

        return original.withSnapshot(

                new GameSnapshot(
                        old.configuration(),
                        snake,
                        old.coin(),
                        old.obstacles(),
                        old.score(),
                        old.coinsCollected(),
                        old.coinTarget(),
                        old.movementRate(),
                        old.activePowerUps(),
                        old.shieldRecoveryNanos()
                ),

                original.savedAt()
        );
    }

    /**
     * Creates a saved game with two pending directions.
     *
     * Current movement: UP
     * First pending direction: LEFT
     * Second pending direction: DOWN
     */
    private SavedGame buffered(SavedGame original) {

        return withSnake(

                original,

                new SnakeSnapshot(
                        original.snapshot().snake().body(),
                        Direction.LEFT,
                        Direction.UP,
                        true,
                        Direction.DOWN
                )
        );
    }

    /**
     * Writes a test fixture directly to the save file.
     */
    private void writeProperties(
            FileSaveGameRepository repository,
            SavedGame original,
            Properties properties)
            throws IOException {

        Path file =
                repository.getFilePath(
                        original.mode()
                );

        Files.createDirectories(
                file.getParent()
        );

        try (var writer =
                     Files.newBufferedWriter(file)) {

            properties.store(
                    writer,
                    "F13 regression fixture"
            );
        }
    }

    /**
     * Reads the actual properties stored on disk.
     */
    private Properties readProperties(
            FileSaveGameRepository repository,
            SavedGame original)
            throws IOException {

        Properties properties = new Properties();

        try (var reader =
                     Files.newBufferedReader(
                             repository.getFilePath(
                                     original.mode()
                             )
                     )) {

            properties.load(reader);
        }

        return properties;
    }

    /**
     * Verifies persistence and FIFO movement restoration.
     */
    private void assertBufferedRoundTrip(
            SavedGame original)
            throws IOException {

        SavedGame expected = buffered(original);

        new FileSaveGameRepository(directory)
                .save(expected);

        // Create a separate repository instance
        // to simulate reopening the application.

        SavedGame loaded =
                new FileSaveGameRepository(directory)
                        .load(expected.mode())
                        .orElseThrow();

        assertEquals(expected, loaded);

        InputState state = new InputState();

        state.restore(
                loaded.snapshot().snake()
        );

        // Both pending directions must be restored.

        assertEquals(
                List.of(
                        Direction.LEFT,
                        Direction.DOWN
                ),
                state.getPendingDirections()
        );

        assertEquals(
                Direction.LEFT,
                state.getDirection()
        );

        assertEquals(
                Direction.UP,
                state.getLastDirection()
        );

        // Complete the first movement tick.

        state.clearKeyPressed();

        assertEquals(
                Direction.DOWN,
                state.getDirection()
        );

        assertEquals(
                Direction.LEFT,
                state.getLastDirection()
        );

        // Complete the second movement tick.

        state.clearKeyPressed();

        assertEquals(
                Direction.DOWN,
                state.getDirection()
        );

        assertTrue(
                state.getPendingDirections().isEmpty()
        );

        assertFalse(
                state.isKeyPressed()
        );
    }

    // =====================================================
    // Test 1 - Endless saved game
    // =====================================================

    @Test
    void shouldRestoreTwoTurnsFromEndlessSave()
            throws IOException {

        assertBufferedRoundTrip(
                SaveGameTestData.endless()
        );
    }

    // =====================================================
    // Test 2 - Adventure saved game
    // =====================================================

    @Test
    void shouldRestoreTwoTurnsFromAdventureSave()
            throws IOException {

        assertBufferedRoundTrip(
                SaveGameTestData.adventure()
        );
    }

    // =====================================================
    // Test 3 - Active power-up compatibility
    // =====================================================

    @Test
    void shouldPreserveBufferedTurnsAndActivePowerUps()
            throws IOException {

        assertBufferedRoundTrip(
                SaveGameTestData.endlessWithPowerUps()
        );
    }

    // =====================================================
    // Test 4 - Legacy save migration
    // =====================================================

    @Test
    void shouldLoadLegacySaveAndRewriteAsVersionTwo()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        SavedGame legacy =
                withSnake(

                        original,

                        new SnakeSnapshot(
                                original.snapshot()
                                        .snake()
                                        .body(),

                                Direction.LEFT,

                                Direction.UP,

                                true
                        )
                );

        FileSaveGameRepository repository =
                new FileSaveGameRepository(directory);

        Properties properties =
                SaveGameCodec.encode(legacy);

        // Simulate an original F11 Version 1 save.

        properties.setProperty(
                "version",
                "1"
        );

        properties.remove(
                "snake.secondPendingDirection"
        );

        writeProperties(
                repository,
                legacy,
                properties
        );

        SavedGame loaded =
                repository.load(legacy.mode())
                        .orElseThrow();

        assertEquals(
                legacy,
                loaded
        );

        InputState state = new InputState();

        state.restore(
                loaded.snapshot().snake()
        );

        // Version 1 contains only one pending direction.

        assertEquals(
                List.of(Direction.LEFT),
                state.getPendingDirections()
        );

        // F13 allows another direction to be queued.

        assertTrue(
                state.tryChangeDirection(
                        Direction.DOWN
                )
        );

        SavedGame upgraded =
                withSnake(
                        loaded,
                        state.snapshot(
                                loaded.snapshot()
                                        .snake()
                                        .body()
                        )
                );

        repository.save(upgraded);

        Properties rewritten =
                readProperties(
                        repository,
                        upgraded
                );

        // Resaving must upgrade the format automatically.

        assertEquals(
                "2",
                rewritten.getProperty("version")
        );

        assertEquals(
                "DOWN",
                rewritten.getProperty(
                        "snake.secondPendingDirection"
                )
        );

        assertEquals(
                upgraded,
                repository.load(upgraded.mode())
                        .orElseThrow()
        );
    }

    // =====================================================
    // Test 5 - Redundant legacy input
    // =====================================================

    @Test
    void shouldNormaliseRedundantLegacyDirection()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        SavedGame legacy =
                withSnake(

                        original,

                        new SnakeSnapshot(

                                original.snapshot()
                                        .snake()
                                        .body(),

                                Direction.UP,

                                Direction.UP,

                                true
                        )
                );

        FileSaveGameRepository repository =
                new FileSaveGameRepository(directory);

        Properties properties =
                SaveGameCodec.encode(legacy);

        properties.setProperty(
                "version",
                "1"
        );

        properties.remove(
                "snake.secondPendingDirection"
        );

        writeProperties(
                repository,
                legacy,
                properties
        );

        InputState state = new InputState();

        state.restore(
                repository.load(legacy.mode())
                        .orElseThrow()
                        .snapshot()
                        .snake()
        );

        // Redundant movement is removed without
        // changing the actual movement direction.

        assertEquals(
                Direction.UP,
                state.getDirection()
        );

        assertFalse(
                state.isKeyPressed()
        );

        assertTrue(
                state.tryChangeDirection(
                        Direction.LEFT
                )
        );

        assertTrue(
                state.tryChangeDirection(
                        Direction.DOWN
                )
        );

        assertEquals(
                List.of(
                        Direction.LEFT,
                        Direction.DOWN
                ),
                state.getPendingDirections()
        );
    }

    // =====================================================
    // Test 6 - Save after consuming the first direction
    // =====================================================

    @Test
    void shouldPreserveRemainingTurnAfterFirstTick()
            throws IOException {

        SavedGame original =
                buffered(
                        SaveGameTestData.endless()
                );

        InputState state = new InputState();

        state.restore(
                original.snapshot().snake()
        );

        // Execute the first queued movement.

        state.clearKeyPressed();

        // Represent the body after moving left.

        List<GridPoint> movedBody =
                List.of(
                        new GridPoint(4, 5),
                        new GridPoint(5, 5),
                        new GridPoint(5, 6)
                );

        SavedGame updated =
                withSnake(
                        original,
                        state.snapshot(movedBody)
                );

        FileSaveGameRepository repository =
                new FileSaveGameRepository(directory);

        repository.save(updated);

        SavedGame loaded =
                new FileSaveGameRepository(directory)
                        .load(updated.mode())
                        .orElseThrow();

        assertEquals(
                updated,
                loaded
        );

        InputState restored = new InputState();

        restored.restore(
                loaded.snapshot().snake()
        );

        // Only the remaining direction should be restored.

        assertEquals(
                List.of(Direction.DOWN),
                restored.getPendingDirections()
        );

        assertEquals(
                Direction.LEFT,
                restored.getLastDirection()
        );

        assertNull(
                loaded.snapshot()
                        .snake()
                        .secondPendingDirection()
        );

        restored.clearKeyPressed();

        assertFalse(
                restored.isKeyPressed()
        );

        assertEquals(
                Direction.DOWN,
                restored.getDirection()
        );
    }

    // =====================================================
    // Test 7 - Corrupted saved movement
    // =====================================================

    @Test
    void shouldRejectCorruptedBufferedSaveWithoutDeletingFile()
            throws IOException {

        SavedGame original =
                buffered(
                        SaveGameTestData.endless()
                );

        FileSaveGameRepository repository =
                new FileSaveGameRepository(directory);

        Properties properties =
                SaveGameCodec.encode(original);

        // RIGHT is opposite to the first pending
        // direction, LEFT.

        properties.setProperty(
                "snake.secondPendingDirection",
                "RIGHT"
        );

        writeProperties(
                repository,
                original,
                properties
        );

        assertThrows(
                IOException.class,
                () -> repository.load(original.mode())
        );

        // Rejecting a corrupted save must not
        // automatically delete the user's file.

        assertTrue(
                Files.exists(
                        repository.getFilePath(
                                original.mode()
                        )
                )
        );

        // A Version 2 save must also contain
        // the second pending direction property.

        properties.remove(
                "snake.secondPendingDirection"
        );

        writeProperties(
                repository,
                original,
                properties
        );

        assertThrows(
                IOException.class,
                () -> repository.load(original.mode())
        );

        assertTrue(
                Files.exists(
                        repository.getFilePath(
                                original.mode()
                        )
                )
        );
    }
}