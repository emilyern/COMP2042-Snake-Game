package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;
import com.comp2042.model.save.SnakeSnapshot;

import java.util.List;
import java.util.Objects;

/**
 * Manages movement direction and pending keyboard input.
 *
 * <p>F13 - Supports two buffered direction changes,
 * executed in FIFO order.</p>
 *
 * <p>This class distinguishes the actual movement direction
 * from pending directions that have not yet been executed.
 * A queued direction is committed only when the corresponding
 * movement tick is completed.</p>
 *
 * <p>The movement state can be captured and restored using
 * {@link SnakeSnapshot}, preserving pending direction changes
 * when saving and loading gameplay.</p>
 *
 * @see DirectionInputBuffer
 * @see DirectionValidator
 * @see InputHandler
 * @see SnakeSnapshot
 */
public class InputState {

    /** Current committed movement direction of the snake. */
    private Direction direction = Direction.LEFT;

    /** Previously committed movement direction. */
    private Direction lastDirection = Direction.LEFT;

    /** Buffer containing upcoming movement direction changes. */
    private final DirectionInputBuffer buffer =
            new DirectionInputBuffer();

    /**
     * Returns the direction to execute on the next tick.
     *
     * <p>When pending directions exist, the oldest queued
     * direction is returned. Otherwise, the current committed
     * movement direction is returned.</p>
     *
     * <p>This query does not remove an input from the buffer.</p>
     *
     * @return the direction for the next movement tick
     */
    public Direction getDirection() {

        List<Direction> pending = buffer.snapshot();

        return pending.isEmpty()
                ? direction
                : pending.getFirst();
    }

    /**
     * Returns the direction before the pending turn.
     *
     * <p>When a turn is pending, this method returns the
     * current committed direction. When no turn is pending,
     * it returns the previously committed direction.</p>
     *
     * @return the direction preceding the pending or
     *         most recently committed turn
     */
    public Direction getLastDirection() {

        return buffer.isEmpty()
                ? lastDirection
                : direction;
    }

    /**
     * Determines whether a movement direction is pending.
     *
     * <p>Preserves the existing key-pressed interface while
     * representing pending input through a direction buffer.</p>
     *
     * @return {@code true} if at least one direction is queued
     */
    public boolean isKeyPressed() {

        return !buffer.isEmpty();
    }

    /**
     * Returns an immutable snapshot of pending movement inputs.
     *
     * @return an unmodifiable list of pending directions
     *         in their original input order
     */
    public List<Direction> getPendingDirections() {

        return buffer.snapshot();
    }

    /**
     * Queues a valid direction without moving the snake.
     *
     * <p>Validation and capacity restrictions are delegated
     * to {@link DirectionInputBuffer}. The committed movement
     * direction remains unchanged until the input is consumed.</p>
     *
     * @param inputDirection the requested movement direction
     * @return {@code true} if the input was successfully queued;
     *         otherwise {@code false}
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
     * <p>Only one queued direction is consumed.
     * Remaining directions are retained for later ticks.</p>
     *
     * <p>If an input is available, the previous committed
     * direction is recorded and the queued direction becomes
     * the new committed direction. If the buffer is empty,
     * the movement state remains unchanged.</p>
     */
    public void clearKeyPressed() {

        buffer.poll().ifPresent(nextDirection -> {

            lastDirection = direction;

            direction = nextDirection;
        });
    }

    /**
     * F06/F13 - Rejects buffered turns after
     * Shield protection absorbs a collision.
     *
     * <p>The actual movement direction is preserved.
     * All pending inputs are removed to prevent the
     * rejected turn or subsequent queued turns from
     * being executed during later movement ticks.</p>
     *
     * <p>The previous-direction value is synchronised
     * with the current committed direction.</p>
     */
    public void rejectPendingDirection() {

        buffer.clear();

        lastDirection = direction;
    }

    /**
     * F11/F13 - Captures both pending movement directions.
     *
     * <p>Combines the supplied snake body with the current
     * movement state to create an immutable snapshot.
     * A missing second pending direction is represented
     * by a null value.</p>
     *
     * <p>The input buffer and committed movement direction
     * are not modified by this operation.</p>
     *
     * @param body the snake positions in head-to-tail order
     * @return a snapshot containing the body and movement state
     * @throws NullPointerException if the body or a required
     *         body element is null
     * @throws IllegalArgumentException if the supplied data
     *         fails validation by {@link SnakeSnapshot}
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
     *
     * <p>The committed direction is determined from the
     * snapshot's pending-input state. If a turn is pending,
     * the saved last direction represents the committed
     * direction before that turn.</p>
     *
     * <p>The first pending direction is validated before
     * the current movement state is modified. Existing
     * buffered inputs are then cleared and saved directions
     * are offered to the buffer in their original order.</p>
     *
     * <p>A pending direction identical to the restored
     * committed direction is not added to the buffer.</p>
     *
     * @param snapshot the saved snake movement state
     * @throws NullPointerException if the snapshot is null
     * @throws IllegalArgumentException if the first pending
     *         direction reverses the restored direction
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
     *
     * <p>Both the current and previous movement directions
     * are restored to {@link Direction#LEFT}, matching
     * the initial orientation of the snake.</p>
     */
    public void reset() {

        buffer.clear();

        direction = Direction.LEFT;

        lastDirection = Direction.LEFT;
    }
}