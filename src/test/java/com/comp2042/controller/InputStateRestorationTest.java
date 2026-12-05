package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;
import com.comp2042.model.save.SnakeSnapshot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InputStateRestorationTest {

    private InputState inputState;

    @BeforeEach
    void setUp() {

        inputState = new InputState();
    }

    private List<GridPoint> body() {

        return List.of(
                new GridPoint(5, 5),
                new GridPoint(6, 5)
        );
    }

    private SnakeSnapshot pendingTurn() {

        return new SnakeSnapshot(
                body(),
                Direction.UP,
                Direction.LEFT,
                true
        );
    }

    // =====================================================
    // Test 1 - Initial movement snapshot
    // =====================================================

    @Test
    void shouldCaptureInitialMovementState() {

        SnakeSnapshot snapshot =
                inputState.snapshot(body());

        assertEquals(
                Direction.LEFT,
                snapshot.direction()
        );

        assertEquals(
                Direction.LEFT,
                snapshot.lastDirection()
        );

        assertFalse(snapshot.keyPressed());

        assertEquals(
                body(),
                snapshot.body()
        );
    }

    // =====================================================
    // Test 2 - Pending input capture
    // =====================================================

    @Test
    void shouldCapturePendingDirectionChange() {

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.UP
                )
        );

        SnakeSnapshot snapshot =
                inputState.snapshot(body());

        assertEquals(
                Direction.UP,
                snapshot.direction()
        );

        assertEquals(
                Direction.LEFT,
                snapshot.lastDirection()
        );

        assertTrue(snapshot.keyPressed());
    }

    // =====================================================
    // Test 3 - Restore direction and input lock
    // =====================================================

    @Test
    void shouldRestorePendingMovementInput() {

        inputState.restore(
                pendingTurn()
        );

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );

        assertEquals(
                Direction.LEFT,
                inputState.getLastDirection()
        );

        assertTrue(inputState.isKeyPressed());

        // Another turn must not be accepted
        // before the current movement tick completes.

        assertFalse(
                inputState.tryChangeDirection(
                        Direction.RIGHT
                )
        );

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );
    }

    // =====================================================
    // Test 4 - Clear restored input lock
    // =====================================================

    @Test
    void shouldAcceptNewDirectionAfterClearingRestoredLock() {

        inputState.restore(
                pendingTurn()
        );

        inputState.clearKeyPressed();

        assertFalse(inputState.isKeyPressed());

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.RIGHT
                )
        );

        assertEquals(
                Direction.RIGHT,
                inputState.getDirection()
        );

        assertEquals(
                Direction.UP,
                inputState.getLastDirection()
        );
    }

    // =====================================================
    // Test 5 - Shield recovery
    // =====================================================

    @Test
    void shieldRecoveryShouldRejectRestoredPendingDirection() {

        inputState.restore(
                pendingTurn()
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

        assertFalse(inputState.isKeyPressed());
    }

    // =====================================================
    // Test 6 - Restore unlocked input
    // =====================================================

    @Test
    void shouldRestoreMovementWithoutPendingInput() {

        SnakeSnapshot snapshot =
                new SnakeSnapshot(
                        body(),
                        Direction.UP,
                        Direction.LEFT,
                        false
                );

        inputState.restore(snapshot);

        assertFalse(inputState.isKeyPressed());

        assertEquals(
                Direction.UP,
                inputState.getDirection()
        );

        assertTrue(
                inputState.tryChangeDirection(
                        Direction.RIGHT
                )
        );
    }

    // =====================================================
    // Test 7 - Reject impossible reversal
    // =====================================================

    @Test
    void shouldRejectInvalidSavedDirectionReversal() {

        SnakeSnapshot invalid =
                new SnakeSnapshot(
                        body(),
                        Direction.RIGHT,
                        Direction.LEFT,
                        true
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> inputState.restore(invalid)
        );

        assertEquals(
                Direction.LEFT,
                inputState.getDirection()
        );

        assertEquals(
                Direction.LEFT,
                inputState.getLastDirection()
        );

        assertFalse(inputState.isKeyPressed());
    }

    // =====================================================
    // Test 8 - Restart after restoration
    // =====================================================

    @Test
    void resetShouldClearRestoredMovementState() {

        inputState.restore(
                pendingTurn()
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

        assertFalse(inputState.isKeyPressed());
    }

    // =====================================================
    // Test 9 - Defensive snapshot copy
    // =====================================================

    @Test
    void capturedSnakeBodyShouldRemainIndependent() {

        List<GridPoint> mutableBody =
                new ArrayList<>(body());

        SnakeSnapshot snapshot =
                inputState.snapshot(mutableBody);

        mutableBody.clear();

        assertEquals(
                2,
                snapshot.body().size()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.body().clear()
        );
    }

    // =====================================================
    // Test 10 - Null validation
    // =====================================================

    @Test
    void shouldRejectNullSnapshotAndBody() {

        assertThrows(
                NullPointerException.class,
                () -> inputState.restore(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> inputState.snapshot(null)
        );
    }
}