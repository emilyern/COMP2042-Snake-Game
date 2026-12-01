
package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreTrackerTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(4, 4, true, 'N');
    }

    private void increaseScore(int amount) {
        for (int i = 0; i < amount; i++) {
            game.incScore();
        }
    }

    @Test
    void shouldNotWinBelowInitialThreshold() {

        increaseScore(13);

        assertFalse(game.gameWon(),
                "The player should not win below the threshold");
    }

    @Test
    void shouldWinAtInitialThreshold() {

        increaseScore(14);

        assertTrue(game.gameWon(),
                "The player should win at the initial threshold");
    }

    @Test
    void shouldWinAboveInitialThreshold() {

        increaseScore(15);

        assertTrue(game.gameWon(),
                "The player should win above the threshold");
    }

    @Test
    void shouldPreserveThresholdWhenNoObstaclesExist() {

        game.decMaxScore(0);

        increaseScore(14);

        assertTrue(game.gameWon(),
                "Zero obstacles should not change the threshold");
    }

    @Test
    void shouldReduceThresholdByTotalObstacleCount() {

        game.decMaxScore(3);

        increaseScore(11);

        assertTrue(game.gameWon(),
                "Three obstacles should reduce the threshold to 11");
    }

    @Test
    void shouldNotDeductExistingObstaclesAgain() {

        game.decMaxScore(3);
        game.decMaxScore(5);

        increaseScore(8);

        assertFalse(game.gameWon(),
                "The threshold should not be reduced to 8");

        increaseScore(1);

        assertTrue(game.gameWon(),
                "Five total obstacles should set the threshold to 9");
    }

    @Test
    void shouldPreserveThresholdForSameObstacleCount() {

        game.decMaxScore(3);
        game.decMaxScore(3);

        increaseScore(10);

        assertFalse(game.gameWon(),
                "Existing obstacles must not be deducted again");

        increaseScore(1);

        assertTrue(game.gameWon(),
                "The threshold should remain at 11");
    }

    @Test
    void shouldWinWhenScoreExceedsAdjustedThreshold() {

        increaseScore(13);

        game.decMaxScore(3);

        assertTrue(game.gameWon(),
                "The player has exceeded the adjusted threshold");
    }
}
