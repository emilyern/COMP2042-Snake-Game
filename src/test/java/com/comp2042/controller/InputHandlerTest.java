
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

    // R10 - Starting gameplay.

    @Test
    void shouldStartGameplayOnlyOnce() {

        assertFalse(
                session.handler.handle(
                        KeyCode.LEFT,
                        false
                )
        );

        session.inputState.clearKeyPressed();

        session.handler.handle(
                KeyCode.LEFT,
                false
        );

        assertEquals(
                List.of("play"),
                session.actions
        );

        assertEquals(
                GameState.RUNNING,
                session.playbackControl.getState()
        );
    }

    // R10 - Direction mapping.

    @ParameterizedTest
    @EnumSource(
            value = KeyCode.class,
            names = {"UP", "DOWN", "LEFT", "RIGHT"}
    )
    void shouldMapArrowKeysToCorrectDirections(
            KeyCode keyCode) {

        // Set a valid initial direction so that the
        // requested movement is not a direction reversal.
        if (keyCode == KeyCode.LEFT
                || keyCode == KeyCode.RIGHT) {

            session.inputState.tryChangeDirection(
                    Direction.UP
            );

            session.inputState.clearKeyPressed();
        }

        Direction previous =
                session.inputState.getDirection();

        Direction expected =
                Direction.valueOf(keyCode.name());

        session.handler.handle(
                keyCode,
                false
        );

        assertEquals(
                expected,
                session.inputState.getDirection()
        );

        assertEquals(
                List.of(new Turn(previous, expected)),
                session.turns
        );
    }

    // B02/R10 - Direction reversal.

    @Test
    void shouldRejectInvalidDirectionReversal() {

        session.handler.handle(
                KeyCode.RIGHT,
                false
        );

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(
                session.turns.isEmpty()
        );

        assertFalse(
                session.inputState.isKeyPressed()
        );
    }

    // B12/R10 - Input locking.

    @Test
    void shouldRejectAdditionalInputDuringSameTick() {

        session.handler.handle(
                KeyCode.UP,
                false
        );

        session.handler.handle(
                KeyCode.RIGHT,
                false
        );

        assertEquals(
                Direction.UP,
                session.inputState.getDirection()
        );

        assertEquals(
                List.of(
                        new Turn(
                                Direction.LEFT,
                                Direction.UP
                        )
                ),
                session.turns
        );

        assertTrue(
                session.inputState.isKeyPressed()
        );
    }

    @Test
    void shouldAcceptNewDirectionAfterMovementTick() {

        session.handler.handle(
                KeyCode.UP,
                false
        );

        session.inputState.clearKeyPressed();

        session.handler.handle(
                KeyCode.RIGHT,
                false
        );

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
                        new Turn(
                                Direction.LEFT,
                                Direction.UP
                        ),
                        new Turn(
                                Direction.UP,
                                Direction.RIGHT
                        )
                ),
                session.turns
        );
    }

    // B13/R10 - Pause and resume.

    @Test
    void shouldIgnorePauseBeforeGameStarts() {

        assertFalse(
                session.handler.handle(
                        KeyCode.P,
                        false
                )
        );

        assertTrue(
                session.actions.isEmpty()
        );

        assertEquals(
                GameState.READY,
                session.playbackControl.getState()
        );
    }

    @Test
    void shouldPauseAndResumeGameplay() {

        session.handler.handle(
                KeyCode.LEFT,
                false
        );

        session.handler.handle(
                KeyCode.P,
                false
        );

        assertEquals(
                GameState.PAUSED,
                session.playbackControl.getState()
        );

        session.handler.handle(
                KeyCode.P,
                false
        );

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

        session.handler.handle(
                KeyCode.LEFT,
                false
        );

        session.handler.handle(
                KeyCode.P,
                false
        );

        session.inputState.clearKeyPressed();

        session.turns.clear();

        session.handler.handle(
                KeyCode.UP,
                false
        );

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(
                session.turns.isEmpty()
        );

        assertEquals(
                GameState.PAUSED,
                session.playbackControl.getState()
        );

        assertEquals(
                List.of("play", "pause"),
                session.actions
        );
    }

    // B15/R10 - Finished gameplay.

    @Test
    void shouldBlockMovementWhenGameFinished() {

        session.finished = true;

        session.handler.handle(
                KeyCode.UP,
                false
        );

        session.handler.handle(
                KeyCode.P,
                false
        );

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(
                session.turns.isEmpty()
        );

        assertTrue(
                session.actions.isEmpty()
        );
    }

    @Test
    void shouldBlockMovementWhenPlaybackFinished() {

        session.playbackControl.checkFinished(true);

        session.actions.clear();

        session.handler.handle(
                KeyCode.UP,
                false
        );

        session.handler.handle(
                KeyCode.P,
                false
        );

        assertTrue(
                session.actions.isEmpty()
        );

        assertTrue(
                session.turns.isEmpty()
        );

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );
    }

    // B14/R10 - Disposed sessions.

    @Test
    void shouldIgnoreAllInputAfterDisposal() {

        session.playbackControl.dispose();

        session.actions.clear();

        KeyCode[] keys = {

                KeyCode.UP,

                KeyCode.DOWN,

                KeyCode.LEFT,

                KeyCode.RIGHT,

                KeyCode.P,

                KeyCode.TAB,

                KeyCode.PLUS,

                KeyCode.MINUS,

                KeyCode.F11,

                KeyCode.ESCAPE
        };

        for (KeyCode keyCode : keys) {

            assertFalse(
                    session.handler.handle(
                            keyCode,
                            false
                    )
            );
        }

        assertTrue(
                session.actions.isEmpty()
        );

        assertTrue(
                session.turns.isEmpty()
        );

        assertTrue(
                session.fullscreenRequests.isEmpty()
        );

        assertEquals(
                GameState.DISPOSED,
                session.playbackControl.getState()
        );
    }

    // R10 - Reset-command routing.

    @Test
    void shouldRouteResetFromReadyState() {

        assertFalse(
                session.handler.handle(
                        KeyCode.TAB,
                        false
                )
        );

        assertEquals(
                List.of("reset"),
                session.actions
        );
    }

    @Test
    void shouldRouteResetFromPausedState() {

        session.handler.handle(
                KeyCode.LEFT,
                false
        );

        session.handler.handle(
                KeyCode.P,
                false
        );

        session.actions.clear();

        session.handler.handle(
                KeyCode.TAB,
                false
        );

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

        session.handler.handle(
                KeyCode.TAB,
                false
        );

        assertEquals(
                List.of("reset"),
                session.actions
        );
    }

    // B19/R10 - Fullscreen commands.

    @ParameterizedTest
    @EnumSource(
            value = KeyCode.class,
            names = {"PLUS", "ADD"}
    )
    void shouldEnterFullscreenUsingSupportedKeys(
            KeyCode keyCode) {

        assertTrue(
                session.handler.handle(
                        keyCode,
                        false
                )
        );

        assertTrue(
                session.fullscreen
        );

        assertEquals(
                List.of(true),
                session.fullscreenRequests
        );

        assertTrue(
                session.actions.isEmpty()
        );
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
                session.handler.handle(
                        keyCode,
                        false
                )
        );

        assertFalse(
                session.fullscreen
        );

        assertEquals(
                List.of(false),
                session.fullscreenRequests
        );

        assertTrue(
                session.actions.isEmpty()
        );
    }

    @Test
    void shouldSupportShiftEqualsForFullscreen() {

        assertTrue(
                session.handler.handle(
                        KeyCode.EQUALS,
                        true
                )
        );

        assertTrue(
                session.fullscreen
        );

        assertEquals(
                List.of(true),
                session.fullscreenRequests
        );
    }

    @Test
    void shouldIgnoreEqualsWithoutShift() {

        assertFalse(
                session.handler.handle(
                        KeyCode.EQUALS,
                        false
                )
        );

        assertFalse(
                session.fullscreen
        );

        assertTrue(
                session.fullscreenRequests.isEmpty()
        );
    }

    @Test
    void shouldToggleFullscreenUsingF11() {

        assertTrue(
                session.handler.handle(
                        KeyCode.F11,
                        false
                )
        );

        assertTrue(
                session.fullscreen
        );

        assertTrue(
                session.handler.handle(
                        KeyCode.F11,
                        false
                )
        );

        assertFalse(
                session.fullscreen
        );

        assertEquals(
                List.of(true, false),
                session.fullscreenRequests
        );
    }

    // B14/B19/R10 - Escape-key behaviour.

    @Test
    void shouldExitFullscreenBeforeNavigatingToMenu() {

        session.fullscreen = true;

        assertTrue(
                session.handler.handle(
                        KeyCode.ESCAPE,
                        false
                )
        );

        assertFalse(
                session.fullscreen
        );

        assertFalse(
                session.playbackControl.isDisposed()
        );

        assertTrue(
                session.actions.isEmpty()
        );

        assertEquals(
                List.of(false),
                session.fullscreenRequests
        );

        // The second Escape exits the game.
        assertFalse(
                session.handler.handle(
                        KeyCode.ESCAPE,
                        false
                )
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

        session.handler.handle(
                KeyCode.LEFT,
                false
        );

        session.handler.handle(
                KeyCode.ESCAPE,
                false
        );

        assertEquals(
                List.of("play", "stop", "navigate"),
                session.actions
        );

        assertEquals(
                GameState.DISPOSED,
                session.playbackControl.getState()
        );

        // Repeated Escape must not navigate again.
        session.handler.handle(
                KeyCode.ESCAPE,
                false
        );

        assertEquals(
                List.of("play", "stop", "navigate"),
                session.actions
        );
    }

    // R10 - Unsupported input.

    @Test
    void shouldIgnoreUnsupportedKeyboardInputs() {

        KeyCode[] keys = {

                KeyCode.A,

                KeyCode.B,

                KeyCode.SPACE,

                KeyCode.ENTER,

                KeyCode.SHIFT,

                KeyCode.CONTROL
        };

        for (KeyCode keyCode : keys) {

            assertFalse(
                    session.handler.handle(
                            keyCode,
                            false
                    )
            );
        }

        assertTrue(
                session.actions.isEmpty()
        );

        assertTrue(
                session.turns.isEmpty()
        );

        assertTrue(
                session.fullscreenRequests.isEmpty()
        );

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );
    }

    @Test
    void shouldConsumeRedundantFullscreenCommands() {

        session.fullscreen = true;

        assertTrue(
                session.handler.handle(
                        KeyCode.PLUS,
                        false
                )
        );

        session.fullscreen = false;

        assertTrue(
                session.handler.handle(
                        KeyCode.MINUS,
                        false
                )
        );

        // No redundant fullscreen changes requested.
        assertTrue(
                session.fullscreenRequests.isEmpty()
        );
    }

    // Test helper - Record accepted direction changes.

    private record Turn(
            Direction previous,
            Direction current) {
    }

    // Test double - Simulate gameplay operations
    // without constructing JavaFX windows.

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
                            // No real graphical layout required.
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
                                        new Turn(
                                                previous,
                                                current
                                        )
                                ),
                        () -> actions.add("navigate")
                );

        private void requestFullscreen(boolean value) {

            fullscreenRequests.add(value);

            fullscreen = value;
        }
    }
}
