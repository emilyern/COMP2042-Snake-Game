package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObstacleEncapsulationTest {

    @Test
    void shouldPreventExternalObstacleAddition() {

        Obstacle obstacle =
                new Obstacle(20, 20);

        ArrayList<GridPoint> returnedObstacles =
                obstacle.getObstacles();

        returnedObstacles.add(
                new GridPoint(1, 1)
        );

        assertTrue(
                obstacle.getObstacles().isEmpty()
        );
    }

    @Test
    void shouldPreventExternalObstacleRemoval() {

        Obstacle obstacle =
                new Obstacle(20, 20);

        GridPoint position =
                new GridPoint(1, 1);

        obstacle.addObstacle(position);

        obstacle.getObstacles().clear();

        assertEquals(
                List.of(position),
                obstacle.getObstacles()
        );
    }

    @Test
    void shouldReturnIndependentObstacleSnapshots() {

        Obstacle obstacle =
                new Obstacle(20, 20);

        GridPoint firstPosition =
                new GridPoint(1, 1);

        GridPoint secondPosition =
                new GridPoint(2, 2);

        obstacle.addObstacle(firstPosition);

        ArrayList<GridPoint> snapshot =
                obstacle.getObstacles();

        obstacle.addObstacle(secondPosition);

        assertEquals(
                List.of(firstPosition),
                snapshot
        );

        assertEquals(
                List.of(
                        firstPosition,
                        secondPosition
                ),
                obstacle.getObstacles()
        );
    }

    @Test
    void shouldPreserveInternalObstacleInsertion() {

        Obstacle obstacle =
                new Obstacle(20, 20);

        List<GridPoint> positions = List.of(
                new GridPoint(1, 1),
                new GridPoint(2, 2),
                new GridPoint(3, 3)
        );

        obstacle.addObstacles(positions);

        assertEquals(
                positions,
                obstacle.getObstacles()
        );
    }

    @Test
    void shouldResetInternalObstacleCollection() {

        Obstacle obstacle =
                new Obstacle(20, 20);

        obstacle.addObstacle(
                new GridPoint(1, 1)
        );

        obstacle.reset();

        assertTrue(
                obstacle.getObstacles().isEmpty()
        );
    }

    @Test
    void shouldKeepObstacleInstancesIndependent() {

        Obstacle firstObstacle =
                new Obstacle(20, 20);

        Obstacle secondObstacle =
                new Obstacle(20, 20);

        firstObstacle.addObstacle(
                new GridPoint(1, 1)
        );

        assertEquals(
                1,
                firstObstacle.getObstacles().size()
        );

        assertTrue(
                secondObstacle.getObstacles().isEmpty()
        );
    }
}