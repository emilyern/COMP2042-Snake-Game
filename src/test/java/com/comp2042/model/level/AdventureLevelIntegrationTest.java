
package com.comp2042.model.level;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdventureLevelIntegrationTest {

    private static final int[] EXPECTED_TARGETS = {
            10, 20, 30, 40, 50
    };

    private static final double[] EXPECTED_SPEEDS = {
            6.0, 7.5, 8.5, 10.5, 13.0
    };

    private static final boolean[] EXPECTED_BORDER_WRAPPING = {
            true, true, false, false, false
    };

    // Create a game using the selected Adventure level.
    private Game createAdventureGame(int levelNumber) {

        LevelConfig level =
                LevelRepository.getLevel(levelNumber);

        GameConfig config =
                GameConfig.forAdventureLevel(level);

        return new Game(config);
    }

    // Simulate coin collection at model level.
    private void collectCoin(Game game, CoinType coinType) {

        game.incScore();
        game.addPoints(coinType.getPoints());
    }

    private void collectCoins(
            Game game,
            CoinType coinType,
            int count) {

        for (int index = 0; index < count; index++) {

            collectCoin(game, coinType);
        }
    }

    // =====================================================
    // Test 1 - Adventure level configuration
    // =====================================================

    @Test
    void allAdventureLevelsShouldUseCorrectConfiguration() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_TARGETS.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            GameConfig config =
                    game.getConfig();

            assertEquals(
                    GameMode.ADVENTURE,
                    game.getGameMode()
            );

            assertEquals(
                    EXPECTED_TARGETS[levelNumber - 1],
                    config.getAdventureCoinTarget()
            );

            assertEquals(20, game.getWidth());

            assertEquals(20, game.getHeight());

            assertTrue(game.isPowerUp());

            assertEquals(0, game.getCollectedCoinCount());

            assertEquals(0, game.getScorePoints());

            assertFalse(game.gameWon());
        }
    }

    // =====================================================
    // Test 2 - No premature completion
    // =====================================================

    @Test
    void adventureLevelsShouldNotCompleteBeforeCoinTarget() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_TARGETS.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            int target =
                    EXPECTED_TARGETS[levelNumber - 1];

            for (int count = 0; count < target - 1; count++) {

                collectCoin(game, CoinType.NORMAL);

                assertFalse(
                        game.gameWon(),
                        "Level " + levelNumber
                                + " completed prematurely."
                );
            }

            assertEquals(
                    target - 1,
                    game.getCollectedCoinCount()
            );

            assertFalse(game.gameWon());
        }
    }

    // =====================================================
    // Test 3 - Completion at exact target
    // =====================================================

    @Test
    void adventureLevelsShouldCompleteAtRequiredCoinTarget() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_TARGETS.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            int target =
                    EXPECTED_TARGETS[levelNumber - 1];

            collectCoins(
                    game,
                    CoinType.NORMAL,
                    target - 1
            );

            assertFalse(game.gameWon());

            collectCoin(game, CoinType.NORMAL);

            assertEquals(
                    target,
                    game.getCollectedCoinCount()
            );

            assertTrue(
                    game.gameWon(),
                    "Level " + levelNumber
                            + " should be completed."
            );
        }
    }

    // =====================================================
    // Test 4 - Gold coin objective independence
    // =====================================================

    @Test
    void goldCoinShouldContributeOneObjectiveUnit() {

        Game game =
                createAdventureGame(1);

        collectCoin(game, CoinType.GOLD);

        assertEquals(
                1,
                game.getCollectedCoinCount()
        );

        assertEquals(
                CoinType.GOLD.getPoints(),
                game.getScorePoints()
        );

        assertFalse(game.gameWon());
    }

    // =====================================================
    // Test 5 - All coin types count as one objective unit
    // =====================================================

    @Test
    void allCoinTypesShouldContributeOneObjectiveUnit() {

        for (CoinType coinType : CoinType.values()) {

            Game game =
                    createAdventureGame(1);

            collectCoin(game, coinType);

            assertEquals(
                    1,
                    game.getCollectedCoinCount(),
                    coinType + " should count as one coin."
            );

            assertEquals(
                    coinType.getPoints(),
                    game.getScorePoints()
            );

            assertFalse(game.gameWon());
        }
    }

    // =====================================================
    // Test 6 - Score does not determine level completion
    // =====================================================

    @Test
    void scorePointsShouldNotDetermineAdventureCompletion() {

        Game game =
                createAdventureGame(1);

        int target =
                EXPECTED_TARGETS[0];

        game.addPoints(target * 100);

        assertTrue(
                game.getScorePoints() >= target
        );

        assertEquals(
                0,
                game.getCollectedCoinCount()
        );

        assertFalse(game.gameWon());

        collectCoins(
                game,
                CoinType.GOLD,
                target - 1
        );

        assertFalse(game.gameWon());

        collectCoin(game, CoinType.GOLD);

        assertTrue(game.gameWon());
    }

    // =====================================================
    // Test 7 - Level-specific movement rates
    // =====================================================

    @Test
    void adventureLevelsShouldUseConfiguredMovementRates() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_SPEEDS.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            assertEquals(
                    EXPECTED_SPEEDS[levelNumber - 1],
                    game.getSpeed(),
                    0.0001,
                    "Incorrect movement rate for Level "
                            + levelNumber
            );
        }
    }

    // =====================================================
    // Test 8 - Level-specific border behaviour
    // =====================================================

    @Test
    void adventureLevelsShouldUseConfiguredBorderBehaviour() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_BORDER_WRAPPING.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            assertEquals(
                    EXPECTED_BORDER_WRAPPING[levelNumber - 1],
                    game.isNoBorder(),
                    "Incorrect border behaviour for Level "
                            + levelNumber
            );
        }
    }

    // =====================================================
    // Test 9 - Reset objective and score
    // =====================================================

    @Test
    void resettingAdventureGameShouldClearObjectiveAndScore() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_TARGETS.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            collectCoins(
                    game,
                    CoinType.GOLD,
                    3
            );

            assertEquals(
                    3,
                    game.getCollectedCoinCount()
            );

            assertTrue(game.getScorePoints() > 0);

            game.resetScore();

            assertEquals(
                    0,
                    game.getCollectedCoinCount()
            );

            assertEquals(
                    0,
                    game.getScorePoints()
            );

            assertFalse(game.gameWon());
        }
    }

    // =====================================================
    // Test 10 - Reset preserves level configuration
    // =====================================================

    @Test
    void resettingAdventureGameShouldPreserveLevelConfiguration() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_TARGETS.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            GameConfig originalConfig =
                    game.getConfig();

            collectCoins(
                    game,
                    CoinType.NORMAL,
                    3
            );

            game.resetScore();

            assertSame(
                    originalConfig,
                    game.getConfig()
            );

            assertEquals(
                    EXPECTED_TARGETS[levelNumber - 1],
                    game.getConfig().getAdventureCoinTarget()
            );

            assertEquals(
                    EXPECTED_SPEEDS[levelNumber - 1],
                    game.getSpeed(),
                    0.0001
            );

            assertEquals(
                    EXPECTED_BORDER_WRAPPING[levelNumber - 1],
                    game.isNoBorder()
            );
        }
    }

    // =====================================================
    // Test 11 - Replay after completion
    // =====================================================

    @Test
    void completedAdventureLevelShouldBePlayableAgainAfterReset() {

        for (int levelNumber = 1;
             levelNumber <= EXPECTED_TARGETS.length;
             levelNumber++) {

            Game game =
                    createAdventureGame(levelNumber);

            int target =
                    EXPECTED_TARGETS[levelNumber - 1];

            collectCoins(
                    game,
                    CoinType.NORMAL,
                    target
            );

            assertTrue(game.gameWon());

            game.resetScore();

            assertFalse(game.gameWon());

            assertEquals(
                    0,
                    game.getCollectedCoinCount()
            );

            assertEquals(
                    0,
                    game.getScorePoints()
            );

            collectCoins(
                    game,
                    CoinType.NORMAL,
                    target
            );

            assertTrue(game.gameWon());
        }
    }

    // =====================================================
    // Test 12 - New levels start with fresh progress
    // =====================================================

    @Test
    void startingAnotherAdventureLevelShouldNotCarryPreviousScore() {

        for (int levelNumber = 1;
             levelNumber < EXPECTED_TARGETS.length;
             levelNumber++) {

            Game currentGame =
                    createAdventureGame(levelNumber);

            collectCoins(
                    currentGame,
                    CoinType.GOLD,
                    EXPECTED_TARGETS[levelNumber - 1]
            );

            assertTrue(currentGame.gameWon());

            Game nextGame =
                    createAdventureGame(levelNumber + 1);

            assertEquals(
                    0,
                    nextGame.getCollectedCoinCount()
            );

            assertEquals(
                    0,
                    nextGame.getScorePoints()
            );

            assertEquals(
                    EXPECTED_TARGETS[levelNumber],
                    nextGame.getConfig().getAdventureCoinTarget()
            );

            assertFalse(nextGame.gameWon());
        }
    }

    // =====================================================
    // Test 13 - Endless difficulty regression
    // =====================================================

    @Test
    void endlessModeShouldPreserveExistingDifficultyConfiguration() {

        for (Difficulty difficulty : Difficulty.values()) {

            GameConfig config =
                    GameConfig.forEndlessDifficulty(difficulty);

            Game game =
                    new Game(config);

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

            assertFalse(game.gameWon());
        }
    }

    // =====================================================
    // Test 14 - Endless Mode must ignore Adventure targets
    // =====================================================

    @Test
    void endlessModeShouldNotCompleteAtAdventureCoinTargets() {

        for (Difficulty difficulty : Difficulty.values()) {

            Game game =
                    new Game(
                            GameConfig.forEndlessDifficulty(
                                    difficulty
                            )
                    );

            for (int count = 1; count <= 50; count++) {

                collectCoin(game, CoinType.NORMAL);

                assertFalse(
                        game.gameWon(),
                        "Endless Mode incorrectly completed "
                                + "at " + count + " coins."
                );
            }

            assertEquals(
                    50,
                    game.getCollectedCoinCount()
            );
        }
    }

    // =====================================================
    // Test 15 - Endless board-capacity completion
    // =====================================================

    @Test
    void endlessModeShouldCompleteAtAvailableBoardCapacity() {

        Game game =
                new Game(
                        GameConfig.forEndlessDifficulty(
                                Difficulty.NORMAL
                        )
                );

        int boardCapacity =
                game.getWidth() * game.getHeight() - 2;

        collectCoins(
                game,
                CoinType.NORMAL,
                boardCapacity - 1
        );

        assertFalse(game.gameWon());

        collectCoin(game, CoinType.NORMAL);

        assertTrue(game.gameWon());
    }

    // =====================================================
    // Test 16 - Endless reset regression
    // =====================================================

    @Test
    void resettingEndlessGameShouldPreserveDifficultyAndMode() {

        for (Difficulty difficulty : Difficulty.values()) {

            Game game =
                    new Game(
                            GameConfig.forEndlessDifficulty(
                                    difficulty
                            )
                    );

            collectCoins(
                    game,
                    CoinType.GOLD,
                    5
            );

            game.resetScore();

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

            assertEquals(
                    0,
                    game.getCollectedCoinCount()
            );

            assertEquals(
                    0,
                    game.getScorePoints()
            );

            assertFalse(game.gameWon());
        }
    }
}
