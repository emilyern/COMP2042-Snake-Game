package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GameState;

import javafx.scene.input.KeyCode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InputHandlerTest {

    private final TestSession session =
            new TestSession();

    // =====================================================
    // Gameplay starting
    // =====================================================

    @Test
    void shouldStartGameplayOnlyOnce() {

        assertFalse(
                session.handler.handle(KeyCode.LEFT, false)
        );

        session.inputState.clearKeyPressed();

        session.handler.handle(KeyCode.LEFT, false);

        assertEquals(
                List.of("play"),
                session.actions
        );

        assertEquals(
                GameState.RUNNING,
                session.playbackControl.getState()
        );
    }

    // F13 - WASD can also start gameplay.

    @ParameterizedTest
    @EnumSource(
            value = KeyCode.class,
            names = {"W", "A", "S", "D"}
    )
    void shouldStartGameplayUsingWasd(KeyCode keyCode) {

        session.handler.handle(keyCode, false);

        assertEquals(
                List.of("play"),
                session.actions
        );

        assertEquals(
                GameState.RUNNING,
                session.playbackControl.getState()
        );
    }

    // =====================================================
    // Direction mapping
    // =====================================================

    @ParameterizedTest
    @EnumSource(
            value = KeyCode.class,
            names = {"UP", "DOWN", "LEFT", "RIGHT",
                    "W", "A", "S", "D"}
    )
    void shouldMapMovementKeysToCorrectDirections(
            KeyCode keyCode) {

        Direction expected = switch (keyCode) {

            case UP, W -> Direction.UP;

            case DOWN, S -> Direction.DOWN;

            case LEFT, A -> Direction.LEFT;

            case RIGHT, D -> Direction.RIGHT;

            default -> throw new IllegalArgumentException(
                    "Unsupported movement key"
            );
        };

        // Establish a valid starting direction.

        if (expected == Direction.LEFT
                || expected == Direction.RIGHT) {

            session.inputState.tryChangeDirection(
                    Direction.UP
            );

            session.inputState.clearKeyPressed();
        }

        Direction previous =
                session.inputState.getDirection();

        session.handler.handle(keyCode, false);

        assertEquals(
                expected,
                session.inputState.getDirection()
        );

        assertEquals(
                List.of(new Turn(previous, expected)),
                session.turns
        );
    }

    // =====================================================
    // Direction reversal
    // =====================================================

    @Test
    void shouldRejectInvalidDirectionReversal() {

        session.handler.handle(KeyCode.RIGHT, false);

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(session.turns.isEmpty());

        assertFalse(session.inputState.isKeyPressed());
    }

    // F13 - WASD follows the same reversal rules.

    @Test
    void shouldRejectInvalidWasdDirectionReversal() {

        session.handler.handle(KeyCode.D, false);

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(session.turns.isEmpty());

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );
    }

    // =====================================================
    // Buffered movement
    // =====================================================

    @Test
    void shouldBufferAdditionalInputDuringSameTick() {

        session.handler.handle(KeyCode.UP, false);

        session.handler.handle(KeyCode.RIGHT, false);

        assertEquals(
                Direction.UP,
                session.inputState.getDirection()
        );

        assertEquals(
                List.of(Direction.UP, Direction.RIGHT),
                session.inputState.getPendingDirections()
        );

        assertEquals(
                List.of(
                        new Turn(Direction.LEFT, Direction.UP),
                        new Turn(Direction.UP, Direction.RIGHT)
                ),
                session.turns
        );

        assertTrue(session.inputState.isKeyPressed());
    }

    @Test
    void shouldAcceptNewDirectionAfterMovementTick() {

        session.handler.handle(KeyCode.UP, false);

        session.inputState.clearKeyPressed();

        session.handler.handle(KeyCode.RIGHT, false);

        assertEquals(
                Direction.RIGHT,
                session.inputState.getDirection()
        );

        assertEquals(
                Direction.UP,
                session.inputState.getLastDirection()
        );

        assertEquals(
                List.of(
                        new Turn(Direction.LEFT, Direction.UP),
                        new Turn(Direction.UP, Direction.RIGHT)
                ),
                session.turns
        );
    }

    // F13 - Both keyboard schemes share the same buffer.

    @Test
    void shouldSupportMixedMovementControls() {

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.RIGHT, false);

        assertEquals(
                List.of(Direction.UP, Direction.RIGHT),
                session.inputState.getPendingDirections()
        );

        assertEquals(
                Direction.UP,
                session.inputState.getDirection()
        );

        session.inputState.clearKeyPressed();

        assertEquals(
                Direction.RIGHT,
                session.inputState.getDirection()
        );

        session.inputState.clearKeyPressed();

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );
    }

    @Test
    void shouldRejectDuplicateInputsFromDifferentControls() {

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.UP, false);

        assertEquals(
                List.of(Direction.UP),
                session.inputState.getPendingDirections()
        );

        assertEquals(1, session.turns.size());
    }

    @Test
    void shouldRejectReverseInputsFromDifferentControls() {

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.DOWN, false);

        assertEquals(
                List.of(Direction.UP),
                session.inputState.getPendingDirections()
        );

        assertEquals(1, session.turns.size());
    }

    @Test
    void shouldRejectAdditionalWasdInputWhenBufferIsFull() {

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.D, false);

        session.handler.handle(KeyCode.S, false);

        assertEquals(
                List.of(Direction.UP, Direction.RIGHT),
                session.inputState.getPendingDirections()
        );

        assertEquals(2, session.turns.size());
    }

    @Test
    void shouldRejectRepeatedWasdInput() {

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.W, false);

        assertEquals(
                List.of(Direction.UP),
                session.inputState.getPendingDirections()
        );

        assertEquals(1, session.turns.size());
    }

    // =====================================================
    // Pause and resume
    // =====================================================

    @Test
    void shouldIgnorePauseBeforeGameStarts() {

        assertFalse(
                session.handler.handle(KeyCode.P, false)
        );

        assertTrue(session.actions.isEmpty());

        assertEquals(
                GameState.READY,
                session.playbackControl.getState()
        );
    }

    @Test
    void shouldPauseAndResumeGameplay() {

        session.handler.handle(KeyCode.LEFT, false);

        session.handler.handle(KeyCode.P, false);

        assertEquals(
                GameState.PAUSED,
                session.playbackControl.getState()
        );

        session.handler.handle(KeyCode.P, false);

        assertEquals(
                GameState.RUNNING,
                session.playbackControl.getState()
        );

        assertEquals(
                List.of("play", "pause", "play"),
                session.actions
        );
    }

    @Test
    void shouldBlockMovementWhilePaused() {

        session.handler.handle(KeyCode.LEFT, false);

        session.handler.handle(KeyCode.P, false);

        session.inputState.clearKeyPressed();

        session.turns.clear();

        session.handler.handle(KeyCode.UP, false);

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(session.turns.isEmpty());

        assertEquals(
                GameState.PAUSED,
                session.playbackControl.getState()
        );

        assertEquals(
                List.of("play", "pause"),
                session.actions
        );
    }

    // F13 - WASD must not bypass pause protection.

    @ParameterizedTest
    @EnumSource(
            value = KeyCode.class,
            names = {"W", "A", "S", "D"}
    )
    void shouldBlockWasdMovementWhilePaused(
            KeyCode keyCode) {

        session.handler.handle(KeyCode.LEFT, false);

        session.handler.handle(KeyCode.P, false);

        session.handler.handle(keyCode, false);

        assertEquals(
                GameState.PAUSED,
                session.playbackControl.getState()
        );

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );

        assertTrue(session.turns.isEmpty());
    }

    @Test
    void shouldAcceptWasdAfterResumingGameplay() {

        session.handler.handle(KeyCode.LEFT, false);

        session.handler.handle(KeyCode.P, false);

        session.handler.handle(KeyCode.P, false);

        session.handler.handle(KeyCode.W, false);

        assertEquals(
                GameState.RUNNING,
                session.playbackControl.getState()
        );

        assertEquals(
                Direction.UP,
                session.inputState.getDirection()
        );

        assertEquals(
                List.of(Direction.UP),
                session.inputState.getPendingDirections()
        );
    }

    // =====================================================
    // Finished gameplay
    // =====================================================

    @Test
    void shouldBlockMovementWhenGameFinished() {

        session.finished = true;

        session.handler.handle(KeyCode.UP, false);

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.P, false);

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(session.turns.isEmpty());

        assertTrue(session.actions.isEmpty());
    }

    @Test
    void shouldBlockMovementWhenPlaybackFinished() {

        session.playbackControl.checkFinished(true);

        session.actions.clear();

        session.handler.handle(KeyCode.UP, false);

        session.handler.handle(KeyCode.W, false);

        session.handler.handle(KeyCode.P, false);

        assertTrue(session.actions.isEmpty());

        assertTrue(session.turns.isEmpty());

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );
    }

    // =====================================================
    // Disposed sessions
    // =====================================================

    @Test
    void shouldIgnoreAllInputAfterDisposal() {

        session.playbackControl.dispose();

        session.actions.clear();

        KeyCode[] keys = {

                KeyCode.UP,
                KeyCode.DOWN,
                KeyCode.LEFT,
                KeyCode.RIGHT,

                KeyCode.W,
                KeyCode.A,
                KeyCode.S,
                KeyCode.D,

                KeyCode.P,
                KeyCode.TAB,
                KeyCode.PLUS,
                KeyCode.MINUS,
                KeyCode.F11,
                KeyCode.ESCAPE
        };

        for (KeyCode keyCode : keys) {

            assertFalse(
                    session.handler.handle(keyCode, false)
            );
        }

        assertTrue(session.actions.isEmpty());

        assertTrue(session.turns.isEmpty());

        assertTrue(session.fullscreenRequests.isEmpty());

        assertEquals(
                GameState.DISPOSED,
                session.playbackControl.getState()
        );
    }

    // =====================================================
    // Reset-command routing
    // =====================================================

    @Test
    void shouldRouteResetFromReadyState() {

        assertFalse(
                session.handler.handle(KeyCode.TAB, false)
        );

        assertEquals(
                List.of("reset"),
                session.actions
        );
    }

    @Test
    void shouldRouteResetFromPausedState() {

        session.handler.handle(KeyCode.LEFT, false);

        session.handler.handle(KeyCode.P, false);

        session.actions.clear();

        session.handler.handle(KeyCode.TAB, false);

        assertEquals(
                List.of("reset"),
                session.actions
        );
    }

    @Test
    void shouldRouteResetFromFinishedState() {

        session.playbackControl.checkFinished(true);

        session.finished = true;

        session.actions.clear();

        session.handler.handle(KeyCode.TAB, false);

        assertEquals(
                List.of("reset"),
                session.actions
        );
    }

    // =====================================================
    // Fullscreen commands
    // =====================================================

    @ParameterizedTest
    @EnumSource(
            value = KeyCode.class,
            names = {"PLUS", "ADD"}
    )
    void shouldEnterFullscreenUsingSupportedKeys(
            KeyCode keyCode) {

        assertTrue(
                session.handler.handle(keyCode, false)
        );

        assertTrue(session.fullscreen);

        assertEquals(
                List.of(true),
                session.fullscreenRequests
        );

        assertTrue(session.actions.isEmpty());
    }

    @ParameterizedTest
    @EnumSource(
            value = KeyCode.class,
            names = {"MINUS", "SUBTRACT"}
    )
    void shouldExitFullscreenUsingSupportedKeys(
            KeyCode keyCode) {

        session.fullscreen = true;

        assertTrue(
                session.handler.handle(keyCode, false)
        );

        assertFalse(session.fullscreen);

        assertEquals(
                List.of(false),
                session.fullscreenRequests
        );

        assertTrue(session.actions.isEmpty());
    }

    @Test
    void shouldSupportShiftEqualsForFullscreen() {

        assertTrue(
                session.handler.handle(KeyCode.EQUALS, true)
        );

        assertTrue(session.fullscreen);

        assertEquals(
                List.of(true),
                session.fullscreenRequests
        );
    }

    @Test
    void shouldIgnoreEqualsWithoutShift() {

        assertFalse(
                session.handler.handle(KeyCode.EQUALS, false)
        );

        assertFalse(session.fullscreen);

        assertTrue(session.fullscreenRequests.isEmpty());
    }

    @Test
    void shouldToggleFullscreenUsingF11() {

        assertTrue(
                session.handler.handle(KeyCode.F11, false)
        );

        assertTrue(session.fullscreen);

        assertTrue(
                session.handler.handle(KeyCode.F11, false)
        );

        assertFalse(session.fullscreen);

        assertEquals(
                List.of(true, false),
                session.fullscreenRequests
        );
    }

    @Test
    void shouldConsumeRedundantFullscreenCommands() {

        session.fullscreen = true;

        assertTrue(
                session.handler.handle(KeyCode.PLUS, false)
        );

        session.fullscreen = false;

        assertTrue(
                session.handler.handle(KeyCode.MINUS, false)
        );

        assertTrue(session.fullscreenRequests.isEmpty());
    }

    // =====================================================
    // Escape-key behaviour
    // =====================================================

    @Test
    void shouldExitFullscreenBeforeNavigatingToMenu() {

        session.fullscreen = true;

        assertTrue(
                session.handler.handle(KeyCode.ESCAPE, false)
        );

        assertFalse(session.fullscreen);

        assertFalse(
                session.playbackControl.isDisposed()
        );

        assertTrue(session.actions.isEmpty());

        assertEquals(
                List.of(false),
                session.fullscreenRequests
        );

        assertFalse(
                session.handler.handle(KeyCode.ESCAPE, false)
        );

        assertEquals(
                List.of("stop", "navigate"),
                session.actions
        );

        assertTrue(
                session.playbackControl.isDisposed()
        );
    }

    @Test
    void shouldStopAnimationBeforeMenuNavigation() {

        session.handler.handle(KeyCode.LEFT, false);

        session.handler.handle(KeyCode.ESCAPE, false);

        assertEquals(
                List.of("play", "stop", "navigate"),
                session.actions
        );

        assertEquals(
                GameState.DISPOSED,
                session.playbackControl.getState()
        );

        session.handler.handle(KeyCode.ESCAPE, false);

        assertEquals(
                List.of("play", "stop", "navigate"),
                session.actions
        );
    }

    // =====================================================
    // Unsupported keyboard inputs
    // =====================================================

    @Test
    void shouldIgnoreUnsupportedKeyboardInputs() {

        // F13 - A is now a supported movement key.

        KeyCode[] keys = {

                KeyCode.B,
                KeyCode.SPACE,
                KeyCode.ENTER,
                KeyCode.SHIFT,
                KeyCode.CONTROL
        };

        for (KeyCode keyCode : keys) {

            assertFalse(
                    session.handler.handle(keyCode, false)
            );
        }

        assertTrue(session.actions.isEmpty());

        assertTrue(session.turns.isEmpty());

        assertTrue(session.fullscreenRequests.isEmpty());

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private record Turn(
            Direction previous,
            Direction current) {
    }

    private static final class TestSession {

        private final List<String> actions =
                new ArrayList<>();

        private final List<Turn> turns =
                new ArrayList<>();

        private final List<Boolean> fullscreenRequests =
                new ArrayList<>();

        private boolean finished;

        private boolean fullscreen;

        private final InputState inputState =
                new InputState();

        private final PlaybackControl playbackControl =
                new PlaybackControl(
                        () -> actions.add("play"),
                        () -> actions.add("pause"),
                        () -> actions.add("stop")
                );

        private final FullscreenControl fullscreenControl =
                new FullscreenControl(
                        () -> fullscreen,
                        this::requestFullscreen,
                        value -> {
                            // No graphical layout required.
                        }
                );

        private final InputHandler handler =
                new InputHandler(
                        inputState,
                        playbackControl,
                        fullscreenControl,
                        () -> finished,
                        () -> fullscreen,
                        () -> requestFullscreen(false),
                        () -> actions.add("reset"),
                        (previous, current) ->
                                turns.add(
                                        new Turn(previous, current)
                                ),
                        () -> actions.add("navigate")
                );

        private void requestFullscreen(boolean value) {

            fullscreenRequests.add(value);

            fullscreen = value;
        }
    }
}