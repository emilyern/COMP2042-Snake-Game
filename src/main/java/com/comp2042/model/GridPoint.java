package com.comp2042.model;

public record GridPoint(int x, int y) {

    public GridPoint translate(int dx, int dy) {
        return new GridPoint(x + dx, y + dy);
    }
}
