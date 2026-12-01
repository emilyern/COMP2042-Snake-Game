
package com.comp2042.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RandomSourceTest {

    // DefaultRandomSource tests

    @Test
    void defaultRandomSourceReturnsValuesWithinBound() {
        RandomSource random = new DefaultRandomSource();

        for (int i = 0; i < 100; i++) {
            int result = random.nextInt(12);

            assertTrue(result >= 0 && result < 12);
        }
    }

    @Test
    void defaultRandomSourceReturnsZeroWhenBoundIsOne() {
        RandomSource random = new DefaultRandomSource();

        assertEquals(0, random.nextInt(1));
    }

    @Test
    void sameSeedProducesSameSequence() {
        RandomSource first = new DefaultRandomSource(42);
        RandomSource second = new DefaultRandomSource(42);

        for (int i = 0; i < 100; i++) {
            assertEquals(
                    first.nextInt(100),
                    second.nextInt(100)
            );
        }
    }

    @Test
    void defaultRandomSourceRejectsZeroBound() {
        RandomSource random = new DefaultRandomSource();

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(0)
        );
    }

    @Test
    void defaultRandomSourceRejectsNegativeBound() {
        RandomSource random = new DefaultRandomSource();

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(-5)
        );
    }

    // FakeRandomSource tests

    @Test
    void fakeRandomSourceReturnsPredefinedValuesInOrder() {
        RandomSource random = new FakeRandomSource(3, 5, 7);

        assertEquals(3, random.nextInt(12));
        assertEquals(5, random.nextInt(12));
        assertEquals(7, random.nextInt(12));
    }

    @Test
    void fakeRandomSourceAcceptsDifferentBounds() {
        RandomSource random = new FakeRandomSource(2, 7, 0);

        assertEquals(2, random.nextInt(3));
        assertEquals(7, random.nextInt(8));
        assertEquals(0, random.nextInt(1));
    }

    @Test
    void fakeRandomSourceThrowsWhenValuesAreExhausted() {
        RandomSource random = new FakeRandomSource(3);

        assertEquals(3, random.nextInt(12));

        assertThrows(
                IllegalStateException.class,
                () -> random.nextInt(12)
        );
    }

    @Test
    void fakeRandomSourceRejectsZeroBound() {
        RandomSource random = new FakeRandomSource(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(0)
        );
    }

    @Test
    void fakeRandomSourceRejectsNegativeBound() {
        RandomSource random = new FakeRandomSource(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(-5)
        );
    }

    @Test
    void fakeRandomSourceRejectsNegativeValue() {
        RandomSource random = new FakeRandomSource(-1);

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(12)
        );
    }

    @Test
    void fakeRandomSourceRejectsValueEqualToBound() {
        RandomSource random = new FakeRandomSource(12);

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(12)
        );
    }

    @Test
    void fakeRandomSourceRejectsValueGreaterThanBound() {
        RandomSource random = new FakeRandomSource(15);

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(12)
        );
    }

    @Test
    void fakeRandomSourceRetainsValueAfterInvalidRequest() {
        RandomSource random = new FakeRandomSource(5);

        assertThrows(
                IllegalArgumentException.class,
                () -> random.nextInt(3)
        );

        assertEquals(5, random.nextInt(12));
    }
}
