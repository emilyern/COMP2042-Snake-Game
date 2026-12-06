package com.comp2042.model;

import java.util.List;
import java.util.Objects;

/**
 * Initialises the obstacle layout for Adventure gameplay.
 *
 * <p>Obstacles are selected from a predefined sequence of
 * grid positions according to the configured level's
 * initial obstacle count. This provides deterministic
 * board layouts instead of randomly generating the
 * initial obstacles on every attempt.</p>
 *
 * <p>The available coin capacity is recalculated after
 * obstacle placement to keep the game objective consistent
 * with the available board space.</p>
 *
 * @see Game
 * @see GameConfig
 * @see Obstacle
 */
public final class AdventureBoardSetup {

    /**
     * Ordered obstacle positions used during Adventure
     * level initialisation.
     *
     * <p>Levels requiring more obstacles use a longer
     * prefix of this immutable list.</p>
     */
    private static final List<GridPoint> OBSTACLE_LAYOUT =
            List.of(
                    new GridPoint(4, 4),
                    new GridPoint(15, 15),
                    new GridPoint(4, 15),
                    new GridPoint(15, 4),
                    new GridPoint(8, 4),
                    new GridPoint(11, 15),
                    new GridPoint(4, 8),
                    new GridPoint(15, 11),
                    new GridPoint(8, 15),
                    new GridPoint(11, 4),
                    new GridPoint(2, 2),
                    new GridPoint(17, 17),
                    new GridPoint(2, 17),
                    new GridPoint(17, 2),
                    new GridPoint(15, 7)
            );

    /**
     * Prevents instantiation of this utility class.
     */
    private AdventureBoardSetup() {
    }

    /**
     * Initialises the obstacle layout using the current
     * game configuration.
     *
     * <p>Existing obstacles are removed before inserting
     * the configured number of predefined positions.
     * The game's maximum collectible coin count is
     * subsequently recalculated.</p>
     *
     * <p>The supplied game and obstacle models are
     * modified directly. The configured obstacle count
     * must be within the predefined layout capacity,
     * and the board must accommodate the selected
     * obstacle positions.</p>
     *
     * @param game the game containing the level configuration
     * @param obstacle the obstacle model to initialise
     * @throws NullPointerException if either argument is null
     * @throws IndexOutOfBoundsException if the configured
     *         obstacle count exceeds the available layout
     * @throws IllegalArgumentException if the configured
     *         obstacle count is negative
     */
    public static void initialise(
            Game game,
            Obstacle obstacle) {

        Objects.requireNonNull(game);
        Objects.requireNonNull(obstacle);

        obstacle.reset();

        int count =
                game.getConfig().getInitialObstacleCount();

        obstacle.addObstacles(
                OBSTACLE_LAYOUT.subList(0, count)
        );

        game.decMaxScore(
                obstacle.getObstacles().size()
        );
    }
}