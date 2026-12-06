package com.comp2042.model;

/**
 * Represents the fixed dimensions and spatial boundaries
 * of the game board.
 *
 * <p>This class is responsible for determining whether
 * a coordinate is inside or outside the playable area
 * and calculating wrapped coordinates when border
 * wrapping is enabled.</p>
 *
 * <p>Separating board-related calculations from snake
 * movement supports the Single Responsibility Principle
 * and allows boundary behaviour to be tested independently.</p>
 *
 * @see GridPoint
 * @see Snake
 */
public final class Board {

    /** Width of the board measured in grid cells. */
    private final int width;

    /** Height of the board measured in grid cells. */
    private final int height;

    /**
     * Creates a board with the specified dimensions.
     *
     * @param width the number of horizontal grid cells
     * @param height the number of vertical grid cells
     * @throws IllegalArgumentException if either dimension
     *         is zero or negative
     */
    public Board(int width, int height) {

        if (width <= 0 || height <= 0) {

            throw new IllegalArgumentException(
                    "Board dimensions must be positive"
            );
        }

        this.width = width;

        this.height = height;
    }

    /**
     * Returns the width of the board.
     *
     * @return the number of horizontal grid cells
     */
    public int getWidth() {

        return width;
    }

    /**
     * Returns the height of the board.
     *
     * @return the number of vertical grid cells
     */
    public int getHeight() {

        return height;
    }

    /**
     * Determines whether the specified coordinate lies
     * within the playable board boundaries.
     *
     * <p>Valid coordinates range from zero, inclusive,
     * to the corresponding board dimension, exclusive.</p>
     *
     * @param position the grid point to validate
     * @return {@code true} if the point is inside the board;
     *         otherwise {@code false}
     */
    public boolean isInside(GridPoint position) {

        return position.x() >= 0
                && position.x() < width
                && position.y() >= 0
                && position.y() < height;
    }

    /**
     * Determines whether the specified coordinate lies
     * outside the playable board boundaries.
     *
     * @param position the grid point to validate
     * @return {@code true} if the point is outside the board;
     *         otherwise {@code false}
     */
    public boolean isOutside(GridPoint position) {

        return !isInside(position);
    }

    /**
     * Converts a coordinate into its corresponding wrapped
     * position within the board.
     *
     * <p>Floor-modulus arithmetic ensures that negative
     * coordinates and coordinates exceeding the board
     * dimensions are mapped into the valid playable area.</p>
     *
     * <p>This method calculates the wrapped position only.
     * The caller is responsible for determining whether
     * border wrapping is permitted.</p>
     *
     * @param position the grid point to wrap
     * @return a grid point within the board boundaries
     */
    public GridPoint wrap(GridPoint position) {

        return new GridPoint(
                Math.floorMod(
                        position.x(),
                        width
                ),
                Math.floorMod(
                        position.y(),
                        height
                )
        );
    }
}