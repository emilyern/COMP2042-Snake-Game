package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameState;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import javafx.scene.input.KeyCode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class PauseStateTest {

    private final List<String> animationCalls =
            new ArrayList<>();

    private final List<GameState> transitions =
            new ArrayList<>();

    private final AtomicBoolean finished =
            new AtomicBoolean(false);

    private PlaybackControl playbackControl;

    private PauseActions pauseActions;

    @BeforeEach
    void setUp() {

        playbackControl =
                new PlaybackControl(
                        () -> animationCalls.add("play"),
                        () -> animationCalls.add("pause"),
                        () -> animationCalls.add("stop")
                );

        pauseActions =
                new PauseActions(
                        playbackControl,
                        finished::get,
                        transitions::add,
                        () -> animationCalls.add("menu")
                );
    }

    private void startGame() {

        assertTrue(
                playbackControl.onArrow(false)
        );

        assertEquals(
                GameState.RUNNING,
                playbackControl.getState()
        );
    }

    // Test 1
    @Test
    void shouldPauseRunningGame() {

        startGame();

        pauseActions.toggle();

        assertTrue(
                pauseActions.isPaused()
        );

        assertEquals(
                GameState.PAUSED,
                playbackControl.getState()
        );

        assertEquals(
                List.of("play", "pause"),
                animationCalls
        );

        assertEquals(
                List.of(GameState.RUNNING),
                transitions
        );
    }

    // Test 2
    @Test
    void shouldResumePausedGame() {

        startGame();

        pauseActions.toggle();

        pauseActions.resume();

        assertFalse(
                pauseActions.isPaused()
        );

        assertEquals(
                GameState.RUNNING,
                playbackControl.getState()
        );

        assertEquals(
                List.of("play", "pause", "play"),
                animationCalls
        );

        assertEquals(
                List.of(
                        GameState.RUNNING,
                        GameState.PAUSED
                ),
                transitions
        );
    }

    // Test 3
    @Test
    void resumeButtonShouldNotPauseRunningGame() {

        startGame();

        pauseActions.resume();

        assertEquals(
                GameState.RUNNING,
                playbackControl.getState()
        );

        assertEquals(
                List.of("play"),
                animationCalls
        );

        assertTrue(
                transitions.isEmpty()
        );
    }

    // Test 4
    @Test
    void shouldNotPauseBeforeGameplayStarts() {

        pauseActions.toggle();

        assertEquals(
                GameState.READY,
                playbackControl.getState()
        );

        assertTrue(
                animationCalls.isEmpty()
        );

        assertTrue(
                transitions.isEmpty()
        );
    }

    // Test 5
    @Test
    void shouldNotPauseFinishedGame() {

        startGame();

        playbackControl.checkFinished(true);

        pauseActions.toggle();

        pauseActions.resume();

        assertEquals(
                GameState.FINISHED,
                playbackControl.getState()
        );

        assertEquals(
                List.of("play", "stop"),
                animationCalls
        );

        assertTrue(
                transitions.isEmpty()
        );
    }

    // Test 6
    @Test
    void shouldNotPauseDisposedGame() {

        startGame();

        playbackControl.dispose();

        pauseActions.toggle();

        pauseActions.resume();

        assertEquals(
                GameState.DISPOSED,
                playbackControl.getState()
        );

        assertEquals(
                List.of("play", "stop"),
                animationCalls
        );

        assertTrue(
                transitions.isEmpty()
        );
    }

    // Test 7
    @Test
    void shouldRejectResumeWhenGameFinishedConditionIsTrue() {

        startGame();

        pauseActions.toggle();

        finished.set(true);

        pauseActions.resume();

        assertEquals(
                GameState.PAUSED,
                playbackControl.getState()
        );

        assertEquals(
                List.of("play", "pause"),
                animationCalls
        );

        assertEquals(
                List.of(GameState.RUNNING),
                transitions
        );
    }

    // Test 8
    @Test
    void shouldRejectMovementInputWhilePaused() {

        InputState inputState =
                new InputState();

        FullscreenControl fullscreenControl =
                new FullscreenControl(
                        () -> false,
                        requested -> {},
                        applied -> {}
                );

        InputHandler inputHandler =
                new InputHandler(
                        inputState,
                        playbackControl,
                        fullscreenControl,
                        finished::get,
                        () -> false,
                        () -> {},
                        () -> {},
                        (previous, current) -> {},
                        () -> {}
                );

        inputHandler.handle(
                KeyCode.UP,
                false
        );

        assertEquals(
                GameState.RUNNING,
                playbackControl.getState()
        );

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );

        inputState.clearKeyPressed();

        pauseActions.toggle();

        inputHandler.handle(
                KeyCode.RIGHT,
                false
        );

        assertEquals(
                GameState.PAUSED,
                playbackControl.getState()
        );

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );
    }

    // Test 9
    @Test
    void shouldSupportRepeatedPauseAndResumeCycles() {

        startGame();

        for (int index = 0;
             index < 5;
             index++) {

            pauseActions.toggle();

            assertTrue(
                    pauseActions.isPaused()
            );

            pauseActions.toggle();

            assertEquals(
                    GameState.RUNNING,
                    playbackControl.getState()
            );
        }

        assertEquals(
                11,
                animationCalls.size()
        );

        assertEquals(
                10,
                transitions.size()
        );

        assertFalse(
                animationCalls.contains("stop")
        );
    }

    // Test 10
    @Test
    void shouldClearPausedStateAfterReset() {

        startGame();

        pauseActions.toggle();

        playbackControl.reset();

        assertFalse(
                pauseActions.isPaused()
        );

        assertEquals(
                GameState.READY,
                playbackControl.getState()
        );

        assertEquals(
                List.of(
                        "play",
                        "pause",
                        "stop"
                ),
                animationCalls
        );
    }

    // Test 11
    @Test
    void shouldDisposePausedSessionWhenReturningToMenu() {

        startGame();

        pauseActions.toggle();

        pauseActions.exitToMenu();

        // Repeated requests must not navigate again.
        pauseActions.exitToMenu();

        assertEquals(
                GameState.DISPOSED,
                playbackControl.getState()
        );

        assertFalse(
                pauseActions.isPaused()
        );

        assertEquals(
                List.of(
                        "play",
                        "pause",
                        "stop",
                        "menu"
                ),
                animationCalls
        );
    }

    // Test 12
    @Test
    void shouldPreserveModelStateDuringPauseAndResumeActions() {

        Game game =
                new Game(
                        GameConfig.defaults()
                );

        Obstacle obstacle =
                new Obstacle(20, 20);

        Snake snake =
                new Snake(
                        20,
                        20,
                        false,
                        obstacle
                );

        snake.move(Direction.LEFT);

        game.incScore();

        game.addPoints(15);

        GridPoint previousHead =
                snake.getHead();

        List<GridPoint> previousBody =
                snake.getBody();

        List<GridPoint> previousObstacles =
                obstacle.getObstacles();

        int previousScore =
                game.getScorePoints();

        startGame();

        pauseActions.toggle();

        pauseActions.resume();

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertEquals(
                previousBody,
                snake.getBody()
        );

        assertEquals(
                previousObstacles,
                obstacle.getObstacles()
        );

        assertEquals(
                previousScore,
                game.getScorePoints()
        );

        assertFalse(
                animationCalls.contains("stop")
        );

        assertEquals(
                GameState.RUNNING,
                playbackControl.getState()
        );
    }
}