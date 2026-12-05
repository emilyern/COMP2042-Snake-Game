package com.comp2042.model;

import java.util.List;
import java.util.Objects;

public final class AdventureBoardSetup {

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

    private AdventureBoardSetup() {
    }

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