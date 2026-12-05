
package com.comp2042.controller;

import com.comp2042.model.Direction;

public class InputState {

    private Direction direction = Direction.LEFT;

    private Direction lastDirection = Direction.LEFT;

    private boolean keyPressed = false;

    public Direction getDirection() {

        return direction;
    }

    public Direction getLastDirection() {

        return lastDirection;
    }

    public boolean isKeyPressed() {

        return keyPressed;
    }

    public boolean tryChangeDirection(
            Direction inputDirection) {

        if (!DirectionValidator.isValid(
                direction,
                inputDirection)
                || keyPressed) {

            return false;
        }

        lastDirection = direction;

        direction = inputDirection;

        keyPressed = true;

        return true;
    }

    public void clearKeyPressed() {

        keyPressed = false;
    }

    // =====================================================
    // F06 - Recover after a protected collision
    // =====================================================

    public void rejectPendingDirection() {

        // Restore the previous direction only if
        // a new direction was queued for this tick.

        if (keyPressed) {

            direction = lastDirection;
        }

        lastDirection = direction;

        // Allow the player to select a safe direction.

        keyPressed = false;
    }

    public void reset() {

        direction = Direction.LEFT;

        lastDirection = Direction.LEFT;

        keyPressed = false;
    }
}
