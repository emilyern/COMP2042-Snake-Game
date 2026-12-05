
package com.comp2042.model.save;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * F11 - Immutable snake body and movement state.
 *
 * Body positions are stored in head-to-tail order.
 * Pending direction information is retained so saving
 * before the next movement tick does not lose input.
 */
public record SnakeSnapshot(

        List<GridPoint> body,

        Direction direction,

        Direction lastDirection,

        boolean keyPressed) {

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

        // Defensive copy prevents modification
        // through the original body collection.

        body = List.copyOf(body);

        if (body.isEmpty()) {

            throw new IllegalArgumentException(
                    "Snake body must not be empty"
            );
        }

        if (new HashSet<>(body).size() != body.size()) {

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
