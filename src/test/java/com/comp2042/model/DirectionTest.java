package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {

    @Test
    void shouldHaveCorrectUpProperties() {
        assertEquals(0, Direction.UP.getDx());
        assertEquals(-1, Direction.UP.getDy());
        assertEquals(0, Direction.UP.getRotation());
    }

    @Test
    void shouldHaveCorrectDownProperties() {
        assertEquals(0, Direction.DOWN.getDx());
        assertEquals(1, Direction.DOWN.getDy());
        assertEquals(180, Direction.DOWN.getRotation());
    }

    @Test
    void shouldHaveCorrectLeftProperties() {
        assertEquals(-1, Direction.LEFT.getDx());
        assertEquals(0, Direction.LEFT.getDy());
        assertEquals(270, Direction.LEFT.getRotation());
    }

    @Test
    void shouldHaveCorrectRightProperties() {
        assertEquals(1, Direction.RIGHT.getDx());
        assertEquals(0, Direction.RIGHT.getDy());
        assertEquals(90, Direction.RIGHT.getRotation());
    }

    @Test
    void shouldReturnDownAsOppositeOfUp() {
        assertEquals(Direction.DOWN, Direction.UP.opposite());
    }

    @Test
    void shouldReturnUpAsOppositeOfDown() {
        assertEquals(Direction.UP, Direction.DOWN.opposite());
    }

    @Test
    void shouldReturnRightAsOppositeOfLeft() {
        assertEquals(Direction.RIGHT, Direction.LEFT.opposite());
    }

    @Test
    void shouldReturnLeftAsOppositeOfRight() {
        assertEquals(Direction.LEFT, Direction.RIGHT.opposite());
    }

    @Test
    void shouldReturnOriginalDirectionWhenReversedTwice() {
        for (Direction direction : Direction.values()) {
            assertEquals(direction, direction.opposite().opposite());
        }
    }
}
