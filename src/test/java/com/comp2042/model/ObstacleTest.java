
package com.comp2042.model;

import com.comp2042.util.FakeRandomSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ObstacleTest {

    private static final int WIDTH = 6;
    private static final int HEIGHT = 5;


    private Obstacle generateObstacles(
            int amount, int... randomValues) {

        Obstacle obstacle = new Obstacle(
                WIDTH,
                HEIGHT,
                new FakeRandomSource(randomValues)
        );

        Snake snake = new Snake(
                WIDTH,
                HEIGHT,
                false,
                obstacle
        );

        GridPoint coinPosition = new GridPoint(2, 1);

        obstacle.generateObstacles(
                snake,
                coinPosition,
                amount
        );

        return obstacle;
    }


    // B06 - Obstacle boundary validation

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "5, 0",
            "0, 4",
            "5, 4",
            "2, 3"
    })
    void shouldGenerateObstacleAtValidCoordinate(
            int x, int y) {

        Obstacle obstacle = generateObstacles(1, x, y);

        assertEquals(
                new GridPoint(x, y),
                obstacle.getObstacles().get(0),
                "Obstacle must use the correct zero-based coordinates"
        );
    }

    @Test
    void shouldKeepAllObstaclesWithinBoardBoundaries() {

        Obstacle obstacle = generateObstacles(
                3,
                0, 0,
                5, 4,
                2, 0
        );

        for (GridPoint point : obstacle.getObstacles()) {

            assertTrue(
                    point.x() >= 0 && point.x() < WIDTH,
                    "Obstacle X-coordinate is outside the board"
            );

            assertTrue(
                    point.y() >= 0 && point.y() < HEIGHT,
                    "Obstacle Y-coordinate is outside the board"
            );
        }
    }

    @Test
    void shouldPreserveValidYCoordinates() {

        Obstacle obstacle = generateObstacles(
                2,
                0, 0,
                0, 4
        );

        assertEquals(
                0,
                obstacle.getObstacles().get(0).y()
        );

        assertEquals(
                HEIGHT - 1,
                obstacle.getObstacles().get(1).y()
        );
    }

    @Test
    void shouldGenerateRequestedNumberOfObstacles() {

        Obstacle obstacle = generateObstacles(
                3,
                0, 0,
                2, 0,
                4, 0
        );

        assertEquals(
                3,
                obstacle.getObstacles().size(),
                "The requested number of obstacles must be generated"
        );
    }
}
