
package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private final Board board = new Board(6, 5);

    @Test
    void shouldPreserveBoardDimensions() {

        assertEquals(6, board.getWidth());

        assertEquals(5, board.getHeight());
    }

    @Test
    void shouldRejectZeroWidth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(0, 5)
        );
    }

    @Test
    void shouldRejectZeroHeight() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 0)
        );
    }

    @Test
    void shouldRejectNegativeDimensions() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(-1, 5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, -1)
        );
    }

    @Test
    void shouldRecognisePositionInsideBoard() {

        assertTrue(
                board.isInside(
                        new GridPoint(2, 3)
                )
        );
    }

    @Test
    void shouldRecogniseAllBoardCorners() {

        assertTrue(
                board.isInside(new GridPoint(0, 0))
        );

        assertTrue(
                board.isInside(new GridPoint(5, 0))
        );

        assertTrue(
                board.isInside(new GridPoint(0, 4))
        );

        assertTrue(
                board.isInside(new GridPoint(5, 4))
        );
    }

    @Test
    void shouldDetectNegativeCoordinates() {

        assertTrue(
                board.isOutside(new GridPoint(-1, 2))
        );

        assertTrue(
                board.isOutside(new GridPoint(2, -1))
        );
    }

    @Test
    void shouldDetectCoordinatesBeyondBoardLimits() {

        assertTrue(
                board.isOutside(new GridPoint(6, 2))
        );

        assertTrue(
                board.isOutside(new GridPoint(2, 5))
        );
    }

    @Test
    void shouldWrapAcrossLeftBoundary() {

        assertEquals(
                new GridPoint(5, 2),
                board.wrap(new GridPoint(-1, 2))
        );
    }

    @Test
    void shouldWrapAcrossRightBoundary() {

        assertEquals(
                new GridPoint(0, 2),
                board.wrap(new GridPoint(6, 2))
        );
    }

    @Test
    void shouldWrapAcrossTopBoundary() {

        assertEquals(
                new GridPoint(2, 4),
                board.wrap(new GridPoint(2, -1))
        );
    }

    @Test
    void shouldWrapAcrossBottomBoundary() {

        assertEquals(
                new GridPoint(2, 0),
                board.wrap(new GridPoint(2, 5))
        );
    }

    @Test
    void shouldPreservePositionAlreadyInsideBoard() {

        GridPoint position = new GridPoint(3, 2);

        assertEquals(
                position,
                board.wrap(position)
        );
    }

    @Test
    void shouldWrapBothCoordinates() {

        assertEquals(
                new GridPoint(5, 4),
                board.wrap(new GridPoint(-1, -1))
        );
    }

    @Test
    void shouldWrapCoordinatesAcrossMultipleBoardLengths() {

        assertEquals(
                new GridPoint(1, 2),
                board.wrap(new GridPoint(13, 12))
        );

        assertEquals(
                new GridPoint(5, 4),
                board.wrap(new GridPoint(-7, -6))
        );
    }

    @Test
    void shouldKeepInsideAndOutsideChecksConsistent() {

        GridPoint inside = new GridPoint(3, 2);

        GridPoint outside = new GridPoint(6, 5);

        assertTrue(board.isInside(inside));

        assertFalse(board.isOutside(inside));

        assertFalse(board.isInside(outside));

        assertTrue(board.isOutside(outside));
    }
}
