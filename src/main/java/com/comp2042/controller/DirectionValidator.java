package com.comp2042.controller;

import com.comp2042.model.Direction;

public final class DirectionValidator {

    private DirectionValidator() {
    }

    public static boolean isValid(Direction currentDirection,
                                  Direction inputDirection) {

        if (inputDirection == null) {
            return false;
        }

        return switch (inputDirection) {
            case LEFT -> currentDirection != Direction.RIGHT;
            case RIGHT -> currentDirection != Direction.LEFT;
            case DOWN -> currentDirection != Direction.DOWN;
            case UP -> currentDirection != Direction.DOWN;
        };
    }
}