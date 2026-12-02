
package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

import java.util.Arrays;

public class TurnTracker {

    private final int[][] turns;

    private TurnTracker(int width, int height) {

        if (width <= 0 || height <= 0) {

            throw new IllegalArgumentException(
                    "Board dimensions must be positive"
            );
        }

        turns = new int[width][height];
    }

    public static TurnTracker forBoard(
            int width,
            int height) {

        // B17 - Use actual game-board dimensions.
        return new TurnTracker(width, height);
    }

    public int getWidth() {

        return turns.length;
    }

    public int getHeight() {

        return turns[0].length;
    }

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

    public int getTurn(GridPoint position) {

        validatePosition(position);

        return turns[position.x()][position.y()];
    }

    public void clearTurn(GridPoint position) {

        validatePosition(position);

        turns[position.x()][position.y()] = 0;
    }

    public void reset() {

        // B17 - Clear all stored turn information.
        for (int[] column : turns) {

            Arrays.fill(column, 0);
        }
    }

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
