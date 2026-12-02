
package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameConfigTest {

    // B22 - Default configuration

    @Test
    void shouldPreserveDefaultConfiguration() {

        GameConfig config = GameConfig.defaults();

        assertEquals(20, config.getWidth());

        assertEquals(20, config.getHeight());

        assertTrue(config.isPowerUp());

        assertEquals('N', config.getDifficulty());
    }

    // B22 - Custom configuration

    @Test
    void shouldSupportCustomRectangularConfiguration() {

        GameConfig config = new GameConfig(
                30,
                15,
                false,
                'H'
        );

        assertEquals(30, config.getWidth());

        assertEquals(15, config.getHeight());

        assertFalse(config.isPowerUp());

        assertEquals('H', config.getDifficulty());
    }

    @Test
    void shouldAcceptMinimumValidBoard() {

        GameConfig config = new GameConfig(
                3,
                1,
                false,
                'N'
        );

        assertEquals(3, config.getWidth());

        assertEquals(1, config.getHeight());
    }

    @Test
    void shouldKeepConfigurationsIndependent() {

        GameConfig first = GameConfig.defaults();

        GameConfig second = new GameConfig(
                40,
                30,
                false,
                'H'
        );

        assertEquals(20, first.getWidth());

        assertEquals(20, first.getHeight());

        assertTrue(first.isPowerUp());

        assertEquals('N', first.getDifficulty());

        assertEquals(40, second.getWidth());

        assertEquals(30, second.getHeight());

        assertFalse(second.isPowerUp());

        assertEquals('H', second.getDifficulty());
    }

    // B22 - Invalid board dimensions

    @Test
    void shouldRejectZeroBoardWidth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        0,
                        20,
                        true,
                        'N'
                )
        );
    }

    @Test
    void shouldRejectZeroBoardHeight() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        20,
                        0,
                        true,
                        'N'
                )
        );
    }

    @Test
    void shouldRejectNegativeBoardWidth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        -5,
                        20,
                        true,
                        'N'
                )
        );
    }

    @Test
    void shouldRejectNegativeBoardHeight() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        20,
                        -5,
                        true,
                        'N'
                )
        );
    }

    // B22 - Initial snake placement requirements

    @Test
    void shouldRejectSingleColumnBoard() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        1,
                        20,
                        true,
                        'N'
                )
        );
    }

    @Test
    void shouldRejectTwoColumnBoard() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        2,
                        20,
                        true,
                        'N'
                )
        );
    }

    @Test
    void shouldRejectBoardWithoutSpaceForCoin() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        2,
                        1,
                        true,
                        'N'
                )
        );
    }

    // B22 - Board area overflow

    @Test
    void shouldRejectBoardAreaIntegerOverflow() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        50_000,
                        50_000,
                        true,
                        'N'
                )
        );
    }

    // B22 - Difficulty validation

    @Test
    void shouldAcceptAllSupportedDifficulties() {

        char[] difficulties = {
                'E',
                'N',
                'H'
        };

        for (char difficulty : difficulties) {

            GameConfig config = new GameConfig(
                    20,
                    20,
                    true,
                    difficulty
            );

            assertEquals(
                    difficulty,
                    config.getDifficulty()
            );
        }
    }

    @Test
    void shouldRejectUnsupportedDifficulty() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        20,
                        20,
                        true,
                        'X'
                )
        );
    }

    @Test
    void shouldRejectLowercaseDifficulty() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        20,
                        20,
                        true,
                        'n'
                )
        );
    }

    // B22 - Game integration

    @Test
    void shouldInitialiseGameUsingConfiguration() {

        GameConfig config = new GameConfig(
                30,
                15,
                false,
                'H'
        );

        Game game = new Game(config);

        assertSame(
                config,
                game.getConfig()
        );

        assertEquals(30, game.getWidth());

        assertEquals(15, game.getHeight());

        assertFalse(game.isPowerUp());

        assertEquals(
                13.0,
                game.getSpeed(),
                0.0001
        );

        assertFalse(game.isNoBorder());
    }

    // B22 - Backward compatibility

    @Test
    void shouldPreserveExistingGameConstructor() {

        Game legacyGame = new Game(
                20,
                20,
                true,
                'N'
        );

        Game configuredGame = new Game(
                GameConfig.defaults()
        );

        assertEquals(
                legacyGame.getWidth(),
                configuredGame.getWidth()
        );

        assertEquals(
                legacyGame.getHeight(),
                configuredGame.getHeight()
        );

        assertEquals(
                legacyGame.isPowerUp(),
                configuredGame.isPowerUp()
        );

        assertEquals(
                legacyGame.getSpeed(),
                configuredGame.getSpeed(),
                0.0001
        );

        assertEquals(
                legacyGame.isNoBorder(),
                configuredGame.isNoBorder()
        );

        assertEquals(
                legacyGame.getMultiplier(),
                configuredGame.getMultiplier(),
                0.0001
        );
    }

    @Test
    void shouldRejectInvalidBoardThroughLegacyConstructor() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(
                        0,
                        20,
                        true,
                        'N'
                )
        );
    }

    @Test
    void shouldRejectOverflowThroughLegacyConstructor() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(
                        50_000,
                        50_000,
                        true,
                        'N'
                )
        );
    }

    // B22 - Preserve difficulty behaviour

    @Test
    void shouldPreserveDifficultySpeedAndBorderBehaviour() {

        Game easy = new Game(
                new GameConfig(
                        20,
                        20,
                        true,
                        'E'
                )
        );

        Game normal = new Game(
                new GameConfig(
                        20,
                        20,
                        true,
                        'N'
                )
        );

        Game hard = new Game(
                new GameConfig(
                        20,
                        20,
                        true,
                        'H'
                )
        );

        assertEquals(
                8.5,
                easy.getSpeed(),
                0.0001
        );

        assertTrue(easy.isNoBorder());

        assertEquals(
                8.5,
                normal.getSpeed(),
                0.0001
        );

        assertFalse(normal.isNoBorder());

        assertEquals(
                13.0,
                hard.getSpeed(),
                0.0001
        );

        assertFalse(hard.isNoBorder());
    }

    // B22 - Preserve win threshold calculation

    @Test
    void shouldCalculateWinThresholdFromConfiguration() {

        GameConfig config = new GameConfig(
                4,
                3,
                false,
                'N'
        );

        Game game = new Game(config);

        int expectedMaxScore = 4 * 3 - 2;

        assertFalse(game.gameWon());

        for (int score = 0;
             score < expectedMaxScore - 1;
             score++) {

            game.incScore();
        }

        assertFalse(game.gameWon());

        game.incScore();

        assertTrue(game.gameWon());
    }

    // B22 - Preserve existing cell-size behaviour

    @Test
    void shouldPreserveCellSizeCalculation() {

        Game smallBoard = new Game(
                new GameConfig(
                        20,
                        20,
                        true,
                        'N'
                )
        );

        Game thresholdBoard = new Game(
                new GameConfig(
                        20,
                        50,
                        true,
                        'N'
                )
        );

        Game largeBoard = new Game(
                new GameConfig(
                        20,
                        51,
                        true,
                        'N'
                )
        );

        assertEquals(
                20.0,
                smallBoard.getMultiplier(),
                0.0001
        );

        assertEquals(
                20.0,
                thresholdBoard.getMultiplier(),
                0.0001
        );

        assertEquals(
                10.0,
                largeBoard.getMultiplier(),
                0.0001
        );
    }
}
