package com.comp2042.model;

public enum Direction {

    UP(0, -1, 0),
    DOWN(0, 1, 180),
    LEFT(-1, 0, 270),
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int rotation;

    Direction(int dx, int dy, int rotation) {
        this.dx = dx;
        this.dy = dy;
        this.rotation = rotation;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public int getRotation() {
        return rotation;
    }

    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
