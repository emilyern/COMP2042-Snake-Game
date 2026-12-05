
package com.comp2042.util;

import com.comp2042.model.GridPoint;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlacementFinderTest {

    // =====================================================
    // Test 1 - Invalid board width
    // =====================================================

    @Test
    void shouldRejectNonPositiveBoardWidth() {

        int[] invalidWidths = {

                0,
                -1,
                Integer.MIN_VALUE
        };

        for (int width : invalidWidths) {

            IllegalArgumentException exception =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> PlacementFinder.findAvailablePosition(
                                    width,
                                    5,
                                    Set.of(),
                                    new FakeRandomSource()
                            )
                    );

            assertEquals(
                    "Board dimensions must be positive",
                    exception.getMessage()
            );
        }
    }

    // =====================================================
    // Test 2 - Invalid board height
    // =====================================================

    @Test
    void shouldRejectNonPositiveBoardHeight() {

        int[] invalidHeights = {

                0,
                -1,
                Integer.MIN_VALUE
        };

        for (int height : invalidHeights) {

            IllegalArgumentException exception =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> PlacementFinder.findAvailablePosition(
                                    5,
                                    height,
                                    Set.of(),
                                    new FakeRandomSource()
                            )
                    );

            assertEquals(
                    "Board dimensions must be positive",
                    exception.getMessage()
            );
        }
    }

    // =====================================================
    // Test 3 - Successful random retry
    // =====================================================

    @Test
    void shouldRetryWhenRandomPositionIsOccupied() {

        Set<GridPoint> occupied = Set.of(

                new GridPoint(0, 0),
                new GridPoint(1, 0)
        );

        FakeRandomSource randomSource =
                new FakeRandomSource(

                        0, 0,
                        1, 0,
                        2, 1
                );

        Optional<GridPoint> result =
                PlacementFinder.findAvailablePosition(
                        3,
                        3,
                        occupied,
                        randomSource
                );

        assertEquals(
                Optional.of(new GridPoint(2, 1)),
                result
        );

        assertFalse(
                occupied.contains(result.orElseThrow())
        );
    }

    // =====================================================
    // Test 4 - Guaranteed fallback placement
    // =====================================================

    @Test
    void shouldUseFallbackAfterFourFailedRandomAttempts() {

        Set<GridPoint> occupied = Set.of(

                new GridPoint(0, 0)
        );

        FakeRandomSource randomSource =
                new FakeRandomSource(

                        0, 0,
                        0, 0,
                        0, 0,
                        0, 0,

                        2
                );

        Optional<GridPoint> result =
                PlacementFinder.findAvailablePosition(
                        2,
                        2,
                        occupied,
                        randomSource
                );

        assertEquals(
                Optional.of(new GridPoint(1, 1)),
                result
        );

        assertFalse(
                occupied.contains(result.orElseThrow())
        );
    }

    // =====================================================
    // Test 5 - Full board must not request random values
    // =====================================================

    @Test
    void shouldNotRequestRandomValuesWhenBoardIsFull() {

        List<GridPoint> occupied = List.of(

                new GridPoint(0, 0),
                new GridPoint(1, 0),
                new GridPoint(0, 1),
                new GridPoint(1, 1)
        );

        RandomSource randomSource = bound -> {

            fail(
                    "Random selection must not occur "
                            + "when no free cells remain."
            );

            return 0;
        };

        Optional<GridPoint> result =
                PlacementFinder.findAvailablePosition(
                        2,
                        2,
                        occupied,
                        randomSource
                );

        assertTrue(result.isEmpty());
    }
}
