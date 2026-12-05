package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EndlessDifficultyTest {

    private Game createEndlessGame(Difficulty difficulty) {

        return new Game(
                GameConfig.forEndlessDifficulty(difficulty)
        );
    }

    private Snake createSnake(Game game) {

        Obstacle obstacle =
                new Obstacle(
                        game.getWidth(),
                        game.getHeight()
                );

        return new Snake(
                game.getWidth(),
                game.getHeight(),
                game.isNoBorder(),
                obstacle
        );
    }

    private void moveBeyondLeftBoundary(Snake snake) {

        // The snake starts at x = 10 on a 20x20 board.
        // The eleventh movement crosses the left boundary.
        for (int index = 0; index < 11; index++) {

            snake.move(Direction.LEFT);
        }
    }

    // Test 1
    @Test
    void shouldCreateEasyEndlessConfiguration() {

        Game game =
                createEndlessGame(Difficulty.EASY);

        assertEquals(
                GameMode.ENDLESS,
                game.getGameMode()
        );

        assertEquals(
                Difficulty.EASY,
                game.getConfig().getDifficultyProfile()
        );

        assertEquals('E', game.getConfig().getDifficulty());

        assertEquals(8.5, game.getSpeed(), 0.0001);

        assertTrue(game.isNoBorder());
    }

    // Test 2
    @Test
    void shouldCreateNormalEndlessConfiguration() {

        Game game =
                createEndlessGame(Difficulty.NORMAL);

        assertEquals(
                GameMode.ENDLESS,
                game.getGameMode()
        );

        assertEquals(
                Difficulty.NORMAL,
                game.getConfig().getDifficultyProfile()
        );

        assertEquals('N', game.getConfig().getDifficulty());

        assertEquals(8.5, game.getSpeed(), 0.0001);

        assertFalse(game.isNoBorder());
    }

    // Test 3
    @Test
    void shouldCreateHardEndlessConfiguration() {

        Game game =
                createEndlessGame(Difficulty.HARD);

        assertEquals(
                GameMode.ENDLESS,
                game.getGameMode()
        );

        assertEquals(
                Difficulty.HARD,
                game.getConfig().getDifficultyProfile()
        );

        assertEquals('H', game.getConfig().getDifficulty());

        assertEquals(13.0, game.getSpeed(), 0.0001);

        assertFalse(game.isNoBorder());
    }

    // Test 4
    @Test
    void allDifficultiesShouldPreserveBoardAndPowerUps() {

        for (Difficulty difficulty : Difficulty.values()) {

            Game game =
                    createEndlessGame(difficulty);

            assertEquals(20, game.getWidth());

            assertEquals(20, game.getHeight());

            assertTrue(game.isPowerUp());

            assertEquals(
                    GameMode.ENDLESS,
                    game.getGameMode()
            );

            for (int index = 0; index < 10; index++) {

                game.incScore();
            }

            assertFalse(game.gameWon());
        }
    }

    // Test 5
    @Test
    void easyShouldWrapAcrossBoardBoundary() {

        Game game =
                createEndlessGame(Difficulty.EASY);

        Snake snake =
                createSnake(game);

        moveBeyondLeftBoundary(snake);

        assertFalse(snake.getDead());

        assertEquals(
                new GridPoint(19, 10),
                snake.getHead()
        );
    }

    // Test 6
    @Test
    void normalShouldDetectBoundaryCollision() {

        Game game =
                createEndlessGame(Difficulty.NORMAL);

        Snake snake =
                createSnake(game);

        moveBeyondLeftBoundary(snake);

        assertTrue(snake.getDead());
    }

    // Test 7
    @Test
    void hardShouldDetectBoundaryCollision() {

        Game game =
                createEndlessGame(Difficulty.HARD);

        Snake snake =
                createSnake(game);

        moveBeyondLeftBoundary(snake);

        assertTrue(snake.getDead());
    }

    // Test 8
    @Test
    void scoreResetShouldPreserveSelectedDifficulty() {

        for (Difficulty difficulty : Difficulty.values()) {

            Game game =
                    createEndlessGame(difficulty);

            GameConfig originalConfig =
                    game.getConfig();

            game.incScore();

            game.addPoints(25);

            game.resetScore();

            assertEquals(0, game.getScorePoints());

            assertEquals(0, game.getCollectedCoinCount());

            assertSame(
                    originalConfig,
                    game.getConfig()
            );

            assertEquals(
                    difficulty,
                    game.getConfig().getDifficultyProfile()
            );

            assertEquals(
                    GameMode.ENDLESS,
                    game.getGameMode()
            );

            assertEquals(
                    difficulty.getSpeed(),
                    game.getSpeed(),
                    0.0001
            );

            assertEquals(
                    difficulty.isNoBorder(),
                    game.isNoBorder()
            );
        }
    }

    // Test 9
    @Test
    void differentGameConfigurationsShouldRemainIndependent() {

        GameConfig easy =
                GameConfig.forEndlessDifficulty(Difficulty.EASY);

        GameConfig hard =
                GameConfig.forEndlessDifficulty(Difficulty.HARD);

        assertNotSame(easy, hard);

        assertEquals(
                Difficulty.EASY,
                easy.getDifficultyProfile()
        );

        assertEquals(
                Difficulty.HARD,
                hard.getDifficultyProfile()
        );

        assertEquals(GameMode.ENDLESS, easy.getGameMode());

        assertEquals(GameMode.ENDLESS, hard.getGameMode());
    }

    // Test 10
    @Test
    void shouldRejectNullDifficulty() {

        assertThrows(
                NullPointerException.class,
                () -> GameConfig.forEndlessDifficulty(null)
        );
    }

    // Test 11
    @Test
    void adventureModeShouldRemainUnchanged() {

        GameConfig config =
                GameConfig.forMode(GameMode.ADVENTURE);

        Game game =
                new Game(config);

        assertEquals(
                Difficulty.NORMAL,
                config.getDifficultyProfile()
        );

        assertEquals(
                GameMode.ADVENTURE,
                config.getGameMode()
        );

        assertEquals(
                10,
                config.getAdventureCoinTarget()
        );

        for (int index = 0; index < 9; index++) {

            game.incScore();
        }

        assertFalse(game.gameWon());

        game.incScore();

        assertTrue(game.gameWon());
    }
}