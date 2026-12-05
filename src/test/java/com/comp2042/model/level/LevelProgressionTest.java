
package com.comp2042.model.level;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class LevelProgressionTest {

    private LevelProgression progression;

    @BeforeEach
    void setUp() {

        progression = new LevelProgression();
    }

    // Test 1 - Initial Adventure progression.

    @Test
    void shouldInitiallyUnlockOnlyFirstLevel() {

        assertEquals(
                0,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                1,
                progression.getHighestUnlockedLevel()
        );

        assertTrue(progression.isUnlocked(1));

        for (int levelNumber = 2;
             levelNumber <= LevelRepository.getLevelCount();
             levelNumber++) {

            assertFalse(
                    progression.isUnlocked(levelNumber)
            );
        }

        for (int levelNumber = 1;
             levelNumber <= LevelRepository.getLevelCount();
             levelNumber++) {

            assertFalse(
                    progression.isCompleted(levelNumber)
            );
        }

        assertFalse(
                progression.isAdventureCompleted()
        );
    }

    // Test 2 - Completing a level unlocks the next level.

    @Test
    void completingFirstLevelShouldUnlockSecondLevel() {

        boolean completed =
                progression.completeLevel(1);

        assertTrue(completed);

        assertEquals(
                1,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                2,
                progression.getHighestUnlockedLevel()
        );

        assertTrue(progression.isCompleted(1));

        assertTrue(progression.isUnlocked(1));

        assertTrue(progression.isUnlocked(2));

        assertFalse(progression.isCompleted(2));

        assertFalse(progression.isUnlocked(3));

        assertFalse(
                progression.isAdventureCompleted()
        );
    }

    // Test 3 - Locked levels cannot be completed.

    @Test
    void shouldRejectCompletionOfLockedLevels() {

        assertThrows(
                IllegalStateException.class,
                () -> progression.completeLevel(2)
        );

        assertThrows(
                IllegalStateException.class,
                () -> progression.completeLevel(5)
        );

        assertEquals(
                0,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                1,
                progression.getHighestUnlockedLevel()
        );

        progression.completeLevel(1);

        assertThrows(
                IllegalStateException.class,
                () -> progression.completeLevel(3)
        );

        assertEquals(
                1,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                2,
                progression.getHighestUnlockedLevel()
        );
    }

    // Test 4 - Replaying completed levels.

    @Test
    void replayingCompletedLevelsShouldNotReduceProgress() {

        assertTrue(progression.completeLevel(1));

        assertTrue(progression.completeLevel(2));

        assertTrue(progression.completeLevel(3));

        assertFalse(progression.completeLevel(1));

        assertFalse(progression.completeLevel(2));

        assertFalse(progression.completeLevel(3));

        assertEquals(
                3,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                4,
                progression.getHighestUnlockedLevel()
        );

        assertTrue(progression.isCompleted(1));

        assertTrue(progression.isCompleted(2));

        assertTrue(progression.isCompleted(3));

        assertFalse(progression.isCompleted(4));

        assertTrue(progression.isUnlocked(4));

        assertFalse(progression.isUnlocked(5));
    }

    // Test 5 - Incomplete levels have no next level.

    @Test
    void incompleteLevelsShouldNotProvideNextLevel() {

        assertEquals(
                OptionalInt.empty(),
                progression.getNextLevel(1)
        );

        assertEquals(
                OptionalInt.empty(),
                progression.getNextLevel(5)
        );

        progression.completeLevel(1);

        assertEquals(
                OptionalInt.empty(),
                progression.getNextLevel(2)
        );

        assertEquals(
                OptionalInt.empty(),
                progression.getNextLevel(3)
        );
    }

    // Test 6 - Completed levels provide the next level.

    @Test
    void completedLevelsShouldProvideNextLevel() {

        for (int levelNumber = 1;
             levelNumber < LevelRepository.getLevelCount();
             levelNumber++) {

            assertTrue(
                    progression.completeLevel(levelNumber)
            );

            OptionalInt nextLevel =
                    progression.getNextLevel(levelNumber);

            assertTrue(nextLevel.isPresent());

            assertEquals(
                    levelNumber + 1,
                    nextLevel.getAsInt()
            );

            assertTrue(
                    progression.isUnlocked(levelNumber + 1)
            );

            assertFalse(
                    progression.isAdventureCompleted()
            );
        }
    }

    // Test 7 - Complete the entire Adventure Mode.

    @Test
    void completingFinalLevelShouldCompleteAdventure() {

        int finalLevel =
                LevelRepository.getLevelCount();

        for (int levelNumber = 1;
             levelNumber <= finalLevel;
             levelNumber++) {

            assertTrue(
                    progression.completeLevel(levelNumber)
            );
        }

        assertEquals(
                finalLevel,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                finalLevel,
                progression.getHighestUnlockedLevel()
        );

        assertTrue(
                progression.isAdventureCompleted()
        );

        for (int levelNumber = 1;
             levelNumber <= finalLevel;
             levelNumber++) {

            assertTrue(
                    progression.isCompleted(levelNumber)
            );

            assertTrue(
                    progression.isUnlocked(levelNumber)
            );
        }

        assertEquals(
                OptionalInt.empty(),
                progression.getNextLevel(finalLevel)
        );

        assertFalse(
                progression.completeLevel(finalLevel)
        );

        assertTrue(
                progression.isAdventureCompleted()
        );
    }

    // Test 8 - Invalid level numbers.

    @Test
    void shouldRejectInvalidLevelNumbers() {

        int[] invalidLevels = {
                -1,
                0,
                LevelRepository.getLevelCount() + 1,
                Integer.MAX_VALUE
        };

        for (int levelNumber : invalidLevels) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> progression.isUnlocked(levelNumber)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> progression.isCompleted(levelNumber)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> progression.completeLevel(levelNumber)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> progression.getNextLevel(levelNumber)
            );
        }

        assertEquals(
                0,
                progression.getHighestCompletedLevel()
        );

        assertEquals(
                1,
                progression.getHighestUnlockedLevel()
        );

        assertFalse(
                progression.isAdventureCompleted()
        );
    }
}
