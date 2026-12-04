
package com.comp2042.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class GameStateMachineTest {

    // R09 - Initial state.

    @Test
    void shouldStartInReadyState() {

        GameStateMachine machine =
                new GameStateMachine();

        assertEquals(
                GameState.READY,
                machine.getState()
        );
    }

    // R09 - Start transition matrix.

    @ParameterizedTest
    @EnumSource(GameState.class)
    void shouldApplyCorrectStartTransition(
            GameState initialState) {

        GameStateMachine machine =
                createMachineInState(initialState);

        boolean expectedAccepted =
                initialState == GameState.READY;

        GameState expectedState =
                expectedAccepted
                        ? GameState.RUNNING
                        : initialState;

        assertEquals(
                expectedAccepted,
                machine.start()
        );

        assertEquals(
                expectedState,
                machine.getState()
        );
    }

    // R09 - Pause transition matrix.

    @ParameterizedTest
    @EnumSource(GameState.class)
    void shouldApplyCorrectPauseTransition(
            GameState initialState) {

        GameStateMachine machine =
                createMachineInState(initialState);

        boolean expectedAccepted =
                initialState == GameState.RUNNING;

        GameState expectedState =
                expectedAccepted
                        ? GameState.PAUSED
                        : initialState;

        assertEquals(
                expectedAccepted,
                machine.pause()
        );

        assertEquals(
                expectedState,
                machine.getState()
        );
    }

    // R09 - Resume transition matrix.

    @ParameterizedTest
    @EnumSource(GameState.class)
    void shouldApplyCorrectResumeTransition(
            GameState initialState) {

        GameStateMachine machine =
                createMachineInState(initialState);

        boolean expectedAccepted =
                initialState == GameState.PAUSED;

        GameState expectedState =
                expectedAccepted
                        ? GameState.RUNNING
                        : initialState;

        assertEquals(
                expectedAccepted,
                machine.resume()
        );

        assertEquals(
                expectedState,
                machine.getState()
        );
    }

    // R09 - Finish transition matrix.

    @ParameterizedTest
    @EnumSource(GameState.class)
    void shouldApplyCorrectFinishTransition(
            GameState initialState) {

        GameStateMachine machine =
                createMachineInState(initialState);

        boolean expectedAccepted =
                initialState != GameState.FINISHED
                        && initialState != GameState.DISPOSED;

        GameState expectedState =
                expectedAccepted
                        ? GameState.FINISHED
                        : initialState;

        assertEquals(
                expectedAccepted,
                machine.finish()
        );

        assertEquals(
                expectedState,
                machine.getState()
        );
    }

    // R09 - Reset transition matrix.

    @ParameterizedTest
    @EnumSource(GameState.class)
    void shouldApplyCorrectResetTransition(
            GameState initialState) {

        GameStateMachine machine =
                createMachineInState(initialState);

        boolean expectedAccepted =
                initialState != GameState.DISPOSED;

        GameState expectedState =
                expectedAccepted
                        ? GameState.READY
                        : initialState;

        assertEquals(
                expectedAccepted,
                machine.reset()
        );

        assertEquals(
                expectedState,
                machine.getState()
        );
    }

    // R09 - Disposal transition matrix.

    @ParameterizedTest
    @EnumSource(GameState.class)
    void shouldApplyCorrectDisposeTransition(
            GameState initialState) {

        GameStateMachine machine =
                createMachineInState(initialState);

        boolean expectedAccepted =
                initialState != GameState.DISPOSED;

        assertEquals(
                expectedAccepted,
                machine.dispose()
        );

        assertEquals(
                GameState.DISPOSED,
                machine.getState()
        );
    }

    // R09 - Lifecycle query verification.

    @ParameterizedTest
    @EnumSource(GameState.class)
    void shouldReturnCorrectLifecycleQueries(
            GameState initialState) {

        GameStateMachine machine =
                createMachineInState(initialState);

        assertEquals(
                initialState == GameState.READY,
                machine.canStart()
        );

        assertEquals(
                initialState == GameState.RUNNING,
                machine.canPause()
        );

        assertEquals(
                initialState == GameState.PAUSED,
                machine.canResume()
        );

        assertEquals(
                initialState != GameState.DISPOSED,
                machine.canReset()
        );

        assertEquals(
                initialState == GameState.READY
                        || initialState == GameState.RUNNING,
                machine.acceptsMovementInput()
        );

        assertEquals(
                initialState == GameState.FINISHED,
                machine.isFinished()
        );

        assertEquals(
                initialState == GameState.DISPOSED,
                machine.isDisposed()
        );

        assertEquals(
                initialState == GameState.FINISHED
                        || initialState == GameState.DISPOSED,
                machine.isTerminated()
        );

        // Query methods must not modify state.
        assertEquals(
                initialState,
                machine.getState()
        );
    }

    // R09 - Complete gameplay lifecycle.

    @Test
    void shouldSupportCompleteGameLifecycle() {

        GameStateMachine machine =
                new GameStateMachine();

        assertTrue(machine.start());

        assertEquals(
                GameState.RUNNING,
                machine.getState()
        );

        assertTrue(machine.pause());

        assertEquals(
                GameState.PAUSED,
                machine.getState()
        );

        assertTrue(machine.resume());

        assertEquals(
                GameState.RUNNING,
                machine.getState()
        );

        assertTrue(machine.finish());

        assertEquals(
                GameState.FINISHED,
                machine.getState()
        );

        assertTrue(machine.reset());

        assertEquals(
                GameState.READY,
                machine.getState()
        );

        assertTrue(machine.start());

        assertEquals(
                GameState.RUNNING,
                machine.getState()
        );

        assertTrue(machine.dispose());

        assertEquals(
                GameState.DISPOSED,
                machine.getState()
        );

        assertFalse(machine.reset());

        assertFalse(machine.start());
    }

    // R09 - Independent game-session state.

    @Test
    void shouldKeepStateMachineInstancesIndependent() {

        GameStateMachine first =
                new GameStateMachine();

        GameStateMachine second =
                new GameStateMachine();

        assertTrue(first.start());

        assertTrue(first.pause());

        assertTrue(second.dispose());

        assertEquals(
                GameState.PAUSED,
                first.getState()
        );

        assertEquals(
                GameState.DISPOSED,
                second.getState()
        );

        assertTrue(first.resume());

        assertFalse(second.resume());

        assertEquals(
                GameState.RUNNING,
                first.getState()
        );

        assertEquals(
                GameState.DISPOSED,
                second.getState()
        );
    }

    // Test helper - Create a machine in any valid state.

    private GameStateMachine createMachineInState(
            GameState targetState) {

        GameStateMachine machine =
                new GameStateMachine();

        switch (targetState) {

            case READY -> {
                // No transition required.
            }

            case RUNNING -> {
                assertTrue(machine.start());
            }

            case PAUSED -> {
                assertTrue(machine.start());
                assertTrue(machine.pause());
            }

            case FINISHED -> {
                assertTrue(machine.start());
                assertTrue(machine.finish());
            }

            case DISPOSED -> {
                assertTrue(machine.dispose());
            }
        }

        assertEquals(
                targetState,
                machine.getState()
        );

        return machine;
    }
}
