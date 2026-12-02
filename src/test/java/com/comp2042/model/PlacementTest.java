
package com.comp2042.model;

import com.comp2042.util.FakeRandomSource;
import com.comp2042.util.PlacementFinder;
import com.comp2042.util.RandomSource;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlacementTest {

    // B10 - Unbounded placement loops

    private RandomSource limitedRandom(int... values) {

        return new RandomSource() {

            private int calls = 0;

            @Override
            public int nextInt(int bound) {

                if (calls >= 24) {

                    throw new AssertionError(
                            "Placement exceeded the random attempt limit"
                    );
                }

                int value = values[calls % values.length];

                calls++;

                return Math.floorMod(value, bound);
            }
        };
    }

    private Set<GridPoint> allCells(
            int width, int height) {

        Set<GridPoint> cells = new HashSet<>();

        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                cells.add(new GridPoint(x, y));
            }
        }

        return cells;
    }

    private void fillBoardExcept(
            Obstacle obstacle,
            Snake snake,
            int width,
            int height,
            Set<GridPoint> reserved) {

        for (GridPoint position : allCells(width, height)) {

            if (!reserved.contains(position)
                    && !snake.getHead().equals(position)
                    && !snake.getBody().contains(position)) {

                obstacle.getObstacles().add(position);
            }
        }
    }

    private void add49Obstacles(Obstacle obstacle) {

        for (int y = 0; y < 5; y++) {

            for (int x = 0; x < 10; x++) {

                GridPoint position = new GridPoint(x, y);

                // Reserve the current coin position.
                if (!position.equals(new GridPoint(0, 0))) {

                    obstacle.getObstacles().add(position);
                }
            }
        }
    }

    @Test
    void shouldSelectPositionOnEmptyBoard() {

        Optional<GridPoint> result =
                PlacementFinder.findAvailablePosition(
                        5,
                        5,
                        Set.of(),
                        new FakeRandomSource(1, 0)
                );

        assertTrue(result.isPresent());

        assertEquals(
                new GridPoint(1, 0),
                result.get()
        );
    }

    @Test
    void shouldFindOnlyRemainingAvailablePosition() {

        Set<GridPoint> occupied = allCells(5, 5);

        GridPoint available = new GridPoint(4, 4);

        occupied.remove(available);

        Optional<GridPoint> result =
                PlacementFinder.findAvailablePosition(
                        5,
                        5,
                        occupied,
                        limitedRandom(0)
                );

        assertTrue(result.isPresent());

        assertEquals(
                available,
                result.get()
        );
    }

    @Test
    void shouldReturnEmptyWhenBoardIsFullyOccupied() {

        Set<GridPoint> occupied = allCells(5, 5);

        Optional<GridPoint> result =
                PlacementFinder.findAvailablePosition(
                        5,
                        5,
                        occupied,
                        limitedRandom(0)
                );

        assertTrue(
                result.isEmpty(),
                "A full board must return no available position"
        );
    }

    @Test
    void shouldExcludeAllOccupiedPositions() {

        Set<GridPoint> occupied = Set.of(
                new GridPoint(0, 0),
                new GridPoint(1, 0),
                new GridPoint(2, 0)
        );

        Optional<GridPoint> result =
                PlacementFinder.findAvailablePosition(
                        5,
                        5,
                        occupied,
                        limitedRandom(0)
                );

        assertTrue(result.isPresent());

        assertFalse(
                occupied.contains(result.get()),
                "Placement must exclude occupied cells"
        );
    }

    @Test
    void shouldNotGenerateObstaclesWhenNoSpaceRemains() {

        Obstacle obstacle = new Obstacle(
                5, 5, limitedRandom(0)
        );

        Snake snake = new Snake(
                5, 5, false, obstacle
        );

        GridPoint coinPosition = new GridPoint(0, 0);

        fillBoardExcept(
                obstacle,
                snake,
                5,
                5,
                Set.of(coinPosition)
        );

        int initialCount =
                obstacle.getObstacles().size();

        obstacle.generateObstacles(
                snake,
                coinPosition,
                3
        );

        assertEquals(
                initialCount,
                obstacle.getObstacles().size(),
                "No obstacles should be added to a full board"
        );
    }

    @Test
    void shouldLimitObstacleGenerationToAvailableCells() {

        Obstacle obstacle = new Obstacle(
                5,
                5,
                limitedRandom(4, 4, 4, 3)
        );

        Snake snake = new Snake(
                5, 5, false, obstacle
        );

        GridPoint coinPosition = new GridPoint(0, 0);

        GridPoint availableOne = new GridPoint(4, 4);
        GridPoint availableTwo = new GridPoint(4, 3);

        fillBoardExcept(
                obstacle,
                snake,
                5,
                5,
                Set.of(
                        coinPosition,
                        availableOne,
                        availableTwo
                )
        );

        int initialCount =
                obstacle.getObstacles().size();

        // Request five obstacles, but only two cells are free.
        obstacle.generateObstacles(
                snake,
                coinPosition,
                5
        );

        assertEquals(
                initialCount + 2,
                obstacle.getObstacles().size()
        );

        assertTrue(
                obstacle.getObstacles().contains(availableOne)
        );

        assertTrue(
                obstacle.getObstacles().contains(availableTwo)
        );

        assertFalse(
                obstacle.getObstacles().contains(coinPosition)
        );

        assertEquals(
                obstacle.getObstacles().size(),
                new HashSet<>(
                        obstacle.getObstacles()
                ).size(),
                "Duplicate obstacles must not be generated"
        );
    }

    @Test
    void shouldNotExceedMaximumObstacleLimit() {

        Obstacle obstacle = new Obstacle(
                10,
                10,
                limitedRandom(9, 9, 8, 8, 7, 7)
        );

        Snake snake = new Snake(
                10, 10, false, obstacle
        );

        add49Obstacles(obstacle);

        assertEquals(
                49,
                obstacle.getObstacles().size()
        );

        // Only one additional obstacle should be permitted.
        obstacle.generateObstacles(
                snake,
                new GridPoint(0, 0),
                3
        );

        assertEquals(
                50,
                obstacle.getObstacles().size(),
                "Obstacle generation must not exceed the limit"
        );
    }

    @Test
    void shouldNotGenerateObstaclesAtMaximumLimit() {

        Obstacle obstacle = new Obstacle(
                10,
                10,
                limitedRandom(9, 9)
        );

        Snake snake = new Snake(
                10, 10, false, obstacle
        );

        add49Obstacles(obstacle);

        obstacle.getObstacles().add(
                new GridPoint(8, 8)
        );

        assertEquals(
                50,
                obstacle.getObstacles().size()
        );

        obstacle.generateObstacles(
                snake,
                new GridPoint(0, 0),
                1
        );

        assertEquals(
                50,
                obstacle.getObstacles().size(),
                "No obstacles should be added at the maximum limit"
        );
    }
}
