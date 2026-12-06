package com.comp2042.model.save;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * F11 - Immutable snake body and movement state.
 *
 * <p>F13 - Supports a second pending movement direction.
 * Body positions are stored in head-to-tail order.</p>
 *
 * <p>The snapshot preserves both the snake's occupied
 * positions and its movement input state. This allows
 * buffered direction changes to be restored in their
 * original order after loading a saved game.</p>
 *
 * <p>The body collection is defensively copied to prevent
 * changes to the original snake from affecting the saved
 * snapshot.</p>
 *
 * @param body the occupied positions in head-to-tail order
 * @param direction the current or first pending direction
 * @param lastDirection the last movement direction
 * @param keyPressed whether a movement input is pending
 * @param secondPendingDirection the second buffered direction,
 *                               or null when none exists
 * @see GameSnapshot
 * @see Direction
 * @see com.comp2042.model.Snake
 */
public record SnakeSnapshot(

        List<GridPoint> body,

        Direction direction,

        Direction lastDirection,

        boolean keyPressed,

        Direction secondPendingDirection) {

    /**
     * Preserves compatibility with existing F11 code.
     *
     * <p>Creates a snake snapshot without a second
     * buffered movement direction.</p>
     *
     * @param body the snake positions in head-to-tail order
     * @param direction the current or first pending direction
     * @param lastDirection the last movement direction
     * @param keyPressed whether movement input is pending
     * @throws NullPointerException if required values are null
     * @throws IllegalArgumentException if the body is empty
     *         or contains duplicate positions
     */
    public SnakeSnapshot(
            List<GridPoint> body,
            Direction direction,
            Direction lastDirection,
            boolean keyPressed) {

        this(
                body,
                direction,
                lastDirection,
                keyPressed,
                null
        );
    }

    /**
     * Creates and validates the saved snake state.
     *
     * <p>The snake body must contain at least one position
     * and must not contain duplicate positions.</p>
     *
     * <p>When a second pending direction is supplied, a first
     * pending direction must also exist. Neither buffered
     * direction may repeat or reverse its preceding direction.</p>
     *
     * <p>The snapshot validates its local movement and body
     * constraints. Board boundaries and body continuity
     * are checked by other saved-state components.</p>
     *
     * @param body the saved snake positions
     * @param direction the current or first pending direction
     * @param lastDirection the last movement direction
     * @param keyPressed whether movement input is pending
     * @param secondPendingDirection the optional second pending direction
     * @throws NullPointerException if required values or body
     *         elements are null
     * @throws IllegalArgumentException if the body or second
     *         pending direction is invalid
     */
    public SnakeSnapshot {

        Objects.requireNonNull(
                body,
                "Snake body must not be null"
        );

        Objects.requireNonNull(
                direction,
                "Direction must not be null"
        );

        Objects.requireNonNull(
                lastDirection,
                "Last direction must not be null"
        );

        // F13 - Validate the second buffered direction.

        if (secondPendingDirection != null
                && (!keyPressed
                || direction == lastDirection
                || direction == lastDirection.opposite()
                || secondPendingDirection == direction
                || secondPendingDirection
                == direction.opposite())) {

            throw new IllegalArgumentException(
                    "Invalid second pending direction"
            );
        }

        body = List.copyOf(body);

        if (body.isEmpty()) {

            throw new IllegalArgumentException(
                    "Snake body must not be empty"
            );
        }

        if (new HashSet<>(body).size()
                != body.size()) {

            throw new IllegalArgumentException(
                    "Snake body contains duplicate positions"
            );
        }
    }

    /**
     * Returns the saved head position.
     *
     * @return the first position in the saved body
     */
    public GridPoint head() {

        return body.getFirst();
    }

    /**
     * Returns the saved tail position.
     *
     * @return the final position in the saved body
     */
    public GridPoint tail() {

        return body.getLast();
    }

    /**
     * Returns the total length of the saved snake.
     *
     * @return the number of occupied cells, including the head
     */
    public int length() {

        return body.size();
    }
}