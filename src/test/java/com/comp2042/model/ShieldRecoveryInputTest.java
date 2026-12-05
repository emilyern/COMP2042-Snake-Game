
package com.comp2042.controller;

import com.comp2042.model.Direction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShieldRecoveryInputTest {

    private InputState inputState;

    @BeforeEach
    void setUp() {

        inputState = new InputState();
    }

    // Test 1 - Restore the previous direction.

    @Test
    void rejectedTurnShouldRestorePreviousDirection() {

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.UP
                )
        );

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );

        assertTrue(
                inputState.isKeyPressed()
        );

        inputState.rejectPendingDirection();

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );

        assertEquals(
                Direction.LEFT,
                inputState.getLastDirection()
        );

        assertFalse(
                inputState.isKeyPressed()
        );
    }

    // Test 2 - A new safe direction can be selected.

    @Test
    void rejectedTurnShouldUnlockRecoveryInput() {

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.UP
                )
        );

        inputState.rejectPendingDirection();

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.DOWN
                )
        );

        assertEquals(
                Direction.DOWN,
                inputState.getDirection()
        );

        assertEquals(
                Direction.LEFT,
                inputState.getLastDirection()
        );

        assertTrue(
                inputState.isKeyPressed()
        );
    }

    // Test 3 - Recovery cannot allow a direction reversal.

    @Test
    void recoveryShouldRejectOppositeDirection() {

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.UP
                )
        );

        inputState.rejectPendingDirection();

        assertFalse(
                inputState.tryChangeDirection(
                        Direction.RIGHT
                )
        );

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );

        assertFalse(
                inputState.isKeyPressed()
        );
    }

    // Test 4 - Preserve the current direction
    // if no new turn was queued.

    @Test
    void rejectionWithoutPendingTurnShouldPreserveDirection() {

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.UP
                )
        );

        // A completed movement unlocks input.

        inputState.clearKeyPressed();

        inputState.rejectPendingDirection();

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );

        assertEquals(
                Direction.UP,
                inputState.getLastDirection()
        );

        assertFalse(
                inputState.isKeyPressed()
        );
    }

    // Test 5 - Restart restores the original input state.

    @Test
    void resetAfterRecoveryShouldRestoreInitialState() {

        inputState.tryChangeDirection(
                Direction.UP
        );

        inputState.rejectPendingDirection();

        inputState.tryChangeDirection(
                Direction.DOWN
        );

        inputState.reset();

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );

        assertEquals(
                Direction.LEFT,
                inputState.getLastDirection()
        );

        assertFalse(
                inputState.isKeyPressed()
        );
    }
}
