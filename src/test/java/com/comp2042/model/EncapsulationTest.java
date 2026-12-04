package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EncapsulationTest {

    @Test
    void shouldPreserveBodySnapshotAfterGrowth() {

        Obstacle obstacle =
                new Obstacle(5, 5);

        Snake snake =
                new Snake(5, 5, false, obstacle);

        ArrayList<GridPoint> snapshot =
                snake.getBody();

        boolean collected = snake.move(
                Direction.LEFT,
                new GridPoint(1, 2)
        );

        assertTrue(collected);

        assertEquals(
                List.of(new GridPoint(3, 2)),
                snapshot
        );

        assertEquals(
                List.of(
                        new GridPoint(3, 2),
                        new GridPoint(2, 2)
                ),
                snake.getBody()
        );

        assertNotSame(
                snapshot,
                snake.getBody()
        );
    }

    @Test
    void shouldPreventExternalBodyModification() {

        Obstacle obstacle =
                new Obstacle(5, 5);

        Snake snake =
                new Snake(5, 5, false, obstacle);

        ArrayList<GridPoint> externalBody =
                snake.getBody();

        externalBody.set(
                0,
                new GridPoint(0, 0)
        );

        externalBody.add(
                new GridPoint(1, 1)
        );

        assertEquals(
                List.of(new GridPoint(3, 2)),
                snake.getBody()
        );

        assertEquals(
                new GridPoint(2, 2),
                snake.getHead()
        );
    }

    @Test
    void shouldKeepSnakeInstancesIndependent() {

        Snake firstSnake = new Snake(
                5,
                5,
                false,
                new Obstacle(5, 5)
        );

        Snake secondSnake = new Snake(
                5,
                5,
                false,
                new Obstacle(5, 5)
        );

        firstSnake.move(
                Direction.LEFT,
                new GridPoint(1, 2)
        );

        assertEquals(
                new GridPoint(1, 2),
                firstSnake.getHead()
        );

        assertEquals(
                new GridPoint(2, 2),
                secondSnake.getHead()
        );

        assertEquals(
                2,
                firstSnake.getBody().size()
        );

        assertEquals(
                1,
                secondSnake.getBody().size()
        );

        assertFalse(firstSnake.getDead());

        assertFalse(secondSnake.getDead());
    }

    @Test
    void shouldKeepGameStateIndependentWhenSharingConfiguration() {

        GameConfig config =
                new GameConfig(
                        5,
                        5,
                        true,
                        'N'
                );

        Game firstGame =
                new Game(config);

        Game secondGame =
                new Game(config);

        firstGame.incScore();

        firstGame.addPoints(15);

        firstGame.decMaxScore(22);

        assertTrue(
                firstGame.gameWon()
        );

        assertFalse(
                secondGame.gameWon()
        );

        assertEquals(
                15,
                firstGame.getScorePoints()
        );

        assertEquals(
                0,
                secondGame.getScorePoints()
        );

        secondGame.incScore();

        secondGame.addPoints(5);

        firstGame.resetScore();

        assertEquals(
                0,
                firstGame.getScorePoints()
        );

        assertEquals(
                5,
                secondGame.getScorePoints()
        );

        assertFalse(firstGame.gameWon());

        assertFalse(secondGame.gameWon());

        assertSame(
                config,
                firstGame.getConfig()
        );

        assertSame(
                config,
                secondGame.getConfig()
        );
    }
}