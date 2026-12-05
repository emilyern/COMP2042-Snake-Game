package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;
import com.comp2042.model.save.SnakeSnapshot;

import java.util.List;
import java.util.Objects;

/**
 * Manages movement direction and pending keyboard input.
 *
 * F13 - Supports two buffered direction changes,
 * executed in FIFO order.
 */
public class InputState {

    private Direction direction = Direction.LEFT;

    private Direction lastDirection = Direction.LEFT;

    private final DirectionInputBuffer buffer =
            new DirectionInputBuffer();

    /**
     * Returns the direction to execute on the next tick.
     */
    public Direction getDirection() {

        List<Direction> pending = buffer.snapshot();

        return pending.isEmpty()
                ? direction
                : pending.getFirst();
    }

    /**
     * Returns the direction before the pending turn.
     */
    public Direction getLastDirection() {

        return buffer.isEmpty()
                ? lastDirection
                : direction;
    }

    public boolean isKeyPressed() {

        return !buffer.isEmpty();
    }

    public List<Direction> getPendingDirections() {

        return buffer.snapshot();
    }

    /**
     * Queues a valid direction without moving the snake.
     */
    public boolean tryChangeDirection(
            Direction inputDirection) {

        return buffer.offer(
                direction,
                inputDirection
        );
    }

    /**
     * Completes the current movement tick.
     *
     * Only one queued direction is consumed.
     * Remaining directions are retained for later ticks.
     */
    public void clearKeyPressed() {

        buffer.poll().ifPresent(nextDirection -> {

            lastDirection = direction;

            direction = nextDirection;
        });
    }

    /**
     * F06/F13 - Reject buffered turns after
     * shield protection absorbs a collision.
     *
     * The actual movement direction is preserved.
     */
    public void rejectPendingDirection() {

        buffer.clear();

        lastDirection = direction;
    }

    /**
     * F11/F13 - Capture both pending movement directions.
     */
    public SnakeSnapshot snapshot(List<GridPoint> body) {

        List<Direction> pending = buffer.snapshot();

        Direction secondDirection =
                pending.size() == 2
                        ? pending.get(1)
                        : null;

        return new SnakeSnapshot(
                body,
                getDirection(),
                getLastDirection(),
                isKeyPressed(),
                secondDirection
        );
    }

    /**
     * Restores movement direction and queued inputs.
     */
    public void restore(SnakeSnapshot snapshot) {

        Objects.requireNonNull(
                snapshot,
                "Snake snapshot must not be null"
        );

        Direction restoredDirection =
                snapshot.keyPressed()
                        ? snapshot.lastDirection()
                        : snapshot.direction();

        if (snapshot.keyPressed()
                && !DirectionValidator.isValid(
                restoredDirection,
                snapshot.direction()
        )) {

            throw new IllegalArgumentException(
                    "Invalid pending movement direction"
            );
        }

        buffer.clear();

        direction = restoredDirection;

        lastDirection = snapshot.lastDirection();

        if (snapshot.keyPressed()
                && snapshot.direction() != direction) {

            buffer.offer(
                    direction,
                    snapshot.direction()
            );
        }

        if (snapshot.secondPendingDirection() != null) {

            buffer.offer(
                    direction,
                    snapshot.secondPendingDirection()
            );
        }
    }

    /**
     * Resets movement and clears all buffered inputs.
     */
    public void reset() {

        buffer.clear();

        direction = Direction.LEFT;

        lastDirection = Direction.LEFT;
    }
}