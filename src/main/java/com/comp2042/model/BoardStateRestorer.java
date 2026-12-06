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
 *
 * <p>This utility class checks saved configuration
 * compatibility and snake body continuity before
 * reconstructing the relevant gameplay models.</p>
 *
 * <p>Adventure configurations are reconstructed from
 * the current level definitions, while Endless
 * configurations are reconstructed from the saved
 * dimensions, difficulty and power-up settings.</p>
 *
 * <p>Separating restoration from ordinary board
 * initialisation prevents randomly generated positions
 * from replacing the original saved gameplay state.</p>
 *
 * @see GameSnapshot
 * @see GameConfigurationSnapshot
 * @see GameConfig
 * @see Snake
 * @see Obstacle
 */
public final class BoardStateRestorer {

    /**
     * Prevents instantiation of this utility class.
     */
    private BoardStateRestorer() {
    }

    // =====================================================
    // Restore game configuration
    // =====================================================

    /**
     * Reconstructs a game configuration from saved
     * configuration data.
     *
     * <p>Adventure Mode obtains its configuration from
     * the corresponding level in {@link LevelRepository}.
     * Endless Mode uses the dimensions, power-up setting
     * and difficulty recorded in the snapshot.</p>
     *
     * <p>The reconstructed configuration is checked
     * against the saved values before being returned.</p>
     *
     * @param snapshot the saved game configuration
     * @return a reconstructed and compatible game configuration
     * @throws NullPointerException if the snapshot is null
     * @throws IllegalArgumentException if the saved
     *         configuration is invalid or incompatible
     *         with the reconstructed configuration
     */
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

    /**
     * Checks whether a reconstructed configuration
     * matches the saved configuration.
     *
     * <p>Compatibility requires matching game modes,
     * board dimensions, power-up availability, border
     * rules and base movement rates. Difficulty is
     * compared when the snapshot contains a difficulty
     * value.</p>
     *
     * <p>This method prevents incompatible saved settings
     * from being silently replaced by different runtime
     * configuration values.</p>
     *
     * @param snapshot the saved configuration values
     * @param config the reconstructed game configuration
     * @throws IllegalArgumentException if a required
     *         configuration property does not match
     */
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

    /**
     * Validates the continuity of the saved snake body.
     *
     * <p>Every consecutive pair of saved snake positions
     * must be horizontally or vertically adjacent.
     * Adjacency across opposite board boundaries is
     * permitted because the snake may previously have
     * crossed a boundary using border wrapping.</p>
     *
     * <p>This method checks body continuity only. Other
     * saved-state constraints are validated by the
     * snapshot and restoration components.</p>
     *
     * @param snapshot the saved gameplay state
     * @throws NullPointerException if the snapshot is null
     * @throws IllegalArgumentException if consecutive
     *         snake positions are disconnected
     */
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

    /**
     * Checks adjacency using ordinary and wrapped
     * board coordinates.
     *
     * <p>For valid distinct board positions, horizontal
     * adjacency requires an equal vertical coordinate
     * and a horizontal difference of one or the board
     * width minus one. Vertical adjacency follows the
     * corresponding rule using the board height.</p>
     *
     * <p>This method assumes that the supplied positions
     * and board dimensions have already been validated.</p>
     *
     * @param first the first grid position
     * @param second the second grid position
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @return {@code true} if the positions satisfy
     *         ordinary or wrapped adjacency
     */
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

    /**
     * Reconstructs the obstacle model using saved
     * obstacle positions.
     *
     * <p>The saved snake body is checked for continuity
     * before reconstruction. A new obstacle model is
     * then created using the saved board dimensions
     * and supplied random source.</p>
     *
     * <p>Saved obstacle positions are inserted directly
     * without random placement. The resulting set of
     * positions is compared with the saved set to
     * confirm successful restoration.</p>
     *
     * <p>The supplied random source remains available
     * for future obstacle generation during gameplay.</p>
     *
     * @param snapshot the saved gameplay state
     * @param randomSource the random source for future
     *                     obstacle generation
     * @return a new obstacle model containing the saved positions
     * @throws NullPointerException if either argument is null
     * @throws IllegalArgumentException if the saved snake
     *         body fails continuity validation
     * @throws IllegalStateException if the restored
     *         obstacle positions do not match the snapshot
     */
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