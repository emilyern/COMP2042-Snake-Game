package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

import java.util.Arrays;

/**
 * Maintains graphical turn information for the gameplay board.
 *
 * <p>Each board position stores a turn code identifying
 * the orientation of a corner sprite. A code of zero
 * indicates that no turn is recorded at that position.</p>
 *
 * <p>Turn information is used for rendering rather than
 * movement validation or collision detection.</p>
 *
 * <p>B17 - The tracker uses the actual board dimensions
 * and validates coordinates before accessing its storage.</p>
 *
 * @see BoardRenderer
 * @see SpriteType
 * @see GridPoint
 */
public class TurnTracker {

    /** Turn codes indexed by horizontal and vertical coordinates. */
    private final int[][] turns;

    /**
     * Creates a turn tracker for the specified board dimensions.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @throws IllegalArgumentException if either dimension
     *         is zero or negative
     */
    private TurnTracker(int width, int height) {

        if (width <= 0 || height <= 0) {

            throw new IllegalArgumentException(
                    "Board dimensions must be positive"
            );
        }

        turns = new int[width][height];
    }

    /**
     * Creates an empty tracker matching the gameplay board.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @return a newly initialised turn tracker
     * @throws IllegalArgumentException if either dimension
     *         is zero or negative
     */
    public static TurnTracker forBoard(
            int width,
            int height) {

        // B17 - Use actual game-board dimensions.
        return new TurnTracker(width, height);
    }

    /**
     * Returns the width of the tracked board.
     *
     * @return the number of horizontal grid cells
     */
    public int getWidth() {

        return turns.length;
    }

    /**
     * Returns the height of the tracked board.
     *
     * @return the number of vertical grid cells
     */
    public int getHeight() {

        return turns[0].length;
    }

    /**
     * Records a graphical turn at the specified position.
     *
     * <p>Perpendicular direction changes are mapped to
     * turn codes from one to four. Other direction
     * combinations are assigned a code of zero.</p>
     *
     * <p>Any previously recorded turn at the position
     * is replaced by the calculated code.</p>
     *
     * @param position the board position where the turn occurs
     * @param previous the direction before the turn
     * @param current the direction after the turn
     * @throws IllegalArgumentException if the position is null
     *         or outside the tracked board
     */
    public void recordTurn(
            GridPoint position,
            Direction previous,
            Direction current) {

        validatePosition(position);

        int turnCode;

        if ((previous == Direction.LEFT
                && current == Direction.UP)
                || (previous == Direction.DOWN
                && current == Direction.RIGHT)) {

            turnCode = 2;

        } else if ((previous == Direction.LEFT
                && current == Direction.DOWN)
                || (previous == Direction.UP
                && current == Direction.RIGHT)) {

            turnCode = 3;

        } else if ((previous == Direction.RIGHT
                && current == Direction.UP)
                || (previous == Direction.DOWN
                && current == Direction.LEFT)) {

            turnCode = 1;

        } else if ((previous == Direction.UP
                && current == Direction.LEFT)
                || (previous == Direction.RIGHT
                && current == Direction.DOWN)) {

            turnCode = 4;

        } else {

            turnCode = 0;
        }

        turns[position.x()][position.y()] = turnCode;
    }

    /**
     * Retrieves the graphical turn code at a board position.
     *
     * @param position the board position to inspect
     * @return the stored turn code, or zero if no turn is recorded
     * @throws IllegalArgumentException if the position is null
     *         or outside the tracked board
     */
    public int getTurn(GridPoint position) {

        validatePosition(position);

        return turns[position.x()][position.y()];
    }

    /**
     * Removes the recorded turn at a board position.
     *
     * @param position the position whose turn should be cleared
     * @throws IllegalArgumentException if the position is null
     *         or outside the tracked board
     */
    public void clearTurn(GridPoint position) {

        validatePosition(position);

        turns[position.x()][position.y()] = 0;
    }

    /**
     * Clears all recorded turns while preserving board dimensions.
     */
    public void reset() {

        // B17 - Clear all stored turn information.
        for (int[] column : turns) {

            Arrays.fill(column, 0);
        }
    }

    /**
     * Validates a position against the tracked board dimensions.
     *
     * @param position the position to validate
     * @throws IllegalArgumentException if the position is null
     *         or outside the tracked board
     */
    private void validatePosition(GridPoint position) {

        // B17 - Reject invalid board coordinates.
        if (position == null
                || position.x() < 0
                || position.x() >= getWidth()
                || position.y() < 0
                || position.y() >= getHeight()) {

            throw new IllegalArgumentException(
                    "Invalid turn position: " + position
            );
        }
    }
}