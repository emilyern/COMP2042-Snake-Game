package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GridPointTest {

    @Test
    void shouldStoreCoordinatesCorrectly() {
        GridPoint point = new GridPoint(5, 3);

        assertEquals(5, point.x());
        assertEquals(3, point.y());
    }

    @Test
    void shouldBeEqualWhenCoordinatesAreSame() {
        GridPoint first = new GridPoint(5, 3);
        GridPoint second = new GridPoint(5, 3);

        assertEquals(first, second);
    }

    @Test
    void shouldNotBeEqualWhenCoordinatesDiffer() {
        GridPoint point = new GridPoint(5, 3);

        assertNotEquals(point, new GridPoint(6, 3));
        assertNotEquals(point, new GridPoint(5, 4));
    }

    @Test
    void shouldHaveSameHashCodeForEqualPoints() {
        GridPoint first = new GridPoint(5, 3);
        GridPoint second = new GridPoint(5, 3);

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldTranslateHorizontally() {
        GridPoint point = new GridPoint(5, 3);

        GridPoint result = point.translate(1, 0);

        assertEquals(new GridPoint(6, 3), result);
    }

    @Test
    void shouldTranslateVertically() {
        GridPoint point = new GridPoint(5, 3);

        GridPoint result = point.translate(0, 1);

        assertEquals(new GridPoint(5, 4), result);
    }

    @Test
    void shouldSupportNegativeTranslation() {
        GridPoint point = new GridPoint(5, 3);

        GridPoint result = point.translate(-2, -1);

        assertEquals(new GridPoint(3, 2), result);
    }

    @Test
    void shouldPreserveCoordinatesWhenTranslationIsZero() {
        GridPoint point = new GridPoint(5, 3);

        assertEquals(point, point.translate(0, 0));
    }

    @Test
    void shouldNotModifyOriginalPointWhenTranslated() {
        GridPoint original = new GridPoint(5, 3);

        GridPoint moved = original.translate(1, 2);

        assertEquals(new GridPoint(5, 3), original);
        assertEquals(new GridPoint(6, 5), moved);
        assertNotSame(original, moved);
    }
}
