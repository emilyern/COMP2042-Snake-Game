package com.comp2042.model.save;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * F11 - Immutable snake body and movement state.
 *
 * F13 - Supports a second pending movement direction.
 * Body positions are stored in head-to-tail order.
 */
public record SnakeSnapshot(

        List<GridPoint> body,

        Direction direction,

        Direction lastDirection,

        boolean keyPressed,

        Direction secondPendingDirection) {

    /**
     * Preserves compatibility with existing F11 code.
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

    public GridPoint head() {

        return body.getFirst();
    }

    public GridPoint tail() {

        return body.getLast();
    }

    public int length() {

        return body.size();
    }
}