
package com.comp2042.model;

public final class Board {

    private final int width;

    private final int height;

    public Board(int width, int height) {

        if (width <= 0 || height <= 0) {

            throw new IllegalArgumentException(
                    "Board dimensions must be positive"
            );
        }

        this.width = width;

        this.height = height;
    }

    public int getWidth() {

        return width;
    }

    public int getHeight() {

        return height;
    }

    public boolean isInside(GridPoint position) {

        return position.x() >= 0
                && position.x() < width
                && position.y() >= 0
                && position.y() < height;
    }

    public boolean isOutside(GridPoint position) {

        return !isInside(position);
    }

    public GridPoint wrap(GridPoint position) {

        return new GridPoint(
                Math.floorMod(
                        position.x(),
                        width
                ),
                Math.floorMod(
                        position.y(),
                        height
                )
        );
    }
}
