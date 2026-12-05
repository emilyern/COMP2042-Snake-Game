package com.comp2042.controller;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class GameModeIntegrationTest {

    private Game createGame(GameMode gameMode) {

        return new Game(
                GameConfig.forMode(gameMode)
        );
    }

    private void collectCoins(Game game, int amount) {

        for (int index = 0; index < amount; index++) {

            game.incScore();
        }
    }

    // Test 1
    @Test
    void adventureShouldCompleteAfterTenCoins() {

        Game game =
                createGame(GameMode.ADVENTURE);

        collectCoins(game, 9);

        assertFalse(game.gameWon());

        game.incScore();

        assertTrue(game.gameWon());

        assertEquals(
                10,
                game.getCollectedCoinCount()
        );
    }

    // Test 2
    @Test
    void endlessShouldContinueBeyondTenCoins() {

        Game game =
                createGame(GameMode.ENDLESS);

        collectCoins(game, 10);

        assertFalse(game.gameWon());

        collectCoins(game, 40);

        assertFalse(game.gameWon());

        assertEquals(
                50,
                game.getCollectedCoinCount()
        );
    }

    // Test 3
    @Test
    void endlessShouldCompleteWhenBoardIsFull() {

        Game game =
                createGame(GameMode.ENDLESS);

        collectCoins(game, 397);

        assertFalse(game.gameWon());

        game.incScore();

        assertTrue(game.gameWon());
    }

    // Test 4
    @Test
    void endlessShouldRespectObstacleAdjustedCapacity() {

        Game game =
                createGame(GameMode.ENDLESS);

        game.decMaxScore(20);

        collectCoins(game, 377);

        assertFalse(game.gameWon());

        game.incScore();

        assertTrue(game.gameWon());
    }

    // Test 5
    @Test
    void bothModesShouldAccumulateScorePoints() {

        for (GameMode mode : GameMode.values()) {

            Game game = createGame(mode);

            game.addPoints(5);

            game.addPoints(15);

            game.incScore();

            game.incScore();

            assertEquals(
                    20,
                    game.getScorePoints()
            );

            assertEquals(
                    2,
                    game.getCollectedCoinCount()
            );
        }
    }

    // Test 6
    @Test
    void resetShouldPreserveModeAndRestoreCapacity() {

        for (GameMode mode : GameMode.values()) {

            Game game = createGame(mode);

            game.decMaxScore(20);

            collectCoins(game, 10);

            game.addPoints(50);

            game.resetScore();

            assertEquals(
                    mode,
                    game.getGameMode()
            );

            assertEquals(
                    0,
                    game.getCollectedCoinCount()
            );

            assertEquals(
                    0,
                    game.getScorePoints()
            );

            assertFalse(game.gameWon());

            if (mode == GameMode.ADVENTURE) {

                collectCoins(game, 9);

                assertFalse(game.gameWon());

                game.incScore();

                assertTrue(game.gameWon());

            } else {

                collectCoins(game, 397);

                assertFalse(game.gameWon());

                game.incScore();

                assertTrue(game.gameWon());
            }
        }
    }

    // Test 7
    @Test
    void adventureGameLoopShouldNotSpawnCoinAfterVictory() {

        Game game =
                createGame(GameMode.ADVENTURE);

        collectCoins(game, 9);

        AtomicInteger spawnedCoins =
                new AtomicInteger();

        AtomicBoolean completed =
                new AtomicBoolean();

        GameLoop gameLoop =
                new GameLoop(
                        game::gameWon,
                        () -> true,
                        () -> {},
                        game::incScore,
                        game::gameWon,
                        spawnedCoins::incrementAndGet,
                        completed::set
                );

        gameLoop.tick();

        assertTrue(game.gameWon());

        assertTrue(completed.get());

        assertEquals(
                0,
                spawnedCoins.get()
        );
    }

    // Test 8
    @Test
    void endlessGameLoopShouldContinueAfterTenCoins() {

        Game game =
                createGame(GameMode.ENDLESS);

        collectCoins(game, 9);

        AtomicInteger spawnedCoins =
                new AtomicInteger();

        AtomicBoolean completed =
                new AtomicBoolean();

        GameLoop gameLoop =
                new GameLoop(
                        game::gameWon,
                        () -> true,
                        () -> {},
                        game::incScore,
                        game::gameWon,
                        spawnedCoins::incrementAndGet,
                        completed::set
                );

        gameLoop.tick();

        assertFalse(game.gameWon());

        assertFalse(completed.get());

        assertEquals(
                1,
                spawnedCoins.get()
        );

        assertEquals(
                10,
                game.getCollectedCoinCount()
        );
    }

    // Test 9
    @Test
    void modeControllerShouldDelegateCorrectActions() {

        List<GameMode> selectedModes =
                new ArrayList<>();

        AtomicInteger backCount =
                new AtomicInteger();

        GameModeController controller =
                new GameModeController();

        controller.configure(
                selectedModes::add,
                backCount::incrementAndGet
        );

        controller.handleAdventure();

        controller.handleEndless();

        controller.handleBack();

        assertEquals(
                List.of(
                        GameMode.ADVENTURE,
                        GameMode.ENDLESS
                ),
                selectedModes
        );

        assertEquals(
                1,
                backCount.get()
        );
    }

    // Test 10
    @Test
    void modeControllerShouldRejectUnconfiguredActions() {

        GameModeController controller =
                new GameModeController();

        assertThrows(
                IllegalStateException.class,
                controller::handleAdventure
        );

        assertThrows(
                IllegalStateException.class,
                controller::handleEndless
        );

        assertThrows(
                IllegalStateException.class,
                controller::handleBack
        );

        assertThrows(
                NullPointerException.class,
                () -> controller.configure(
                        null,
                        () -> {}
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> controller.configure(
                        mode -> {},
                        null
                )
        );
    }
}