
package com.comp2042;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnakeTest {

    private Snake snake;
    private Obstacle obstacle;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(20, 20);
        snake = new Snake(20, 20, false, obstacle);
    }

    @Test
    void snakeStartsAtCentreOfBoard() {
        assertEquals(new GridPoint(10, 10), snake.getHead());
        assertEquals(1, snake.getBody().size());
        assertEquals(new GridPoint(11, 10), snake.getBody().get(0));
        assertEquals(270, snake.getSnakeDir());
        assertFalse(snake.getDead());
    }

    @Test
    void snakeMovesUpCorrectly() {
        snake.move(Direction.UP);

        assertEquals(new GridPoint(10, 9), snake.getHead());
        assertEquals(0, snake.getSnakeDir());
        assertFalse(snake.getDead());
    }

    @Test
    void snakeMovesDownCorrectly() {
        snake.move(Direction.DOWN);

        assertEquals(new GridPoint(10, 11), snake.getHead());
        assertEquals(180, snake.getSnakeDir());
        assertFalse(snake.getDead());
    }

    @Test
    void snakeMovesLeftCorrectly() {
        snake.move(Direction.LEFT);

        assertEquals(new GridPoint(9, 10), snake.getHead());
        assertEquals(270, snake.getSnakeDir());
        assertFalse(snake.getDead());
    }

    @Test
    void snakeMovesRightCorrectly() {
        snake.move(Direction.RIGHT);

        assertEquals(new GridPoint(11, 10), snake.getHead());
        assertEquals(90, snake.getSnakeDir());
    }

    @Test
    void snakeDiesWhenHittingWall() {
        Snake smallSnake = new Snake(
                6, 6, false, new Obstacle(6, 6)
        );

        for (int i = 0; i < 4; i++) {
            smallSnake.move(Direction.LEFT);
        }

        assertTrue(smallSnake.getDead());
        assertEquals(new GridPoint(0, 3), smallSnake.getHead());
    }

    @Test
    void snakeDiesWhenHittingObstacle() {
        obstacle.getObstacles().add(new GridPoint(9, 10));

        snake.move(Direction.LEFT);

        assertTrue(snake.getDead());
        assertEquals(new GridPoint(10, 10), snake.getHead());
    }

    @Test
    void snakeWrapsAroundLeftBorder() {
        Snake wrappingSnake = new Snake(
                6, 6, true, new Obstacle(6, 6)
        );

        for (int i = 0; i < 4; i++) {
            wrappingSnake.move(Direction.LEFT);
        }

        assertEquals(new GridPoint(5, 3), wrappingSnake.getHead());
        assertFalse(wrappingSnake.getDead());
    }

    @Test
    void snakeWrapsAroundRightBorder() {
        Snake wrappingSnake = new Snake(
                6, 6, true, new Obstacle(6, 6)
        );

        for (int i = 0; i < 3; i++) {
            wrappingSnake.move(Direction.RIGHT);
        }

        assertEquals(new GridPoint(0, 3), wrappingSnake.getHead());
        assertFalse(wrappingSnake.getDead());
    }

    @Test
    void snakeWrapsAroundTopBorder() {
        Snake wrappingSnake = new Snake(
                6, 6, true, new Obstacle(6, 6)
        );

        for (int i = 0; i < 4; i++) {
            wrappingSnake.move(Direction.UP);
        }

        assertEquals(new GridPoint(3, 5), wrappingSnake.getHead());
        assertFalse(wrappingSnake.getDead());
    }

    @Test
    void snakeWrapsAroundBottomBorder() {
        Snake wrappingSnake = new Snake(
                6, 6, true, new Obstacle(6, 6)
        );

        for (int i = 0; i < 3; i++) {
            wrappingSnake.move(Direction.DOWN);
        }

        assertEquals(new GridPoint(3, 0), wrappingSnake.getHead());
        assertFalse(wrappingSnake.getDead());
    }

    @Test
    void snakeCanTemporarilyIgnoreBorders() {
        Snake smallSnake = new Snake(
                6, 6, false, new Obstacle(6, 6)
        );

        smallSnake.ignoreBorders(true);

        for (int i = 0; i < 4; i++) {
            smallSnake.move(Direction.LEFT);
        }

        assertEquals(new GridPoint(5, 3), smallSnake.getHead());
        assertFalse(smallSnake.getDead());
    }

    @Test
    void snakeDetectsSelfCollision() {
        snake.move(Direction.UP);
        snake.move(Direction.LEFT);
        snake.move(Direction.DOWN);
        snake.move(Direction.RIGHT);

        assertTrue(snake.hitSelf());
        assertTrue(snake.getDead());
    }

    @Test
    void returnedBodyCannotModifyInternalBody() {
        snake.getBody().clear();

        assertEquals(1, snake.getBody().size());
        assertEquals(new GridPoint(11, 10), snake.getBody().get(0));
    }

    @Test
    void snakeReturnsCorrectBodyRotation() {
        snake.move(Direction.UP);
        snake.move(Direction.UP);

        assertEquals(0, snake.getBodyDir(0));
        assertEquals(270, snake.getBodyDir(1));
        assertEquals(0, snake.getBodyDir(2));
    }
}
