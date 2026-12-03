
package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameConfigEnumTest {

    @Test
    void shouldPreserveDefaultDifficultyProfile() {

        GameConfig config = GameConfig.defaults();

        assertSame(
                Difficulty.NORMAL,
                config.getDifficultyProfile()
        );

        assertEquals(
                'N',
                config.getDifficulty()
        );

        assertEquals(20, config.getWidth());

        assertEquals(20, config.getHeight());

        assertTrue(config.isPowerUp());
    }

    @Test
    void shouldSupportEnumBasedConfiguration() {

        GameConfig config = new GameConfig(
                30,
                15,
                false,
                Difficulty.HARD
        );

        assertEquals(30, config.getWidth());

        assertEquals(15, config.getHeight());

        assertFalse(config.isPowerUp());

        assertSame(
                Difficulty.HARD,
                config.getDifficultyProfile()
        );
    }

    @Test
    void shouldPreserveLegacyCodeForEveryProfile() {

        for (Difficulty difficulty : Difficulty.values()) {

            GameConfig config = new GameConfig(
                    20,
                    20,
                    true,
                    difficulty
            );

            assertEquals(
                    difficulty.getCode(),
                    config.getDifficulty()
            );

            assertSame(
                    difficulty,
                    config.getDifficultyProfile()
            );
        }
    }

    @Test
    void shouldPreserveLegacyConstructorCompatibility() {

        for (Difficulty difficulty : Difficulty.values()) {

            GameConfig legacyConfig = new GameConfig(
                    30,
                    20,
                    false,
                    difficulty.getCode()
            );

            GameConfig enumConfig = new GameConfig(
                    30,
                    20,
                    false,
                    difficulty
            );

            assertEquals(
                    legacyConfig.getWidth(),
                    enumConfig.getWidth()
            );

            assertEquals(
                    legacyConfig.getHeight(),
                    enumConfig.getHeight()
            );

            assertEquals(
                    legacyConfig.isPowerUp(),
                    enumConfig.isPowerUp()
            );

            assertSame(
                    legacyConfig.getDifficultyProfile(),
                    enumConfig.getDifficultyProfile()
            );
        }
    }

    @Test
    void shouldRejectNullDifficultyProfile() {

        assertThrows(
                NullPointerException.class,
                () -> new GameConfig(
                        20,
                        20,
                        true,
                        (Difficulty) null
                )
        );
    }

    @Test
    void shouldPreserveBoardDimensionValidation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        2,
                        20,
                        true,
                        Difficulty.NORMAL
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        20,
                        0,
                        true,
                        Difficulty.NORMAL
                )
        );
    }

    @Test
    void shouldPreserveBoardAreaOverflowValidation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        50_000,
                        50_000,
                        true,
                        Difficulty.NORMAL
                )
        );
    }

    @Test
    void shouldInitialiseGameWithEveryDifficultyProfile() {

        for (Difficulty difficulty : Difficulty.values()) {

            GameConfig config = new GameConfig(
                    20,
                    20,
                    true,
                    difficulty
            );

            Game game = new Game(config);

            assertSame(
                    config,
                    game.getConfig()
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
}
