
package com.comp2042.model.level;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelConfigTest {

    // Test 1 - Valid level configuration.

    @Test
    void shouldCreateValidLevelConfiguration() {

        LevelConfig level = new LevelConfig(
                1,
                "Beginner",
                10,
                6.0,
                0,
                true
        );

        assertEquals(1, level.levelNumber());
        assertEquals("Beginner", level.name());
        assertEquals(10, level.coinTarget());
        assertEquals(6.0, level.movementRate(), 0.0001);
        assertEquals(0, level.initialObstacles());
        assertTrue(level.borderWrapping());
    }

    // Test 2 - Invalid level numbers.

    @Test
    void shouldRejectNonPositiveLevelNumbers() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        0, "Beginner", 10, 6.0, 0, true
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        -1, "Beginner", 10, 6.0, 0, true
                )
        );
    }

    // Test 3 - Invalid level names.

    @Test
    void shouldRejectInvalidLevelNames() {

        String[] invalidNames = {
                null,
                "",
                " ",
                "\t",
                "\n"
        };

        for (String name : invalidNames) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new LevelConfig(
                            1, name, 10, 6.0, 0, true
                    )
            );
        }
    }

    // Test 4 - Invalid coin targets.

    @Test
    void shouldRejectNonPositiveCoinTargets() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        1, "Beginner", 0, 6.0, 0, true
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        1, "Beginner", -10, 6.0, 0, true
                )
        );
    }

    // Test 5 - Invalid movement rates.

    @Test
    void shouldRejectInvalidMovementRates() {

        double[] invalidRates = {
                0.0,
                -1.0,
                Double.NaN,
                Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY
        };

        for (double rate : invalidRates) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new LevelConfig(
                            1, "Beginner", 10, rate, 0, true
                    )
            );
        }
    }

    // Test 6 - Invalid obstacle counts.

    @Test
    void shouldRejectInvalidObstacleCounts() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        1, "Beginner", 10, 6.0, -1, true
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        1,
                        "Beginner",
                        10,
                        6.0,
                        LevelConfig.MAX_INITIAL_OBSTACLES + 1,
                        true
                )
        );
    }

    // Test 7 - Maximum valid board capacity.

    @Test
    void shouldAcceptCoinTargetAtBoardCapacity() {

        int boardCapacity =
                LevelConfig.BOARD_WIDTH
                        * LevelConfig.BOARD_HEIGHT
                        - 2;

        LevelConfig withoutObstacles = assertDoesNotThrow(
                () -> new LevelConfig(
                        1,
                        "Capacity Test",
                        boardCapacity,
                        6.0,
                        0,
                        true
                )
        );

        assertEquals(
                boardCapacity,
                withoutObstacles.coinTarget()
        );

        int obstacleCount =
                LevelConfig.MAX_INITIAL_OBSTACLES;

        LevelConfig withObstacles = assertDoesNotThrow(
                () -> new LevelConfig(
                        5,
                        "Capacity Test",
                        boardCapacity - obstacleCount,
                        13.0,
                        obstacleCount,
                        false
                )
        );

        assertEquals(
                boardCapacity - obstacleCount,
                withObstacles.coinTarget()
        );

        assertEquals(
                obstacleCount,
                withObstacles.initialObstacles()
        );

        assertFalse(withObstacles.borderWrapping());
    }

    // Test 8 - Coin target exceeds available capacity.

    @Test
    void shouldRejectCoinTargetExceedingBoardCapacity() {

        int boardCapacity =
                LevelConfig.BOARD_WIDTH
                        * LevelConfig.BOARD_HEIGHT
                        - 2;

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        1,
                        "Capacity Test",
                        boardCapacity + 1,
                        6.0,
                        0,
                        true
                )
        );

        int obstacleCount =
                LevelConfig.MAX_INITIAL_OBSTACLES;

        assertThrows(
                IllegalArgumentException.class,
                () -> new LevelConfig(
                        5,
                        "Capacity Test",
                        boardCapacity - obstacleCount + 1,
                        13.0,
                        obstacleCount,
                        false
                )
        );
    }
}
