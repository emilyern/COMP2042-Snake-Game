package com.comp2042.controller;

import com.comp2042.model.Direction;

/**
 * Provides validation for requested movement directions.
 *
 * <p>A movement request is rejected when it attempts
 * to reverse the snake's current direction. Null input
 * directions are also rejected.</p>
 *
 * <p>This class performs direction validation only.
 * Collision detection and buffered input management
 * are handled by other components.</p>
 *
 * @see Direction
 * @see DirectionInputBuffer
 * @see InputState
 */
public final class DirectionValidator {

    /**
     * Prevents instantiation of this utility class.
     */
    private DirectionValidator() {
    }

    /**
     * Determines whether a requested movement direction
     * is permitted relative to the current direction.
     *
     * <p>Repeated directions are permitted by this method.
     * Additional restrictions, such as rejecting duplicate
     * buffered directions, are applied by
     * {@link DirectionInputBuffer}.</p>
     *
     * @param currentDirection the current movement direction
     * @param inputDirection the requested movement direction
     * @return {@code true} if the requested direction is
     *         non-null and does not reverse the current direction
     */
    public static boolean isValid(Direction currentDirection,
                                  Direction inputDirection) {

        if (inputDirection == null) {
            return false;
        }

        return currentDirection != inputDirection.opposite();
    }
}