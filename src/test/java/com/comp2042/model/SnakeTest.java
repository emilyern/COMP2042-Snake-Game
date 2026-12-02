
package com.comp2042.model;

import com.comp2042.util.FakeRandomSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class SnakeTest {

    private Snake snake;
    private Obstacle obstacle;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(20, 20);
        snake = new Snake(20, 20, false, obstacle);
    }

    // R04 - Snake model characterisation tests

    @Test
    void snakeStartsAtCentreOfBoard() {

        assertEquals(
                new GridPoint(10, 10),
                snake.getHead()
        );

        assertEquals(1, snake.getBody().size());

        assertEquals(
                new GridPoint(11, 10),
                snake.getBody().get(0)
        );

        assertFalse(snake.getDead());
    }

    @Test
    void snakeMovesLeft() {

        snake.move(Direction.LEFT);

        assertEquals(
                new GridPoint(9, 10),
                snake.getHead()
        );
    }

    @Test
    void snakeMovesRight() {

        snake.move(Direction.UP);
        snake.move(Direction.RIGHT);

        assertEquals(
                new GridPoint(11, 9),
                snake.getHead()
        );
    }

    @Test
    void snakeMovesUp() {

        snake.move(Direction.UP);

        assertEquals(
                new GridPoint(10, 9),
                snake.getHead()
        );
    }

    @Test
    void snakeMovesDown() {

        snake.move(Direction.DOWN);

        assertEquals(
                new GridPoint(10, 11),
                snake.getHead()
        );
    }

    @Test
    void snakeDiesWhenHittingWall() {

        for (int i = 0; i < 11; i++) {
            snake.move(Direction.LEFT);
        }

        assertTrue(snake.getDead());

        assertEquals(
                new GridPoint(0, 10),
                snake.getHead()
        );
    }

    @Test
    void snakeDiesWhenHittingObstacle() {

        obstacle.getObstacles().add(
                new GridPoint(9, 10));

        snake.move(Direction.LEFT);

        assertTrue(snake.getDead());

        assertEquals(
                new GridPoint(10, 10),
                snake.getHead()
        );
    }

    @Test
    void snakeWrapsAroundLeftBorder() {

        snake = new Snake(
                20, 20, true, obstacle);

        for (int i = 0; i < 11; i++) {
            snake.move(Direction.LEFT);
        }

        assertFalse(snake.getDead());

        assertEquals(
                new GridPoint(19, 10),
                snake.getHead()
        );
    }

    @Test
    void snakeWrapsAroundRightBorder() {

        snake = new Snake(
                20, 20, true, obstacle);

        snake.move(Direction.UP);

        for (int i = 0; i < 10; i++) {
            snake.move(Direction.RIGHT);
        }

        assertFalse(snake.getDead());

        assertEquals(
                new GridPoint(0, 9),
                snake.getHead()
        );
    }

    @Test
    void snakeWrapsAroundTopBorder() {

        snake = new Snake(
                20, 20, true, obstacle);

        for (int i = 0; i < 11; i++) {
            snake.move(Direction.UP);
        }

        assertFalse(snake.getDead());

        assertEquals(
                new GridPoint(10, 19),
                snake.getHead()
        );
    }

    @Test
    void snakeWrapsAroundBottomBorder() {

        snake = new Snake(
                20, 20, true, obstacle);

        for (int i = 0; i < 10; i++) {
            snake.move(Direction.DOWN);
        }

        assertFalse(snake.getDead());

        assertEquals(
                new GridPoint(10, 0),
                snake.getHead()
        );
    }

    @Test
    void snakeCanTemporarilyIgnoreBorders() {

        snake.ignoreBorders(true);

        for (int i = 0; i < 11; i++) {
            snake.move(Direction.LEFT);
        }

        assertFalse(snake.getDead());

        assertEquals(
                new GridPoint(19, 10),
                snake.getHead()
        );
    }

    @Test
    void snakeDetectsSelfCollision() {

        snake.move(Direction.LEFT);
        snake.move(Direction.UP);
        snake.move(Direction.RIGHT);
        snake.move(Direction.DOWN);

        assertTrue(snake.hitSelf());
        assertTrue(snake.getDead());
    }

    @Test
    void returnedBodyCannotModifyInternalBody() {

        snake.getBody().clear();

        assertEquals(
                1,
                snake.getBody().size()
        );
    }

    @Test
    void snakeReturnsCorrectBodyRotation() {

        snake.move(Direction.LEFT);
        snake.move(Direction.UP);
        snake.move(Direction.RIGHT);

        assertEquals(0, snake.getBodyDir(0));
        assertEquals(270, snake.getBodyDir(1));
        assertEquals(270, snake.getBodyDir(2));
        assertEquals(0, snake.getBodyDir(3));
    }

    // B08 - Obstacle collision after border wrapping

    private Obstacle createB08Obstacle() {

        return new Obstacle(
                5,
                5,
                new FakeRandomSource()
        );
    }

    private void moveToB08Boundary(
            Snake snake, Direction direction) {

        // Avoid moving directly into the initial snake body.
        if (direction == Direction.RIGHT) {

            snake.move(Direction.UP);

            assertFalse(snake.getDead());
        }

        snake.move(direction);

        assertFalse(snake.getDead());

        snake.move(direction);

        assertFalse(snake.getDead());
    }

    @ParameterizedTest
    @CsvSource({
            "LEFT, 4, 2",
            "RIGHT, 0, 1",
            "UP, 2, 4",
            "DOWN, 2, 0"
    })
    void shouldDetectObstacleCollisionAfterWrapping(
            Direction direction, int x, int y) {

        Obstacle obstacle = createB08Obstacle();

        Snake snake = new Snake(
                5, 5, true, obstacle);

        obstacle.getObstacles().add(
                new GridPoint(x, y));

        moveToB08Boundary(snake, direction);

        GridPoint previousHead = snake.getHead();

        snake.move(direction);

        assertTrue(
                snake.getDead(),
                "Obstacle collision must be detected after wrapping"
        );

        assertEquals(
                previousHead,
                snake.getHead(),
                "Snake must not enter the obstacle cell"
        );
    }

    @Test
    void shouldDetectWrappedObstacleWithTemporaryBorderIgnoring() {

        Obstacle obstacle = createB08Obstacle();

        Snake snake = new Snake(
                5, 5, false, obstacle);

        snake.ignoreBorders(true);

        obstacle.getObstacles().add(
                new GridPoint(4, 2));

        moveToB08Boundary(snake, Direction.LEFT);

        snake.move(Direction.LEFT);

        assertTrue(
                snake.getDead(),
                "Ignoring borders must not disable obstacle collision"
        );
    }

    @ParameterizedTest
    @CsvSource({
            "LEFT, 4, 2",
            "RIGHT, 0, 1",
            "UP, 2, 4",
            "DOWN, 2, 0"
    })
    void shouldWrapSafelyWhenDestinationIsUnoccupied(
            Direction direction, int x, int y) {

        Obstacle obstacle = createB08Obstacle();

        Snake snake = new Snake(
                5, 5, true, obstacle);

        moveToB08Boundary(snake, direction);

        snake.move(direction);

        assertFalse(
                snake.getDead(),
                "Wrapping into a free cell should remain functional"
        );

        assertEquals(
                new GridPoint(x, y),
                snake.getHead()
        );
    }

    @Test
    void shouldPreserveNormalObstacleCollision() {

        Obstacle obstacle = createB08Obstacle();

        Snake snake = new Snake(
                5, 5, true, obstacle);

        obstacle.getObstacles().add(
                new GridPoint(2, 1));

        GridPoint previousHead = snake.getHead();

        snake.move(Direction.UP);

        assertTrue(snake.getDead());

        assertEquals(
                previousHead,
                snake.getHead()
        );
    }

    @Test
    void shouldPreserveBoundaryCollisionWhenWrappingDisabled() {

        Obstacle obstacle = createB08Obstacle();

        Snake snake = new Snake(
                5, 5, false, obstacle);

        moveToB08Boundary(snake, Direction.LEFT);

        snake.move(Direction.LEFT);

        assertTrue(
                snake.getDead(),
                "Crossing a solid boundary must cause death"
        );

        assertEquals(
                new GridPoint(0, 2),
                snake.getHead()
        );
    }
}
