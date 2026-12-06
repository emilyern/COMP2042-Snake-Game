package com.comp2042.model;

/**
 * Represents an immutable coordinate on the game board.
 *
 * <p>Grid points identify the positions of snake segments,
 * coins and obstacles. Using an immutable record prevents
 * existing coordinates from being accidentally modified
 * during gameplay.</p>
 *
 * <p>The horizontal coordinate increases towards the right,
 * while the vertical coordinate increases downwards.</p>
 *
 * @param x the horizontal grid coordinate
 * @param y the vertical grid coordinate
 * @see Board
 * @see Direction
 * @see Snake
 */
public record GridPoint(int x, int y) {

    /**
     * Creates a new grid point translated by the specified
     * horizontal and vertical offsets.
     *
     * <p>The original grid point remains unchanged.
     * This method does not perform board boundary
     * or collision validation.</p>
     *
     * @param dx the horizontal displacement
     * @param dy the vertical displacement
     * @return a new grid point containing the translated coordinates
     */
    public GridPoint translate(int dx, int dy) {
        return new GridPoint(x + dx, y + dy);
    }
}