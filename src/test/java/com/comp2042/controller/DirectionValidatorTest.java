
package com.comp2042.controller;

import com.comp2042.model.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectionValidatorTest {

    @ParameterizedTest
    @CsvSource({
            "UP, DOWN",
            "DOWN, UP",
            "LEFT, RIGHT",
            "RIGHT, LEFT"
    })
    void shouldRejectOppositeDirection(
            Direction currentDirection,
            Direction inputDirection) {

        assertFalse(
                DirectionValidator.isValid(
                        currentDirection, inputDirection)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "UP, UP",
            "DOWN, DOWN",
            "LEFT, LEFT",
            "RIGHT, RIGHT"
    })
    void shouldAcceptSameDirection(
            Direction currentDirection,
            Direction inputDirection) {

        assertTrue(
                DirectionValidator.isValid(
                        currentDirection, inputDirection)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "UP, LEFT",
            "UP, RIGHT",
            "DOWN, LEFT",
            "DOWN, RIGHT",
            "LEFT, UP",
            "LEFT, DOWN",
            "RIGHT, UP",
            "RIGHT, DOWN"
    })
    void shouldAcceptPerpendicularDirection(
            Direction currentDirection,
            Direction inputDirection) {

        assertTrue(
                DirectionValidator.isValid(
                        currentDirection, inputDirection)
        );
    }

    @Test
    void shouldRejectNullInputDirection() {
        assertFalse(
                DirectionValidator.isValid(
                        Direction.LEFT, null)
        );
    }
}
