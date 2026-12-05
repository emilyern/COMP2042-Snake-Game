
package com.comp2042.model;

import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.save.GameConfigurationSnapshot;
import com.comp2042.model.save.GameSnapshot;

import com.comp2042.util.RandomSource;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * F11 - Reconstructs board configuration and obstacles
 * from a validated gameplay snapshot.
 */
public final class BoardStateRestorer {

    private BoardStateRestorer() {
    }

    // =====================================================
    // Restore game configuration
    // =====================================================

    public static GameConfig restoreConfiguration(
            GameConfigurationSnapshot snapshot) {

        Objects.requireNonNull(
                snapshot,
                "Configuration snapshot must not be null"
        );

        GameConfig config = switch (snapshot.mode()) {

            case ADVENTURE ->
                    GameConfig.forAdventureLevel(
                            LevelRepository.getLevel(
                                    snapshot.levelNumber()
                            )
                    );

            case ENDLESS ->
                    new GameConfig(
                            snapshot.width(),
                            snapshot.height(),
                            snapshot.powerUpsEnabled(),
                            snapshot.difficulty(),
                            GameMode.ENDLESS
                    );
        };

        validateConfiguration(snapshot, config);

        return config;
    }

    // =====================================================
    // Configuration compatibility
    // =====================================================

    private static void validateConfiguration(
            GameConfigurationSnapshot snapshot,
            GameConfig config) {

        if (snapshot.mode() != config.getGameMode()) {

            throw new IllegalArgumentException(
                    "Saved game mode is incompatible"
            );
        }

        if (snapshot.width() != config.getWidth()
                || snapshot.height() != config.getHeight()) {

            throw new IllegalArgumentException(
                    "Saved board dimensions are incompatible"
            );
        }

        if (snapshot.powerUpsEnabled() != config.isPowerUp()) {

            throw new IllegalArgumentException(
                    "Saved power-up configuration is incompatible"
            );
        }

        if (snapshot.noBorder() != config.isBorderWrapping()) {

            throw new IllegalArgumentException(
                    "Saved border configuration is incompatible"
            );
        }

        if (Double.compare(
                snapshot.baseMovementRate(),
                config.getMovementRate()
        ) != 0) {

            throw new IllegalArgumentException(
                    "Saved movement rate is incompatible"
            );
        }

        if (snapshot.difficulty() != null
                && snapshot.difficulty()
                != config.getDifficultyProfile()) {

            throw new IllegalArgumentException(
                    "Saved difficulty is incompatible"
            );
        }
    }

    // =====================================================
    // Snake body continuity validation
    // =====================================================

    public static void validateSnakeBody(
            GameSnapshot snapshot) {

        Objects.requireNonNull(
                snapshot,
                "Game snapshot must not be null"
        );

        List<GridPoint> body =
                snapshot.snake().body();

        int width =
                snapshot.configuration().width();

        int height =
                snapshot.configuration().height();

        for (int index = 1;
             index < body.size();
             index++) {

            GridPoint previous =
                    body.get(index - 1);

            GridPoint current =
                    body.get(index);

            if (!areAdjacent(
                    previous,
                    current,
                    width,
                    height
            )) {

                throw new IllegalArgumentException(
                        "Disconnected snake body at index "
                                + index
                );
            }
        }
    }

    private static boolean areAdjacent(
            GridPoint first,
            GridPoint second,
            int width,
            int height) {

        int dx =
                Math.abs(first.x() - second.x());

        int dy =
                Math.abs(first.y() - second.y());

        boolean horizontallyAdjacent =
                dy == 0
                        && (dx == 1 || dx == width - 1);

        boolean verticallyAdjacent =
                dx == 0
                        && (dy == 1 || dy == height - 1);

        return horizontallyAdjacent
                || verticallyAdjacent;
    }

    // =====================================================
    // Restore obstacle positions
    // =====================================================

    public static Obstacle restoreObstacles(
            GameSnapshot snapshot,
            RandomSource randomSource) {

        Objects.requireNonNull(
                snapshot,
                "Game snapshot must not be null"
        );

        Objects.requireNonNull(
                randomSource,
                "Random source must not be null"
        );

        validateSnakeBody(snapshot);

        GameConfigurationSnapshot config =
                snapshot.configuration();

        Obstacle obstacle =
                new Obstacle(
                        config.width(),
                        config.height(),
                        randomSource
                );

        // Remove any existing positions before restoring.
        obstacle.reset();

        // Restore saved positions directly.
        // Do not randomly generate replacement obstacles.
        obstacle.addObstacles(
                snapshot.obstacles()
        );

        // Verify that the restored positions match the save.
        if (!new HashSet<>(
                obstacle.getObstacles()
        ).equals(
                new HashSet<>(snapshot.obstacles())
        )) {

            throw new IllegalStateException(
                    "Obstacle restoration was unsuccessful"
            );
        }

        return obstacle;
    }
}
