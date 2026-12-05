
package com.comp2042.model;

import com.comp2042.model.level.LevelRepository;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GameOutcomeTest {

    // =====================================================
    // Test helpers
    // =====================================================

    private Game createAdventureGame() {

        return new Game(
                GameConfig.forAdventureLevel(
                        LevelRepository.getLevel(1)
                )
        );
    }

    private Game createEndlessGame() {

        return new Game(
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                )
        );
    }

    private void collectCoins(Game game, int count) {

        for (int index = 0; index < count; index++) {

            game.incScore();
        }
    }

    // =====================================================
    // Test 1 - Active sessions
    // =====================================================

    @Test
    void activeSessionsShouldNotHaveFinalOutcome() {

        Game game = createAdventureGame();

        GameState[] activeStates = {

                GameState.READY,
                GameState.RUNNING,
                GameState.PAUSED
        };

        for (GameState state : activeStates) {

            assertTrue(
                    GameOutcome.resolve(
                            game,
                            state,
                            false,
                            false
                    ).isEmpty()
            );
        }
    }

    // =====================================================
    // Test 2 - Disposed sessions
    // =====================================================

    @Test
    void disposedSessionsShouldNotHaveFinalOutcome() {

        Game game = createAdventureGame();

        collectCoins(
                game,
                game.getObjectiveTarget()
        );

        assertTrue(game.gameWon());

        assertTrue(
                GameOutcome.resolve(
                        game,
                        GameState.DISPOSED,
                        false,
                        false
                ).isEmpty()
        );

        assertTrue(
                GameOutcome.resolve(
                        game,
                        GameState.DISPOSED,
                        true,
                        true
                ).isEmpty()
        );
    }

    // =====================================================
    // Test 3 - Adventure defeat
    // =====================================================

    @Test
    void adventureCollisionShouldProduceGameOver() {

        Game game = createAdventureGame();

        collectCoins(game, 5);

        assertEquals(
                Optional.of(GameOutcome.GAME_OVER),
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        true,
                        false
                )
        );
    }

    // =====================================================
    // Test 4 - Endless defeat
    // =====================================================

    @Test
    void endlessCollisionShouldProduceGameOver() {

        Game game = createEndlessGame();

        collectCoins(game, 20);

        assertEquals(
                Optional.of(GameOutcome.GAME_OVER),
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        true,
                        false
                )
        );
    }

    // =====================================================
    // Test 5 - Adventure victory
    // =====================================================

    @Test
    void adventureCompletionShouldProduceVictory() {

        for (int levelNumber = 1;
             levelNumber <= LevelRepository.getLevelCount();
             levelNumber++) {

            Game game = new Game(
                    GameConfig.forAdventureLevel(
                            LevelRepository.getLevel(
                                    levelNumber
                            )
                    )
            );

            collectCoins(
                    game,
                    game.getObjectiveTarget()
            );

            assertTrue(game.gameWon());

            assertEquals(
                    Optional.of(
                            GameOutcome.ADVENTURE_VICTORY
                    ),
                    GameOutcome.resolve(
                            game,
                            GameState.FINISHED,
                            false,
                            false
                    )
            );
        }
    }

    // =====================================================
    // Test 6 - Endless victory
    // =====================================================

    @Test
    void endlessCompletionShouldProduceVictory() {

        for (Difficulty difficulty : Difficulty.values()) {

            Game game = new Game(
                    GameConfig.forEndlessDifficulty(
                            difficulty
                    )
            );

            int availableCapacity =
                    game.getWidth()
                            * game.getHeight()
                            - 2;

            collectCoins(game, availableCapacity);

            assertTrue(game.gameWon());

            assertEquals(
                    Optional.of(
                            GameOutcome.ENDLESS_VICTORY
                    ),
                    GameOutcome.resolve(
                            game,
                            GameState.FINISHED,
                            false,
                            false
                    )
            );
        }
    }

    // =====================================================
    // Test 7 - Placement exhaustion
    // =====================================================

    @Test
    void unavailableCoinPlacementShouldHaveSeparateOutcome() {

        Game[] games = {

                createAdventureGame(),
                createEndlessGame()
        };

        for (Game game : games) {

            assertEquals(
                    Optional.of(
                            GameOutcome.PLACEMENT_EXHAUSTED
                    ),
                    GameOutcome.resolve(
                            game,
                            GameState.FINISHED,
                            false,
                            true
                    )
            );
        }
    }

    // =====================================================
    // Test 8 - Collision takes priority over victory
    // =====================================================

    @Test
    void collisionShouldTakePriorityOverVictory() {

        Game game = createAdventureGame();

        collectCoins(
                game,
                game.getObjectiveTarget()
        );

        assertTrue(game.gameWon());

        assertEquals(
                Optional.of(GameOutcome.GAME_OVER),
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        true,
                        false
                )
        );
    }

    // =====================================================
    // Test 9 - Collision takes priority over placement failure
    // =====================================================

    @Test
    void collisionShouldTakePriorityOverPlacementFailure() {

        Game game = createAdventureGame();

        assertEquals(
                Optional.of(GameOutcome.GAME_OVER),
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        true,
                        true
                )
        );
    }

    // =====================================================
    // Test 10 - Placement failure and victory
    // =====================================================

    @Test
    void placementFailureShouldNotBeTreatedAsVictory() {

        Game game = createAdventureGame();

        collectCoins(
                game,
                game.getObjectiveTarget()
        );

        assertTrue(game.gameWon());

        assertEquals(
                Optional.of(
                        GameOutcome.PLACEMENT_EXHAUSTED
                ),
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        false,
                        true
                )
        );
    }

    // =====================================================
    // Test 11 - No premature victory
    // =====================================================

    @Test
    void unfinishedObjectiveShouldNotProduceVictory() {

        Game game = createAdventureGame();

        collectCoins(
                game,
                game.getObjectiveTarget() - 1
        );

        assertFalse(game.gameWon());

        assertTrue(
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        false,
                        false
                ).isEmpty()
        );
    }

    // =====================================================
    // Test 12 - Victory classification
    // =====================================================

    @Test
    void shouldCorrectlyIdentifySuccessfulOutcomes() {

        assertTrue(
                GameOutcome.ADVENTURE_VICTORY.isVictory()
        );

        assertTrue(
                GameOutcome.ENDLESS_VICTORY.isVictory()
        );

        assertFalse(
                GameOutcome.GAME_OVER.isVictory()
        );

        assertFalse(
                GameOutcome.PLACEMENT_EXHAUSTED.isVictory()
        );
    }

    // =====================================================
    // Test 13 - Score independence
    // =====================================================

    @Test
    void scorePointsAloneShouldNotProduceVictory() {

        Game game = createAdventureGame();

        game.addPoints(10000);

        assertEquals(
                10000,
                game.getScorePoints()
        );

        assertFalse(game.gameWon());

        assertTrue(
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        false,
                        false
                ).isEmpty()
        );
    }

    // =====================================================
    // Test 14 - Restart behaviour
    // =====================================================

    @Test
    void restartingShouldClearPreviousOutcome() {

        Game game = createAdventureGame();

        collectCoins(
                game,
                game.getObjectiveTarget()
        );

        assertEquals(
                Optional.of(
                        GameOutcome.ADVENTURE_VICTORY
                ),
                GameOutcome.resolve(
                        game,
                        GameState.FINISHED,
                        false,
                        false
                )
        );

        game.resetScore();

        assertFalse(game.gameWon());

        assertTrue(
                GameOutcome.resolve(
                        game,
                        GameState.READY,
                        false,
                        false
                ).isEmpty()
        );
    }

    // =====================================================
    // Test 15 - Null argument validation
    // =====================================================

    @Test
    void shouldRejectNullArguments() {

        assertThrows(
                NullPointerException.class,
                () -> GameOutcome.resolve(
                        null,
                        GameState.FINISHED,
                        false,
                        false
                )
        );

        Game game = createAdventureGame();

        assertThrows(
                NullPointerException.class,
                () -> GameOutcome.resolve(
                        game,
                        null,
                        false,
                        false
                )
        );
    }
}
