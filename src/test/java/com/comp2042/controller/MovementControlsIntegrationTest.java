package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GameState;

import javafx.scene.input.KeyCode;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F13 - Verifies integration between keyboard input,
 * direction buffering, playback and movement ticks.
 */
class MovementControlsIntegrationTest {

    // =====================================================
    // Test 1 - Rapid consecutive direction changes
    // =====================================================

    @Test
    void shouldExecuteRapidTurnsInCorrectOrder() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.D);

        assertEquals(
                GameState.RUNNING,
                session.playback.getState()
        );

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                session.inputState.getPendingDirections()
        );

        assertTrue(
                session.executedDirections.isEmpty()
        );

        session.tick();

        assertEquals(
                List.of(Direction.UP),
                session.executedDirections
        );

        assertEquals(
                List.of(Direction.RIGHT),
                session.inputState.getPendingDirections()
        );

        session.tick();

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                session.executedDirections
        );

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );
    }

    // =====================================================
    // Test 2 - Continue moving when the buffer is empty
    // =====================================================

    @Test
    void shouldContinueMovingInLastExecutedDirection() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.RIGHT);

        session.tick();

        session.tick();

        session.tick();

        session.tick();

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT,
                        Direction.RIGHT,
                        Direction.RIGHT
                ),
                session.executedDirections
        );

        assertFalse(
                session.inputState.isKeyPressed()
        );
    }

    // =====================================================
    // Test 3 - Buffer overflow
    // =====================================================

    @Test
    void shouldIgnoreThirdDirectionUntilBufferHasSpace() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.D);

        // Buffer is full. DOWN must be ignored.

        session.press(KeyCode.S);

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                session.inputState.getPendingDirections()
        );

        session.tick();

        // One queue position is now available.

        session.press(KeyCode.S);

        assertEquals(
                List.of(
                        Direction.RIGHT,
                        Direction.DOWN
                ),
                session.inputState.getPendingDirections()
        );

        session.tick();

        session.tick();

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT,
                        Direction.DOWN
                ),
                session.executedDirections
        );
    }

    // =====================================================
    // Test 4 - Mixed keyboard controls
    // =====================================================

    @Test
    void shouldSupportMixedKeyboardControls() {

        TestSession session = new TestSession();

        session.press(KeyCode.UP);

        session.press(KeyCode.D);

        session.tick();

        session.press(KeyCode.DOWN);

        session.tick();

        session.press(KeyCode.A);

        session.tick();

        session.tick();

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT,
                        Direction.DOWN,
                        Direction.LEFT
                ),
                session.executedDirections
        );

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );
    }

    // =====================================================
    // Test 5 - Duplicate and reverse direction validation
    // =====================================================

    @Test
    void shouldRejectDuplicateAndReverseInputs() {

        TestSession session = new TestSession();

        // RIGHT reverses the initial LEFT movement.

        session.press(KeyCode.D);

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );

        session.press(KeyCode.W);

        // Duplicate UP.

        session.press(KeyCode.UP);

        // DOWN reverses the queued UP direction.

        session.press(KeyCode.S);

        assertEquals(
                List.of(Direction.UP),
                session.inputState.getPendingDirections()
        );

        session.press(KeyCode.RIGHT);

        session.tick();

        session.tick();

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                session.executedDirections
        );
    }

    // =====================================================
    // Test 6 - Pause preserves buffered movement
    // =====================================================

    @Test
    void shouldPreserveBufferedInputsDuringPause() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.D);

        session.press(KeyCode.P);

        assertEquals(
                GameState.PAUSED,
                session.playback.getState()
        );

        session.press(KeyCode.S);

        session.press(KeyCode.LEFT);

        session.tick();

        session.tick();

        assertTrue(
                session.executedDirections.isEmpty()
        );

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                session.inputState.getPendingDirections()
        );

        // Resume and execute the preserved directions.

        session.press(KeyCode.P);

        session.tick();

        session.tick();

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                session.executedDirections
        );

        assertEquals(
                GameState.RUNNING,
                session.playback.getState()
        );
    }

    // =====================================================
    // Test 7 - Restart clears pending directions
    // =====================================================

    @Test
    void restartShouldClearTheMovementBuffer() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.D);

        session.press(KeyCode.TAB);

        assertEquals(
                GameState.READY,
                session.playback.getState()
        );

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertFalse(
                session.inputState.isKeyPressed()
        );

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );

        session.press(KeyCode.S);

        session.tick();

        assertEquals(
                List.of(Direction.DOWN),
                session.executedDirections
        );
    }

    // =====================================================
    // Test 8 - Shield recovery clears unsafe directions
    // =====================================================

    @Test
    void shieldRecoveryShouldDiscardUnsafeBufferedTurns() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.D);

        // Simulate a shield-protected collision.

        session.inputState.rejectPendingDirection();

        assertEquals(
                Direction.LEFT,
                session.inputState.getDirection()
        );

        assertTrue(
                session.inputState
                        .getPendingDirections()
                        .isEmpty()
        );

        // Select a new safe movement direction.

        session.press(KeyCode.S);

        session.tick();

        assertEquals(
                List.of(Direction.DOWN),
                session.executedDirections
        );
    }

    // =====================================================
    // Test 9 - Prevent movement after game completion
    // =====================================================

    @Test
    void shouldStopExecutingBufferedInputsAfterCompletion() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.D);

        session.tick();

        session.finished = true;

        session.playback.checkFinished(true);

        assertEquals(
                GameState.FINISHED,
                session.playback.getState()
        );

        session.press(KeyCode.S);

        session.tick();

        session.tick();

        assertEquals(
                List.of(Direction.UP),
                session.executedDirections
        );
    }

    // =====================================================
    // Test 10 - Prevent movement after disposal
    // =====================================================

    @Test
    void shouldIgnoreMovementAfterSessionDisposal() {

        TestSession session = new TestSession();

        session.press(KeyCode.W);

        session.press(KeyCode.D);

        session.press(KeyCode.ESCAPE);

        assertEquals(
                GameState.DISPOSED,
                session.playback.getState()
        );

        session.press(KeyCode.S);

        session.press(KeyCode.A);

        session.tick();

        session.tick();

        assertTrue(
                session.executedDirections.isEmpty()
        );

        assertEquals(
                1,
                session.navigationCount
        );
    }

    // =====================================================
    // Test 11 - Redundant fullscreen commands
    // =====================================================

    @Test
    void shouldConsumeRedundantFullscreenCommands() {

        TestSession session = new TestSession();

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

        assertEquals(
                0,
                session.fullscreenRequests
        );
    }

    // =====================================================
    // Integration test fixture
    // =====================================================

    private static final class TestSession {

        private final InputState inputState =
                new InputState();

        private final List<Direction> executedDirections =
                new ArrayList<>();

        private boolean finished;

        private boolean fullscreen;

        private int navigationCount;

        private int fullscreenRequests;

        private final PlaybackControl playback =
                new PlaybackControl(

                        () -> {},

                        () -> {},

                        () -> {}
                );

        private final FullscreenControl fullscreenControl =
                new FullscreenControl(

                        () -> fullscreen,

                        this::requestFullscreen,

                        value -> {}
                );

        private final InputHandler handler =
                new InputHandler(

                        inputState,

                        playback,

                        fullscreenControl,

                        () -> finished,

                        () -> fullscreen,

                        () -> requestFullscreen(false),

                        this::restart,

                        (previous, current) -> {},

                        () -> navigationCount++
                );

        private final GameLoop gameLoop =
                new GameLoop(

                        // Check whether movement is allowed.

                        () -> playback.getState()
                                != GameState.RUNNING
                                || finished,

                        // Capture the actual executed direction.

                        this::move,

                        // No power-up effect required.

                        () -> {},

                        // No score update required.

                        () -> {},

                        // No victory required.

                        () -> false,

                        // No coin generation required.

                        () -> {},

                        // Complete exactly one movement tick.

                        won -> playback.completeTick(

                                () -> GameLoop.finishMovementTick(

                                        won,

                                        inputState::clearKeyPressed,

                                        () -> true,

                                        () -> {},

                                        () -> {}
                                ),

                                () -> finished
                        )
                );

        private void press(KeyCode keyCode) {

            handler.handle(
                    keyCode,
                    false
            );
        }

        private void tick() {

            gameLoop.tick();
        }

        private boolean move() {

            executedDirections.add(
                    inputState.getDirection()
            );

            // False indicates that no coin was collected.

            return false;
        }

        private void restart() {

            playback.reset();

            inputState.reset();

            executedDirections.clear();

            finished = false;
        }

        private void requestFullscreen(boolean value) {

            fullscreen = value;

            fullscreenRequests++;
        }
    }
}