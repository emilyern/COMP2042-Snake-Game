
package com.comp2042.model;

import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.powerup.CoinType;

import com.comp2042.model.save.CoinSnapshot;
import com.comp2042.model.save.GameConfigurationSnapshot;
import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.SnakeSnapshot;

import com.comp2042.util.DefaultRandomSource;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardStateRestorerTest {

    // =====================================================
    // Test helpers
    // =====================================================

    private GameConfig endlessConfig() {

        return new GameConfig(
                20,
                20,
                true,
                Difficulty.NORMAL,
                GameMode.ENDLESS
        );
    }

    private GameConfig adventureConfig() {

        return GameConfig.forAdventureLevel(
                LevelRepository.getLevel(1)
        );
    }

    private GameConfigurationSnapshot captureConfig(
            GameConfig config) {

        return new GameConfigurationSnapshot(
                config.getGameMode(),
                config.getWidth(),
                config.getHeight(),
                config.isPowerUp(),
                config.isBorderWrapping(),
                config.getMovementRate(),
                config.getDifficultyProfile(),
                config.getLevelConfig()
                        .map(level -> level.levelNumber())
                        .orElse(0)
        );
    }

    private GameSnapshot createSnapshot(
            List<GridPoint> body,
            List<GridPoint> obstacles) {

        GameConfigurationSnapshot config =
                captureConfig(endlessConfig());

        return new GameSnapshot(
                config,
                new SnakeSnapshot(
                        body,
                        Direction.UP,
                        Direction.UP,
                        false
                ),
                new CoinSnapshot(
                        new GridPoint(10, 10),
                        CoinType.NORMAL
                ),
                obstacles,
                15,
                2,
                398,
                config.baseMovementRate(),
                List.of(),
                0L
        );
    }

    private List<GridPoint> validBody() {

        return List.of(
                new GridPoint(5, 5),
                new GridPoint(5, 6),
                new GridPoint(5, 7)
        );
    }

    private List<GridPoint> validObstacles() {

        return List.of(
                new GridPoint(2, 2),
                new GridPoint(3, 2),
                new GridPoint(8, 8)
        );
    }

    // =====================================================
    // Configuration restoration
    // =====================================================

    // Test 1

    @Test
    void shouldRestoreEndlessConfiguration() {

        GameConfigurationSnapshot original =
                captureConfig(endlessConfig());

        GameConfig restored =
                BoardStateRestorer.restoreConfiguration(
                        original
                );

        assertEquals(
                original,
                captureConfig(restored)
        );

        assertEquals(
                GameMode.ENDLESS,
                restored.getGameMode()
        );

        assertEquals(
                Difficulty.NORMAL,
                restored.getDifficultyProfile()
        );
    }

    // Test 2

    @Test
    void shouldRestoreAdventureConfiguration() {

        GameConfigurationSnapshot original =
                captureConfig(adventureConfig());

        GameConfig restored =
                BoardStateRestorer.restoreConfiguration(
                        original
                );

        assertEquals(
                original,
                captureConfig(restored)
        );

        assertEquals(
                GameMode.ADVENTURE,
                restored.getGameMode()
        );

        assertEquals(
                1,
                restored.getLevelConfig()
                        .orElseThrow()
                        .levelNumber()
        );
    }

    // Test 3

    @Test
    void shouldRejectIncompatibleAdventureDimensions() {

        GameConfigurationSnapshot original =
                captureConfig(adventureConfig());

        GameConfigurationSnapshot modified =
                new GameConfigurationSnapshot(
                        original.mode(),
                        original.width() + 1,
                        original.height(),
                        original.powerUpsEnabled(),
                        original.noBorder(),
                        original.baseMovementRate(),
                        original.difficulty(),
                        original.levelNumber()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardStateRestorer
                        .restoreConfiguration(modified)
        );
    }

    // Test 4

    @Test
    void shouldRejectIncompatibleAdventurePowerUps() {

        GameConfigurationSnapshot original =
                captureConfig(adventureConfig());

        GameConfigurationSnapshot modified =
                new GameConfigurationSnapshot(
                        original.mode(),
                        original.width(),
                        original.height(),
                        !original.powerUpsEnabled(),
                        original.noBorder(),
                        original.baseMovementRate(),
                        original.difficulty(),
                        original.levelNumber()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardStateRestorer
                        .restoreConfiguration(modified)
        );
    }

    // Test 5

    @Test
    void shouldRejectIncompatibleBorderConfiguration() {

        GameConfigurationSnapshot original =
                captureConfig(endlessConfig());

        GameConfigurationSnapshot modified =
                new GameConfigurationSnapshot(
                        original.mode(),
                        original.width(),
                        original.height(),
                        original.powerUpsEnabled(),
                        !original.noBorder(),
                        original.baseMovementRate(),
                        original.difficulty(),
                        original.levelNumber()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardStateRestorer
                        .restoreConfiguration(modified)
        );
    }

    // Test 6

    @Test
    void shouldRejectIncompatibleMovementRate() {

        GameConfigurationSnapshot original =
                captureConfig(endlessConfig());

        GameConfigurationSnapshot modified =
                new GameConfigurationSnapshot(
                        original.mode(),
                        original.width(),
                        original.height(),
                        original.powerUpsEnabled(),
                        original.noBorder(),
                        original.baseMovementRate() + 1.0,
                        original.difficulty(),
                        original.levelNumber()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardStateRestorer
                        .restoreConfiguration(modified)
        );
    }

    // Test 7

    @Test
    void shouldRejectNullConfigurationSnapshot() {

        assertThrows(
                NullPointerException.class,
                () -> BoardStateRestorer
                        .restoreConfiguration(null)
        );
    }

    // =====================================================
    // Snake body validation
    // =====================================================

    // Test 8

    @Test
    void shouldAcceptConnectedSnakeBody() {

        GameSnapshot snapshot =
                createSnapshot(
                        validBody(),
                        validObstacles()
                );

        assertDoesNotThrow(
                () -> BoardStateRestorer
                        .validateSnakeBody(snapshot)
        );
    }

    // Test 9

    @Test
    void shouldAcceptHorizontalBorderWrapping() {

        List<GridPoint> body =
                List.of(
                        new GridPoint(0, 5),
                        new GridPoint(19, 5),
                        new GridPoint(18, 5)
                );

        GameSnapshot snapshot =
                createSnapshot(body, List.of());

        assertDoesNotThrow(
                () -> BoardStateRestorer
                        .validateSnakeBody(snapshot)
        );
    }

    // Test 10

    @Test
    void shouldAcceptVerticalBorderWrapping() {

        List<GridPoint> body =
                List.of(
                        new GridPoint(5, 0),
                        new GridPoint(5, 19),
                        new GridPoint(5, 18)
                );

        GameSnapshot snapshot =
                createSnapshot(body, List.of());

        assertDoesNotThrow(
                () -> BoardStateRestorer
                        .validateSnakeBody(snapshot)
        );
    }

    // Test 11

    @Test
    void shouldRejectDisconnectedSnakeBody() {

        List<GridPoint> body =
                List.of(
                        new GridPoint(5, 5),
                        new GridPoint(5, 8)
                );

        GameSnapshot snapshot =
                createSnapshot(body, List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardStateRestorer
                        .validateSnakeBody(snapshot)
        );
    }

    // Test 12

    @Test
    void shouldRejectDiagonallyConnectedSnakeBody() {

        List<GridPoint> body =
                List.of(
                        new GridPoint(5, 5),
                        new GridPoint(6, 6)
                );

        GameSnapshot snapshot =
                createSnapshot(body, List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardStateRestorer
                        .validateSnakeBody(snapshot)
        );
    }

    // =====================================================
    // Obstacle restoration
    // =====================================================

    // Test 13

    @Test
    void shouldRestoreExactObstaclePositions() {

        GameSnapshot snapshot =
                createSnapshot(
                        validBody(),
                        validObstacles()
                );

        Obstacle restored =
                BoardStateRestorer.restoreObstacles(
                        snapshot,
                        new DefaultRandomSource()
                );

        assertEquals(
                new HashSet<>(snapshot.obstacles()),
                new HashSet<>(restored.getObstacles())
        );

        assertEquals(
                snapshot.obstacles().size(),
                restored.getObstacles().size()
        );
    }

    // Test 14

    @Test
    void shouldRestoreEmptyObstacleCollection() {

        GameSnapshot snapshot =
                createSnapshot(
                        validBody(),
                        List.of()
                );

        Obstacle restored =
                BoardStateRestorer.restoreObstacles(
                        snapshot,
                        new DefaultRandomSource()
                );

        assertTrue(
                restored.getObstacles().isEmpty()
        );
    }

    // Test 15

    @Test
    void shouldRejectNullRestorationDependencies() {

        GameSnapshot snapshot =
                createSnapshot(
                        validBody(),
                        validObstacles()
                );

        assertThrows(
                NullPointerException.class,
                () -> BoardStateRestorer
                        .restoreObstacles(
                                null,
                                new DefaultRandomSource()
                        )
        );

        assertThrows(
                NullPointerException.class,
                () -> BoardStateRestorer
                        .restoreObstacles(
                                snapshot,
                                null
                        )
        );

        assertThrows(
                NullPointerException.class,
                () -> BoardStateRestorer
                        .validateSnakeBody(null)
        );
    }

    // Test 16

    @Test
    void shouldRejectInvalidBodyBeforeObstacleRestoration() {

        GameSnapshot snapshot =
                createSnapshot(
                        List.of(
                                new GridPoint(5, 5),
                                new GridPoint(7, 7)
                        ),
                        validObstacles()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> BoardStateRestorer
                        .restoreObstacles(
                                snapshot,
                                new DefaultRandomSource()
                        )
        );
    }
}
