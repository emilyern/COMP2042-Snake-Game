package com.comp2042.model;

/**
 * Defines the four cardinal movement directions available
 * to the snake.
 *
 * <p>Each direction contains a horizontal displacement,
 * a vertical displacement and a graphical rotation angle.
 * This centralises direction-related information and avoids
 * the use of character codes and duplicated movement
 * calculations throughout the application.</p>
 *
 * @see GridPoint
 * @see Snake
 */
public enum Direction {

    /** Moves the snake one grid cell upwards. */
    UP(0, -1, 0),

    /** Moves the snake one grid cell downwards. */
    DOWN(0, 1, 180),

    /** Moves the snake one grid cell to the left. */
    LEFT(-1, 0, 270),

    /** Moves the snake one grid cell to the right. */
    RIGHT(1, 0, 90);

    /** Horizontal movement offset in grid cells. */
    private final int dx;

    /** Vertical movement offset in grid cells. */
    private final int dy;

    /** Rotation angle used when rendering the snake. */
    private final int rotation;

    /**
     * Creates a direction with its movement offsets
     * and graphical rotation angle.
     *
     * @param dx the horizontal movement offset
     * @param dy the vertical movement offset
     * @param rotation the graphical rotation angle in degrees
     */
    Direction(int dx, int dy, int rotation) {
        this.dx = dx;
        this.dy = dy;
        this.rotation = rotation;
    }

    /**
     * Returns the horizontal movement offset.
     *
     * @return the horizontal displacement in grid cells
     */
    public int getDx() {
        return dx;
    }

    /**
     * Returns the vertical movement offset.
     *
     * @return the vertical displacement in grid cells
     */
    public int getDy() {
        return dy;
    }

    /**
     * Returns the graphical rotation angle associated
     * with this direction.
     *
     * @return the rotation angle in degrees
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * Returns the direction opposite to this direction.
     *
     * <p>This operation supports movement validation
     * by allowing the controller to identify invalid
     * reverse-direction inputs.</p>
     *
     * @return the opposite movement direction
     */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}