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
 *
 * <p>The buffer allows players to enter consecutive turns
 * before the next movement tick. Inputs are consumed in
 * first-in, first-out order to preserve the original
 * sequence of player commands.</p>
 *
 * <p>Each new direction is validated against the most
 * recently queued direction, or the current movement
 * direction if the buffer is empty.</p>
 *
 * <p>This class manages pending inputs only. It does not
 * move the snake or perform board collision detection.</p>
 *
 * @see InputState
 * @see DirectionValidator
 * @see Direction
 */
public final class DirectionInputBuffer {

    /** Maximum number of pending direction changes. */
    public static final int CAPACITY = 2;

    /** Pending movement directions stored in FIFO order. */
    private final Deque<Direction> pending =
            new ArrayDeque<>(CAPACITY);

    /**
     * Attempts to queue a new movement direction.
     *
     * <p>Duplicate directions, reverse directions
     * and inputs exceeding capacity are rejected.</p>
     *
     * <p>Rejected inputs leave the existing buffer unchanged.</p>
     *
     * @param currentDirection the currently executed direction
     * @param requestedDirection the new direction requested
     * @return {@code true} if the direction was successfully
     *         queued; otherwise {@code false}
     * @throws NullPointerException if the current direction is null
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
     *
     * <p>Only one direction is removed per invocation,
     * allowing subsequent directions to remain queued
     * for later movement ticks.</p>
     *
     * @return an optional containing the oldest direction,
     *         or an empty optional if the buffer is empty
     */
    public Optional<Direction> poll() {

        return Optional.ofNullable(
                pending.pollFirst()
        );
    }

    /**
     * Returns an immutable copy of pending inputs.
     *
     * <p>This also supports F11 save and load by
     * preserving the order of queued directions.
     * Subsequent buffer changes do not modify
     * the returned list.</p>
     *
     * @return an unmodifiable list of pending directions
     *         in FIFO order
     */
    public List<Direction> snapshot() {

        return List.copyOf(pending);
    }

    /**
     * Returns the number of pending movement directions.
     *
     * @return the current number of queued directions
     */
    public int size() {

        return pending.size();
    }

    /**
     * Determines whether there are any pending inputs.
     *
     * @return {@code true} if no directions are queued
     */
    public boolean isEmpty() {

        return pending.isEmpty();
    }

    /**
     * Removes all pending movement inputs.
     *
     * <p>This operation is used when queued movement
     * must be discarded, such as during a game reset
     * or Shield collision recovery.</p>
     */
    public void clear() {

        pending.clear();
    }
}