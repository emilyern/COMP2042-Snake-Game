package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;
import com.comp2042.model.save.SnakeSnapshot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BufferedInputStateTest {

    private InputState state;

    @BeforeEach
    void setUp() {

        state = new InputState();
    }

    // Test helper.

    private void queueTwoTurns() {

        assertTrue(
                state.tryChangeDirection(Direction.UP)
        );

        assertTrue(
                state.tryChangeDirection(Direction.RIGHT)
        );
    }

    // Test 1 - Execute one direction per movement tick.

    @Test
    void shouldExecuteOneDirectionPerTick() {

        queueTwoTurns();

        assertEquals(
                Direction.UP,
                state.getDirection()
        );

        state.clearKeyPressed();

        assertEquals(
                Direction.RIGHT,
                state.getDirection()
        );

        assertEquals(
                Direction.UP,
                state.getLastDirection()
        );

        assertTrue(state.isKeyPressed());

        state.clearKeyPressed();

        assertEquals(
                Direction.RIGHT,
                state.getDirection()
        );

        assertFalse(state.isKeyPressed());
    }

    // Test 2 - Reject queue overflow.

    @Test
    void shouldRejectThirdPendingDirection() {

        queueTwoTurns();

        assertFalse(
                state.tryChangeDirection(Direction.DOWN)
        );

        assertEquals(
                2,
                state.getPendingDirections().size()
        );
    }

    // Test 3 - Reject duplicate directions.

    @Test
    void shouldRejectDuplicateDirection() {

        assertFalse(
                state.tryChangeDirection(Direction.LEFT)
        );

        assertTrue(
                state.tryChangeDirection(Direction.UP)
        );

        assertFalse(
                state.tryChangeDirection(Direction.UP)
        );
    }

    // Test 4 - Reject buffered direction reversal.

    @Test
    void shouldRejectReverseOfBufferedDirection() {

        state.tryChangeDirection(Direction.UP);

        assertFalse(
                state.tryChangeDirection(Direction.DOWN)
        );

        assertEquals(
                List.of(Direction.UP),
                state.getPendingDirections()
        );
    }

    // Test 5 - Accept input after consuming one turn.

    @Test
    void shouldAcceptNewInputAfterMovementTick() {

        queueTwoTurns();

        state.clearKeyPressed();

        assertTrue(
                state.tryChangeDirection(Direction.DOWN)
        );

        assertEquals(
                List.of(
                        Direction.RIGHT,
                        Direction.DOWN
                ),
                state.getPendingDirections()
        );
    }

    // Test 6 - Shield recovery clears unsafe movements.

    @Test
    void shieldRecoveryShouldClearBothPendingDirections() {

        queueTwoTurns();

        state.rejectPendingDirection();

        assertEquals(
                Direction.LEFT,
                state.getDirection()
        );

        assertTrue(
                state.getPendingDirections().isEmpty()
        );

        assertFalse(state.isKeyPressed());
    }

    // Test 7 - Restart clears the entire input buffer.

    @Test
    void resetShouldClearEntireBuffer() {

        queueTwoTurns();

        state.clearKeyPressed();

        state.reset();

        assertEquals(
                Direction.LEFT,
                state.getDirection()
        );

        assertEquals(
                Direction.LEFT,
                state.getLastDirection()
        );

        assertTrue(
                state.getPendingDirections().isEmpty()
        );
    }

    // Test 8 - Preserve both directions in a snapshot.

    @Test
    void snapshotShouldPreserveBothPendingDirections() {

        queueTwoTurns();

        SnakeSnapshot snapshot =
                state.snapshot(
                        List.of(
                                new GridPoint(5, 5),
                                new GridPoint(6, 5)
                        )
                );

        assertEquals(
                Direction.UP,
                snapshot.direction()
        );

        assertEquals(
                Direction.LEFT,
                snapshot.lastDirection()
        );

        assertEquals(
                Direction.RIGHT,
                snapshot.secondPendingDirection()
        );

        assertTrue(snapshot.keyPressed());
    }

    // Test 9 - Restore queued directions in FIFO order.

    @Test
    void restoreShouldPreserveBufferedDirectionOrder() {

        queueTwoTurns();

        SnakeSnapshot snapshot =
                state.snapshot(
                        List.of(
                                new GridPoint(5, 5),
                                new GridPoint(6, 5)
                        )
                );

        InputState restored = new InputState();

        restored.restore(snapshot);

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.RIGHT
                ),
                restored.getPendingDirections()
        );

        assertEquals(
                Direction.UP,
                restored.getDirection()
        );

        restored.clearKeyPressed();

        assertEquals(
                Direction.RIGHT,
                restored.getDirection()
        );

        restored.clearKeyPressed();

        assertFalse(restored.isKeyPressed());
    }

    // Test 10 - Restoration replaces previous inputs.

    @Test
    void restoreShouldReplaceExistingBufferedDirections() {

        queueTwoTurns();

        SnakeSnapshot snapshot =
                new SnakeSnapshot(
                        List.of(
                                new GridPoint(5, 5),
                                new GridPoint(6, 5)
                        ),
                        Direction.DOWN,
                        Direction.LEFT,
                        true
                );

        state.restore(snapshot);

        assertEquals(
                List.of(Direction.DOWN),
                state.getPendingDirections()
        );
    }
}