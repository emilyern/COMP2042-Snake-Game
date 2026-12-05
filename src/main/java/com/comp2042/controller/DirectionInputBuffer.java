package com.comp2042.controller;

import com.comp2042.model.Direction;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * F13 - Stores at most two upcoming direction
 * changes in FIFO order.
 */
public final class DirectionInputBuffer {

    public static final int CAPACITY = 2;

    private final Deque<Direction> pending =
            new ArrayDeque<>(CAPACITY);

    /**
     * Attempts to queue a new movement direction.
     *
     * Duplicate directions, reverse directions
     * and inputs exceeding capacity are rejected.
     */
    public boolean offer(
            Direction currentDirection,
            Direction requestedDirection) {

        Objects.requireNonNull(
                currentDirection,
                "Current direction must not be null"
        );

        if (requestedDirection == null
                || pending.size() >= CAPACITY) {

            return false;
        }

        Direction reference = pending.isEmpty()
                ? currentDirection
                : pending.getLast();

        if (requestedDirection == reference
                || !DirectionValidator.isValid(
                reference,
                requestedDirection
        )) {

            return false;
        }

        pending.addLast(requestedDirection);

        return true;
    }

    /**
     * Removes and returns the oldest pending input.
     */
    public Optional<Direction> poll() {

        return Optional.ofNullable(
                pending.pollFirst()
        );
    }

    /**
     * Returns an immutable copy of pending inputs.
     * This will also support F11 save and load.
     */
    public List<Direction> snapshot() {

        return List.copyOf(pending);
    }

    public int size() {

        return pending.size();
    }

    public boolean isEmpty() {

        return pending.isEmpty();
    }

    /**
     * Removes all pending movement inputs.
     */
    public void clear() {

        pending.clear();
    }
}