package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GridPoint;
import com.comp2042.model.save.SnakeSnapshot;

import java.util.List;
import java.util.Objects;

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
                inputDirection
        ) || keyPressed) {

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

    // F06 - Reject an unsafe pending direction
    // after shield protection is consumed.

    public void rejectPendingDirection() {

        if (keyPressed) {

            direction = lastDirection;
        }

        lastDirection = direction;

        keyPressed = false;
    }

    // =====================================================
    // F11 - Capture movement state
    // =====================================================

    public SnakeSnapshot snapshot(
            List<GridPoint> body) {

        return new SnakeSnapshot(
                body,
                direction,
                lastDirection,
                keyPressed
        );
    }

    // =====================================================
    // F11 - Restore movement state
    // =====================================================

    public void restore(SnakeSnapshot snapshot) {

        Objects.requireNonNull(
                snapshot,
                "Snake snapshot must not be null"
        );

        // Validate a saved pending direction using
        // the existing movement direction rules.

        if (snapshot.keyPressed()
                && !DirectionValidator.isValid(
                snapshot.lastDirection(),
                snapshot.direction()
        )) {

            throw new IllegalArgumentException(
                    "Invalid pending movement direction"
            );
        }

        direction =
                snapshot.direction();

        lastDirection =
                snapshot.lastDirection();

        keyPressed =
                snapshot.keyPressed();
    }

    // =====================================================
    // Reset
    // =====================================================

    public void reset() {

        direction = Direction.LEFT;

        lastDirection = Direction.LEFT;

        keyPressed = false;
    }
}