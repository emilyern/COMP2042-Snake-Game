
package com.comp2042.controller;

import com.comp2042.model.GameState;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameLoopExecutionTest {

    private final TestSession session =
            new TestSession();

    // R11 - Pre-movement termination.

    @Test
    void shouldSkipMovementWhenGameAlreadyFinished() {

        session.score = session.winThreshold;

        session.gameLoop.tick();

        assertEquals(
                List.of("check", "stop"),
                session.actions
        );

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );
    }

    @Test
    void shouldSkipMovementAfterSessionDisposal() {

        session.playbackControl.dispose();

        session.actions.clear();

        session.gameLoop.tick();

        assertEquals(
                List.of("check"),
                session.actions
        );

        assertEquals(
                GameState.DISPOSED,
                session.playbackControl.getState()
        );
    }

    // R11 - Normal movement without coin collection.

    @Test
    void shouldCompleteNormalMovementTick() {

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        "check",
                        "move",
                        "complete:false",
                        "clearInput",
                        "shouldDraw",
                        "draw",
                        "display"
                ),
                session.actions
        );

        assertEquals(0, session.score);

        assertEquals(
                GameState.RUNNING,
                session.playbackControl.getState()
        );
    }

    // R11 - Coin collection and scoring.

    @Test
    void shouldProcessCoinCollectionInCorrectOrder() {

        session.collectCoin = true;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        "check",
                        "move",
                        "powerUp",
                        "incrementScore",
                        "checkWin",
                        "spawnCoin",
                        "complete:false",
                        "clearInput",
                        "shouldDraw",
                        "draw",
                        "display"
                ),
                session.actions
        );

        assertEquals(1, session.score);

        assertEquals(
                GameState.RUNNING,
                session.playbackControl.getState()
        );
    }

    // B03/R11 - Winning collection.

    @Test
    void shouldCompleteWinningTickWithoutSpawningCoin() {

        session.collectCoin = true;

        session.score = 2;

        session.winThreshold = 3;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        "check",
                        "move",
                        "powerUp",
                        "incrementScore",
                        "checkWin",
                        "complete:true",
                        "clearInput",
                        "draw",
                        "display",
                        "stop"
                ),
                session.actions
        );

        assertEquals(3, session.score);

        assertFalse(
                session.actions.contains("spawnCoin")
        );

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );
    }

    // B04/R07/R11 - Power-up effects may change
    // the maximum-score threshold.

    @Test
    void shouldCheckWinAfterPowerUpChangesThreshold() {

        session.collectCoin = true;

        session.score = 2;

        session.winThreshold = 5;

        session.lowerThresholdOnPowerUp = true;

        session.gameLoop.tick();

        assertEquals(3, session.score);

        assertEquals(3, session.winThreshold);

        assertTrue(
                session.actions.contains("complete:true")
        );

        assertFalse(
                session.actions.contains("spawnCoin")
        );

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );
    }

    // B09/B15/R11 - Fatal movement.

    @Test
    void shouldCompleteTickAfterFatalCollision() {

        session.dieOnMovement = true;

        session.drawAllowed = false;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        "check",
                        "move",
                        "complete:false",
                        "clearInput",
                        "shouldDraw",
                        "display",
                        "stop"
                ),
                session.actions
        );

        assertEquals(0, session.score);

        assertTrue(session.dead);

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );
    }

    // B10/R11 - Placement exhaustion.

    @Test
    void shouldCompleteTickAfterHandledPlacementExhaustion() {

        session.collectCoin = true;

        session.exhaustPlacement = true;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        "check",
                        "move",
                        "powerUp",
                        "incrementScore",
                        "checkWin",
                        "spawnCoin",
                        "stop",
                        "complete:false",
                        "clearInput",
                        "shouldDraw",
                        "draw",
                        "display"
                ),
                session.actions
        );

        assertEquals(1, session.score);

        assertTrue(
                session.placementExhausted
        );

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );
    }

    // B15/R11 - No movement after the winning tick.

    @Test
    void shouldNotExecuteAnotherTickAfterWinning() {

        session.collectCoin = true;

        session.score = 2;

        session.gameLoop.tick();

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );

        session.actions.clear();

        session.gameLoop.tick();

        assertEquals(
                List.of("check"),
                session.actions
        );

        assertEquals(3, session.score);
    }

    // R11 - Each tick should operate independently.

    @Test
    void shouldNotRetainPreviousCollectionResult() {

        session.collectCoin = true;

        session.gameLoop.tick();

        assertEquals(1, session.score);

        session.actions.clear();

        session.collectCoin = false;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        "check",
                        "move",
                        "complete:false",
                        "clearInput",
                        "shouldDraw",
                        "draw",
                        "display"
                ),
                session.actions
        );

        assertEquals(1, session.score);
    }

    @Test
    void shouldKeepGameLoopInstancesIndependent() {

        TestSession secondSession =
                new TestSession();

        session.collectCoin = true;

        session.gameLoop.tick();

        assertEquals(1, session.score);

        assertEquals(0, secondSession.score);

        assertTrue(
                secondSession.actions.isEmpty()
        );

        secondSession.gameLoop.tick();

        assertEquals(1, session.score);

        assertEquals(0, secondSession.score);

        assertEquals(
                GameState.RUNNING,
                secondSession.playbackControl.getState()
        );
    }

    // R11 - Independent tick-completion rules.

    @Test
    void shouldDrawBoardWhenDrawingIsAllowed() {

        List<String> actions =
                new ArrayList<>();

        GameLoop.finishMovementTick(
                false,
                () -> actions.add("clearInput"),
                () -> {
                    actions.add("shouldDraw");
                    return true;
                },
                () -> actions.add("draw"),
                () -> actions.add("display")
        );

        assertEquals(
                List.of(
                        "clearInput",
                        "shouldDraw",
                        "draw",
                        "display"
                ),
                actions
        );
    }

    @Test
    void shouldUpdateDisplayEvenWhenDrawingIsSkipped() {

        List<String> actions =
                new ArrayList<>();

        GameLoop.finishMovementTick(
                false,
                () -> actions.add("clearInput"),
                () -> {
                    actions.add("shouldDraw");
                    return false;
                },
                () -> actions.add("draw"),
                () -> actions.add("display")
        );

        assertEquals(
                List.of(
                        "clearInput",
                        "shouldDraw",
                        "display"
                ),
                actions
        );
    }

    @Test
    void shouldAlwaysDrawFinalWinningMovement() {

        List<String> actions =
                new ArrayList<>();

        GameLoop.finishMovementTick(
                true,
                () -> actions.add("clearInput"),
                () -> {
                    fail(
                            "Winning tick must bypass normal draw condition"
                    );
                    return false;
                },
                () -> actions.add("draw"),
                () -> actions.add("display")
        );

        assertEquals(
                List.of(
                        "clearInput",
                        "draw",
                        "display"
                ),
                actions
        );
    }

    // Test double - Simulate the current gameplay operations
    // without constructing JavaFX images or windows.

    private static final class TestSession {

        private final List<String> actions =
                new ArrayList<>();

        private int score;

        private int winThreshold = 3;

        private boolean collectCoin;

        private boolean dead;

        private boolean dieOnMovement;

        private boolean placementExhausted;

        private boolean exhaustPlacement;

        private boolean lowerThresholdOnPowerUp;

        private boolean drawAllowed = true;

        private final PlaybackControl playbackControl =
                new PlaybackControl(
                        () -> actions.add("play"),
                        () -> actions.add("pause"),
                        () -> actions.add("stop")
                );

        private final GameLoop gameLoop =
                new GameLoop(
                        this::checkTermination,
                        this::moveSnake,
                        this::applyPowerUp,
                        this::incrementScore,
                        this::checkWin,
                        this::spawnCoin,
                        this::completeTick
                );

        private TestSession() {

            // Simulate starting a normal game session.
            playbackControl.onArrow(false);

            actions.clear();
        }

        private boolean checkTermination() {

            actions.add("check");

            return playbackControl.checkFinished(
                    isFinished()
            );
        }

        private boolean moveSnake() {

            actions.add("move");

            if (dieOnMovement) {

                dead = true;

                return false;
            }

            return collectCoin;
        }

        private void applyPowerUp() {

            actions.add("powerUp");

            if (lowerThresholdOnPowerUp) {

                winThreshold = 3;
            }
        }

        private void incrementScore() {

            actions.add("incrementScore");

            score++;
        }

        private boolean checkWin() {

            actions.add("checkWin");

            return score >= winThreshold;
        }

        private void spawnCoin() {

            actions.add("spawnCoin");

            // Simulate the existing controller's
            // placement-exhaustion handling.
            if (exhaustPlacement) {

                placementExhausted = true;

                playbackControl.checkFinished(true);
            }
        }

        private boolean isFinished() {

            return dead
                    || score >= winThreshold
                    || placementExhausted
                    || playbackControl.isDisposed();
        }

        private void completeTick(
                boolean wonAfterCollection) {

            actions.add(
                    "complete:" + wonAfterCollection
            );

            playbackControl.completeTick(
                    () -> GameLoop.finishMovementTick(
                            wonAfterCollection,
                            () -> actions.add("clearInput"),
                            () -> {
                                actions.add("shouldDraw");
                                return drawAllowed;
                            },
                            () -> actions.add("draw"),
                            () -> actions.add("display")
                    ),
                    this::isFinished
            );
        }
    }
}
