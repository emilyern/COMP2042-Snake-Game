package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameModeTest {

    // Test 1
    @Test
    void shouldSupportTwoGameModes() {

        assertArrayEquals(
                new GameMode[]{
                        GameMode.ADVENTURE,
                        GameMode.ENDLESS
                },
                GameMode.values()
        );
    }

    // Test 2
    @Test
    void shouldPreserveLegacyCharConstructor() {

        GameConfig config =
                new GameConfig(20, 20, true, 'N');

        assertEquals('N', config.getDifficulty());

        assertEquals(
                GameMode.ADVENTURE,
                config.getGameMode()
        );

        assertEquals(
                398,
                config.getAdventureCoinTarget()
        );
    }

    // Test 3
    @Test
    void shouldPreserveLegacyEnumConstructor() {

        GameConfig config =
                new GameConfig(
                        10,
                        10,
                        true,
                        Difficulty.HARD
                );

        assertEquals(
                Difficulty.HARD,
                config.getDifficultyProfile()
        );

        assertEquals(
                98,
                config.getAdventureCoinTarget()
        );
    }

    // Test 4
    @Test
    void shouldPreserveDefaultConfiguration() {

        GameConfig config = GameConfig.defaults();

        assertEquals(20, config.getWidth());

        assertEquals(20, config.getHeight());

        assertTrue(config.isPowerUp());

        assertEquals(
                Difficulty.NORMAL,
                config.getDifficultyProfile()
        );

        assertEquals(
                398,
                config.getAdventureCoinTarget()
        );
    }

    // Test 5
    @Test
    void shouldCreateAdventureConfiguration() {

        GameConfig config =
                GameConfig.forMode(GameMode.ADVENTURE);

        assertEquals(
                GameMode.ADVENTURE,
                config.getGameMode()
        );

        assertEquals(
                10,
                config.getAdventureCoinTarget()
        );

        assertEquals(
                Difficulty.NORMAL,
                config.getDifficultyProfile()
        );

        assertEquals(20, config.getWidth());

        assertEquals(20, config.getHeight());

        assertTrue(config.isPowerUp());
    }

    // Test 6
    @Test
    void shouldCreateEndlessConfiguration() {

        GameConfig config =
                GameConfig.forMode(GameMode.ENDLESS);

        assertEquals(
                GameMode.ENDLESS,
                config.getGameMode()
        );

        assertEquals(
                Difficulty.NORMAL,
                config.getDifficultyProfile()
        );

        assertEquals(20, config.getWidth());

        assertEquals(20, config.getHeight());

        assertTrue(config.isPowerUp());
    }

    // Test 7
    @Test
    void shouldSupportCustomAdventureTarget() {

        GameConfig config =
                new GameConfig(
                        20,
                        20,
                        true,
                        Difficulty.NORMAL,
                        GameMode.ADVENTURE,
                        25
                );

        assertEquals(
                25,
                config.getAdventureCoinTarget()
        );
    }

    // Test 8
    @Test
    void shouldRejectNullGameMode() {

        assertThrows(
                NullPointerException.class,
                () -> GameConfig.forMode(null)
        );
    }

    // Test 9
    @Test
    void shouldRejectInvalidAdventureTarget() {

        for (int target : new int[]{0, -1}) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new GameConfig(
                            20,
                            20,
                            true,
                            Difficulty.NORMAL,
                            GameMode.ADVENTURE,
                            target
                    )
            );
        }
    }
}