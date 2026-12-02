
package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TurnTrackerTest {

    private final GridPoint position = new GridPoint(5, 5);

    private final TurnTracker tracker =
            TurnTracker.forBoard(20, 20);

    // B17 - Board dimensions

    @Test
    void shouldSupportDefaultBoardDimensions() {

        assertEquals(20, tracker.getWidth());
        assertEquals(20, tracker.getHeight());
    }

    @Test
    void shouldUseActualRectangularBoardDimensions() {

        TurnTracker rectangular =
                TurnTracker.forBoard(30, 15);

        assertEquals(30, rectangular.getWidth());
        assertEquals(15, rectangular.getHeight());
    }

    @Test
    void shouldSupportSmallerBoardDimensions() {

        TurnTracker smaller =
                TurnTracker.forBoard(10, 10);

        assertEquals(10, smaller.getWidth());
        assertEquals(10, smaller.getHeight());
    }

    @Test
    void shouldSupportLargerBoardDimensions() {

        TurnTracker larger =
                TurnTracker.forBoard(40, 35);

        assertEquals(40, larger.getWidth());
        assertEquals(35, larger.getHeight());
    }

    @Test
    void shouldInitiallyContainNoTurns() {

        for (int x = 0; x < 20; x++) {

            for (int y = 0; y < 20; y++) {

                assertEquals(
                        0,
                        tracker.getTurn(new GridPoint(x, y))
                );
            }
        }
    }

    // B17 - Direction mapping

    @Test
    void shouldRecordRightToUpTurn() {

        tracker.recordTurn(
                position, Direction.RIGHT, Direction.UP
        );

        assertEquals(1, tracker.getTurn(position));
    }

    @Test
    void shouldRecordDownToLeftTurn() {

        tracker.recordTurn(
                position, Direction.DOWN, Direction.LEFT
        );

        assertEquals(1, tracker.getTurn(position));
    }

    @Test
    void shouldRecordLeftToUpTurn() {

        tracker.recordTurn(
                position, Direction.LEFT, Direction.UP
        );

        assertEquals(2, tracker.getTurn(position));
    }

    @Test
    void shouldRecordDownToRightTurn() {

        tracker.recordTurn(
                position, Direction.DOWN, Direction.RIGHT
        );

        assertEquals(2, tracker.getTurn(position));
    }

    @Test
    void shouldRecordLeftToDownTurn() {

        tracker.recordTurn(
                position, Direction.LEFT, Direction.DOWN
        );

        assertEquals(3, tracker.getTurn(position));
    }

    @Test
    void shouldRecordUpToRightTurn() {

        tracker.recordTurn(
                position, Direction.UP, Direction.RIGHT
        );

        assertEquals(3, tracker.getTurn(position));
    }

    @Test
    void shouldRecordUpToLeftTurn() {

        tracker.recordTurn(
                position, Direction.UP, Direction.LEFT
        );

        assertEquals(4, tracker.getTurn(position));
    }

    @Test
    void shouldRecordRightToDownTurn() {

        tracker.recordTurn(
                position, Direction.RIGHT, Direction.DOWN
        );

        assertEquals(4, tracker.getTurn(position));
    }

    @Test
    void shouldNotRecordCornerForStraightMovement() {

        tracker.recordTurn(
                position, Direction.LEFT, Direction.LEFT
        );

        assertEquals(0, tracker.getTurn(position));
    }

    @Test
    void shouldNotRecordCornerForOppositeDirections() {

        tracker.recordTurn(
                position, Direction.LEFT, Direction.RIGHT
        );

        assertEquals(0, tracker.getTurn(position));
    }

    // B17 - Turn information management

    @Test
    void shouldOverwriteExistingTurn() {

        tracker.recordTurn(
                position, Direction.RIGHT, Direction.UP
        );

        tracker.recordTurn(
                position, Direction.LEFT, Direction.DOWN
        );

        assertEquals(3, tracker.getTurn(position));
    }

    @Test
    void shouldClearIndividualTurn() {

        tracker.recordTurn(
                position, Direction.LEFT, Direction.UP
        );

        tracker.clearTurn(position);

        assertEquals(0, tracker.getTurn(position));
    }

    @Test
    void shouldNotClearOtherPositions() {

        GridPoint other = new GridPoint(6, 6);

        tracker.recordTurn(
                position, Direction.LEFT, Direction.UP
        );

        tracker.recordTurn(
                other, Direction.RIGHT, Direction.DOWN
        );

        tracker.clearTurn(position);

        assertEquals(0, tracker.getTurn(position));
        assertEquals(4, tracker.getTurn(other));
    }

    @Test
    void shouldClearAllTurnInformationOnReset() {

        GridPoint other = new GridPoint(8, 8);

        tracker.recordTurn(
                position, Direction.LEFT, Direction.UP
        );

        tracker.recordTurn(
                other, Direction.RIGHT, Direction.DOWN
        );

        tracker.reset();

        assertEquals(0, tracker.getTurn(position));
        assertEquals(0, tracker.getTurn(other));
    }

    @Test
    void shouldSupportRepeatedResets() {

        tracker.recordTurn(
                position, Direction.LEFT, Direction.UP
        );

        tracker.reset();

        tracker.recordTurn(
                position, Direction.RIGHT, Direction.DOWN
        );

        tracker.reset();

        assertEquals(0, tracker.getTurn(position));
    }

    @Test
    void shouldRecordNewTurnsAfterReset() {

        GridPoint other = new GridPoint(8, 8);

        tracker.recordTurn(
                position, Direction.LEFT, Direction.UP
        );

        tracker.reset();

        tracker.recordTurn(
                other, Direction.RIGHT, Direction.DOWN
        );

        assertEquals(0, tracker.getTurn(position));
        assertEquals(4, tracker.getTurn(other));
    }

    // B17 - Boundary and coordinate validation

    @Test
    void shouldSupportOriginCoordinate() {

        GridPoint origin = new GridPoint(0, 0);

        tracker.recordTurn(
                origin, Direction.LEFT, Direction.UP
        );

        assertEquals(2, tracker.getTurn(origin));
    }

    @Test
    void shouldSupportLastCoordinateOfDefaultBoard() {

        GridPoint boundary = new GridPoint(19, 19);

        tracker.recordTurn(
                boundary, Direction.RIGHT, Direction.DOWN
        );

        assertEquals(4, tracker.getTurn(boundary));
    }

    @Test
    void shouldSupportBoundaryOfLargerBoard() {

        TurnTracker larger =
                TurnTracker.forBoard(40, 35);

        GridPoint boundary = new GridPoint(39, 34);

        assertDoesNotThrow(() -> larger.recordTurn(
                boundary, Direction.RIGHT, Direction.DOWN
        ));

        assertEquals(4, larger.getTurn(boundary));
    }

    @Test
    void shouldRejectNegativeXCoordinate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tracker.getTurn(new GridPoint(-1, 5))
        );
    }

    @Test
    void shouldRejectNegativeYCoordinate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tracker.getTurn(new GridPoint(5, -1))
        );
    }

    @Test
    void shouldRejectCoordinateOutsideBoardWidth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tracker.recordTurn(
                        new GridPoint(20, 5),
                        Direction.LEFT,
                        Direction.UP
                )
        );
    }

    @Test
    void shouldRejectCoordinateOutsideBoardHeight() {

        assertThrows(
                IllegalArgumentException.class,
                () -> tracker.clearTurn(new GridPoint(5, 20))
        );
    }

    @Test
    void shouldMaintainIndependentTurnTrackers() {

        TurnTracker other =
                TurnTracker.forBoard(20, 20);

        tracker.recordTurn(
                position, Direction.LEFT, Direction.UP
        );

        assertEquals(2, tracker.getTurn(position));
        assertEquals(0, other.getTurn(position));
    }
}
