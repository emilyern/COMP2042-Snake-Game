
package com.comp2042.view;

import com.comp2042.controller.MainMenuController;
import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

public class TurnTracker {

    private final int[][] turns;

    private TurnTracker(int width, int height) {

        turns = new int[width][height];
    }

    public static TurnTracker forBoard(
            int width,
            int height) {

        // B17 - Retain original fixed dimensions
        // during the preparation stage.
        return new TurnTracker(
                MainMenuController.getxValue(),
                MainMenuController.getyValue()
        );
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

        return turns[position.x()][position.y()];
    }

    public void clearTurn(GridPoint position) {

        turns[position.x()][position.y()] = 0;
    }

    public void reset() {

        // B17 - Original missing reset behaviour
        // intentionally retained for RED testing.
    }
}
