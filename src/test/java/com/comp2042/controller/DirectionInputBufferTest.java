package com.comp2042.controller;

import com.comp2042.model.Direction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DirectionInputBufferTest {

    private DirectionInputBuffer buffer;

    @BeforeEach
    void setUp() {

        buffer = new DirectionInputBuffer();
    }

    // Test 1 - Initial state

    @Test
    void shouldInitiallyBeEmpty() {

        assertTrue(buffer.isEmpty());

        assertEquals(0, buffer.size());

        assertTrue(buffer.snapshot().isEmpty());

        assertTrue(buffer.poll().isEmpty());
    }

    // Test 2 - Maximum capacity

    @Test
    void shouldHaveMaximumCapacityOfTwo() {

        assertEquals(
                2,
                DirectionInputBuffer.CAPACITY
        );
    }

    // Test 3 - Accept valid direction

    @Test
    void shouldAcceptValidDirection() {

        assertTrue(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.UP
                )
        );

        assertEquals(1, buffer.size());

        assertFalse(buffer.isEmpty());

        assertEquals(
                List.of(Direction.UP),
                buffer.snapshot()
        );
    }

    // Test 4 - Reject duplicate direction

    @Test
    void shouldRejectCurrentDirection() {

        assertFalse(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.RIGHT
                )
        );

        assertTrue(buffer.isEmpty());
    }

    // Test 5 - Reject reverse movement

    @Test
    void shouldRejectOppositeDirection() {

        for (Direction direction
                : Direction.values()) {

            assertFalse(
                    buffer.offer(
                            direction,
                            direction.opposite()
                    )
            );
        }

        assertTrue(buffer.isEmpty());
    }

    // Test 6 - Reject null direction

    @Test
    void shouldRejectNullRequestedDirection() {

        assertFalse(
                buffer.offer(
                        Direction.RIGHT,
                        null
                )
        );

        assertTrue(buffer.isEmpty());
    }

    // Test 7 - Invalid current direction

    @Test
    void shouldRejectNullCurrentDirection() {

        assertThrows(
                NullPointerException.class,
                () -> buffer.offer(
                        null,
                        Direction.UP
                )
        );
    }

    // Test 8 - Validate against queued direction

    @Test
    void shouldValidateAgainstLastBufferedDirection() {

        assertTrue(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.UP
                )
        );

        // LEFT is opposite to the current movement,
        // but valid after the queued UP movement.

        assertTrue(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.LEFT
                )
        );

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.LEFT
                ),
                buffer.snapshot()
        );
    }

    // Test 9 - Reject reversal of queued direction

    @Test
    void shouldRejectOppositeOfLastBufferedDirection() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        assertFalse(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.DOWN
                )
        );

        assertEquals(
                List.of(Direction.UP),
                buffer.snapshot()
        );
    }

    // Test 10 - Reject repeated buffered direction

    @Test
    void shouldRejectDuplicateBufferedDirection() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        assertFalse(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.UP
                )
        );

        assertEquals(1, buffer.size());
    }

    // Test 11 - FIFO execution

    @Test
    void shouldExecuteDirectionsInInsertionOrder() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        buffer.offer(
                Direction.RIGHT,
                Direction.LEFT
        );

        assertEquals(
                Direction.UP,
                buffer.poll().orElseThrow()
        );

        assertEquals(
                Direction.LEFT,
                buffer.poll().orElseThrow()
        );

        assertTrue(buffer.poll().isEmpty());
    }

    // Test 12 - Queue overflow

    @Test
    void shouldRejectAdditionalInputWhenFull() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        buffer.offer(
                Direction.RIGHT,
                Direction.LEFT
        );

        assertFalse(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.DOWN
                )
        );

        assertEquals(2, buffer.size());

        assertEquals(
                List.of(
                        Direction.UP,
                        Direction.LEFT
                ),
                buffer.snapshot()
        );
    }

    // Test 13 - Accept input after consuming an entry

    @Test
    void shouldAcceptNewInputAfterPolling() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        buffer.offer(
                Direction.RIGHT,
                Direction.LEFT
        );

        Direction currentDirection =
                buffer.poll().orElseThrow();

        assertEquals(
                Direction.UP,
                currentDirection
        );

        assertTrue(
                buffer.offer(
                        currentDirection,
                        Direction.DOWN
                )
        );

        assertEquals(
                List.of(
                        Direction.LEFT,
                        Direction.DOWN
                ),
                buffer.snapshot()
        );
    }

    // Test 14 - Empty buffer polling

    @Test
    void shouldReturnEmptyOptionalWhenNoInputExists() {

        assertTrue(buffer.poll().isEmpty());

        assertEquals(0, buffer.size());
    }

    // Test 15 - Clear pending inputs

    @Test
    void shouldClearAllPendingDirections() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        buffer.offer(
                Direction.RIGHT,
                Direction.LEFT
        );

        buffer.clear();

        assertTrue(buffer.isEmpty());

        assertEquals(0, buffer.size());

        assertTrue(buffer.poll().isEmpty());
    }

    // Test 16 - Reuse cleared buffer

    @Test
    void shouldAcceptNewDirectionAfterClearing() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        buffer.clear();

        assertTrue(
                buffer.offer(
                        Direction.RIGHT,
                        Direction.DOWN
                )
        );

        assertEquals(
                Direction.DOWN,
                buffer.poll().orElseThrow()
        );
    }

    // Test 17 - Snapshot immutability

    @Test
    void shouldReturnImmutableSnapshot() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        List<Direction> snapshot =
                buffer.snapshot();

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.add(Direction.LEFT)
        );

        assertEquals(1, buffer.size());
    }

    // Test 18 - Snapshot independence

    @Test
    void snapshotShouldNotChangeWhenBufferChanges() {

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        List<Direction> snapshot =
                buffer.snapshot();

        buffer.clear();

        assertEquals(
                List.of(Direction.UP),
                snapshot
        );

        assertTrue(buffer.isEmpty());
    }

    // Test 19 - Independent buffer instances

    @Test
    void separateBuffersShouldNotShareState() {

        DirectionInputBuffer secondBuffer =
                new DirectionInputBuffer();

        buffer.offer(
                Direction.RIGHT,
                Direction.UP
        );

        assertTrue(secondBuffer.isEmpty());

        assertEquals(1, buffer.size());
    }

    // Test 20 - All direction combinations

    @Test
    void shouldCorrectlyValidateEveryDirectionCombination() {

        for (Direction current
                : Direction.values()) {

            for (Direction requested
                    : Direction.values()) {

                buffer.clear();

                boolean expected =
                        requested != current
                                && requested != current.opposite();

                assertEquals(
                        expected,
                        buffer.offer(
                                current,
                                requested
                        ),
                        current + " -> " + requested
                );
            }
        }
    }
}