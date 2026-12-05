
package com.comp2042.model.level;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LevelRepositoryTest {

    private static final String[] EXPECTED_NAMES = {
            "Beginner",
            "Explorer",
            "Challenger",
            "Expert",
            "Master"
    };

    private static final int[] EXPECTED_TARGETS = {
            10, 20, 30, 40, 50
    };

    private static final double[] EXPECTED_SPEEDS = {
            6.0, 7.5, 8.5, 10.5, 13.0
    };

    private static final int[] EXPECTED_OBSTACLES = {
            0, 3, 5, 10, 15
    };

    private static final boolean[] EXPECTED_BORDER_WRAPPING = {
            true, true, false, false, false
    };

    // Test 1 - Repository contains all five levels.

    @Test
    void shouldContainFiveAdventureLevels() {

        List<LevelConfig> levels =
                LevelRepository.getLevels();

        assertEquals(5, levels.size());

        assertEquals(
                5,
                LevelRepository.getLevelCount()
        );

        for (int index = 0;
             index < levels.size();
             index++) {

            assertEquals(
                    index + 1,
                    levels.get(index).levelNumber()
            );

            assertSame(
                    levels.get(index),
                    LevelRepository.getLevel(index + 1)
            );
        }
    }

    // Test 2 - Validate every level configuration.

    @Test
    void shouldReturnCorrectLevelConfigurations() {

        for (int index = 0;
             index < EXPECTED_TARGETS.length;
             index++) {

            LevelConfig level =
                    LevelRepository.getLevel(index + 1);

            assertEquals(
                    index + 1,
                    level.levelNumber()
            );

            assertEquals(
                    EXPECTED_NAMES[index],
                    level.name()
            );

            assertEquals(
                    EXPECTED_TARGETS[index],
                    level.coinTarget()
            );

            assertEquals(
                    EXPECTED_SPEEDS[index],
                    level.movementRate(),
                    0.0001
            );

            assertEquals(
                    EXPECTED_OBSTACLES[index],
                    level.initialObstacles()
            );

            assertEquals(
                    EXPECTED_BORDER_WRAPPING[index],
                    level.borderWrapping()
            );
        }
    }

    // Test 3 - Invalid level requests.

    @Test
    void shouldRejectInvalidLevelNumbers() {

        int[] invalidLevels = {
                Integer.MIN_VALUE,
                -1,
                0,
                6,
                100,
                Integer.MAX_VALUE
        };

        for (int levelNumber : invalidLevels) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> LevelRepository.getLevel(levelNumber)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> LevelRepository.isFinalLevel(levelNumber)
            );
        }
    }

    // Test 4 - Final level identification.

    @Test
    void shouldIdentifyOnlyLevelFiveAsFinalLevel() {

        for (int levelNumber = 1;
             levelNumber < 5;
             levelNumber++) {

            assertFalse(
                    LevelRepository.isFinalLevel(levelNumber)
            );
        }

        assertTrue(
                LevelRepository.isFinalLevel(5)
        );
    }

    // Test 5 - Repository must remain immutable.

    @Test
    void repositoryLevelsShouldBeImmutable() {

        List<LevelConfig> levels =
                LevelRepository.getLevels();

        LevelConfig newLevel = new LevelConfig(
                6,
                "Extra Level",
                60,
                14.0,
                15,
                false
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> levels.add(newLevel)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> levels.remove(0)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> levels.set(0, newLevel)
        );

        assertThrows(
                UnsupportedOperationException.class,
                levels::clear
        );

        assertEquals(
                5,
                LevelRepository.getLevelCount()
        );

        assertEquals(
                "Beginner",
                LevelRepository.getLevel(1).name()
        );
    }
}
