package com.comp2042.controller;

import com.comp2042.model.Direction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InputStateTest {

    private InputState inputState;

    @BeforeEach
    void setUp() {

        inputState = new InputState();
    }

    @Test
    void shouldInitializeWithLeftDirection() {

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );
    }

    @Test
    void shouldInitializeWithLeftPreviousDirection() {

        assertEquals(
                Direction.LEFT,
                inputState.getLastDirection()
        );
    }

    @Test
    void shouldInitializeWithKeyPressedFalse() {

        assertFalse(inputState.isKeyPressed());
    }

    @Test
    void shouldUpdateCurrentDirection() {

        assertTrue(
                inputState.tryChangeDirection(Direction.UP)
        );

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );
    }

    @Test
    void shouldUpdatePreviousDirection() {

        inputState.tryChangeDirection(Direction.UP);

        inputState.clearKeyPressed();

        inputState.tryChangeDirection(Direction.RIGHT);

        assertEquals(
                Direction.UP,
                inputState.getLastDirection()
        );
    }

    @Test
    void shouldSetKeyPressedAfterValidInput() {

        inputState.tryChangeDirection(Direction.UP);

        assertTrue(inputState.isKeyPressed());
    }

    @Test
    void shouldClearKeyPressedAfterMovementTick() {

        inputState.tryChangeDirection(Direction.UP);

        inputState.clearKeyPressed();

        assertFalse(inputState.isKeyPressed());
    }

    @Test
    void shouldRejectOppositeDirection() {

        assertFalse(
                inputState.tryChangeDirection(Direction.RIGHT)
        );

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );

        assertFalse(inputState.isKeyPressed());
    }

    @Test
    void shouldRejectNullDirection() {

        assertFalse(
                inputState.tryChangeDirection(null)
        );

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );
    }

    // F13 - Replaces the previous single-input restriction.

    @Test
    void shouldAcceptTwoInputsWithinSameTick() {

        assertTrue(
                inputState.tryChangeDirection(Direction.UP)
        );

        assertTrue(
                inputState.tryChangeDirection(Direction.RIGHT)
        );

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                inputState.getPendingDirections()
        );
    }

    @Test
    void shouldAcceptNewInputAfterMovementTick() {

        inputState.tryChangeDirection(Direction.UP);

        inputState.clearKeyPressed();

        assertTrue(
                inputState.tryChangeDirection(Direction.RIGHT)
        );

        assertEquals(
                Direction.RIGHT,
                inputState.getDirection()
        );
    }

    @Test
    void shouldResetCurrentDirection() {

        inputState.tryChangeDirection(Direction.UP);

        inputState.reset();

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );
    }

    @Test
    void shouldResetPreviousDirection() {

        inputState.tryChangeDirection(Direction.UP);

        inputState.clearKeyPressed();

        inputState.tryChangeDirection(Direction.RIGHT);

        inputState.reset();

        assertEquals(
                Direction.LEFT,
                inputState.getLastDirection()
        );
    }

    @Test
    void shouldClearKeyPressedWhenReset() {

        inputState.tryChangeDirection(Direction.UP);

        inputState.reset();

        assertFalse(inputState.isKeyPressed());
    }

    @Test
    void shouldMaintainIndependentCurrentDirectionBetweenSessions() {

        InputState secondSession = new InputState();

        inputState.tryChangeDirection(Direction.UP);

        assertEquals(
                Direction.LEFT,
                secondSession.getDirection()
        );
    }

    @Test
    void shouldMaintainIndependentPreviousDirectionBetweenSessions() {

        InputState secondSession = new InputState();

        inputState.tryChangeDirection(Direction.UP);

        inputState.clearKeyPressed();

        inputState.tryChangeDirection(Direction.RIGHT);

        assertEquals(
                Direction.LEFT,
                secondSession.getLastDirection()
        );
    }

    @Test
    void shouldMaintainIndependentKeyPressedBetweenSessions() {

        InputState secondSession = new InputState();

        inputState.tryChangeDirection(Direction.UP);

        assertFalse(secondSession.isKeyPressed());
    }

    @Test
    void shouldInitializeNewSessionIndependentlyOfPreviousSession() {

        inputState.tryChangeDirection(Direction.UP);

        InputState newSession = new InputState();

        assertEquals(
                Direction.LEFT,
                newSession.getDirection()
        );
    }
}