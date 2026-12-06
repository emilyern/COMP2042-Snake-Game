package com.comp2042.model.level;

import java.util.OptionalInt;

/**
 * Manages the completion and unlocking of Adventure levels.
 *
 * <p>Adventure progression is represented by the highest
 * completed level. All preceding levels are considered
 * completed, and the next level becomes available
 * automatically.</p>
 *
 * <p>Players cannot complete locked levels or skip
 * the required progression sequence. Previously completed
 * levels remain available for replay.</p>
 *
 * <p>This class maintains progression in memory.
 * Persistent storage is coordinated separately by
 * {@link AdventureProgressService}.</p>
 *
 * @see LevelRepository
 * @see LevelConfig
 * @see AdventureProgressService
 */
public final class LevelProgression {

    /** Highest completed level, initially zero for a new player. */
    private int highestCompletedLevel = 0;

    /**
     * Returns the highest completed Adventure level.
     *
     * @return the highest completed level, or zero if
     *         no levels have been completed
     */
    public int getHighestCompletedLevel() {

        return highestCompletedLevel;
    }

    /**
     * Returns the highest currently unlocked level.
     *
     * <p>The next level becomes available after completing
     * the current level. The returned value never exceeds
     * the total number of configured Adventure levels.</p>
     *
     * @return the highest available Adventure level
     */
    public int getHighestUnlockedLevel() {

        return Math.min(
                highestCompletedLevel + 1,
                LevelRepository.getLevelCount()
        );
    }

    /**
     * Determines whether the specified level is unlocked.
     *
     * <p>Previously completed levels and the next available
     * level can be selected for gameplay.</p>
     *
     * @param levelNumber the Adventure level to check
     * @return {@code true} if the level is unlocked;
     *         otherwise {@code false}
     * @throws IllegalArgumentException if the level number
     *         is outside the supported level range
     */
    public boolean isUnlocked(int levelNumber) {

        LevelRepository.getLevel(levelNumber);

        return levelNumber <= getHighestUnlockedLevel();
    }

    /**
     * Determines whether the specified Adventure level
     * has already been completed.
     *
     * @param levelNumber the Adventure level to check
     * @return {@code true} if the level has been completed;
     *         otherwise {@code false}
     * @throws IllegalArgumentException if the level number
     *         is outside the supported level range
     */
    public boolean isCompleted(int levelNumber) {

        LevelRepository.getLevel(levelNumber);

        return levelNumber <= highestCompletedLevel;
    }

    /**
     * Records successful completion of an unlocked level.
     *
     * <p>Completing a new level updates the highest completed
     * level and makes the next level available, where one
     * exists.</p>
     *
     * <p>Completing an already completed level does not
     * modify progression. Locked levels cannot be completed
     * before their preceding levels.</p>
     *
     * @param levelNumber the Adventure level being completed
     * @return {@code true} if the level was newly completed;
     *         {@code false} if it was already completed
     * @throws IllegalArgumentException if the level number
     *         is outside the supported level range
     * @throws IllegalStateException if the level is locked
     */
    public boolean completeLevel(int levelNumber) {

        if (!isUnlocked(levelNumber)) {

            throw new IllegalStateException(
                    "Cannot complete a locked level"
            );
        }

        if (isCompleted(levelNumber)) {

            return false;
        }

        highestCompletedLevel = levelNumber;

        return true;
    }

    /**
     * Returns the level following a completed Adventure level.
     *
     * <p>No next level is returned if the supplied level
     * has not been completed or is the final configured
     * Adventure level.</p>
     *
     * @param levelNumber the current Adventure level
     * @return an optional containing the next level number,
     *         or an empty optional if no next level is available
     * @throws IllegalArgumentException if the level number
     *         is outside the supported level range
     */
    public OptionalInt getNextLevel(int levelNumber) {

        if (!isCompleted(levelNumber)
                || LevelRepository.isFinalLevel(levelNumber)) {

            return OptionalInt.empty();
        }

        return OptionalInt.of(levelNumber + 1);
    }

    /**
     * Determines whether all Adventure levels have
     * been completed.
     *
     * @return {@code true} if the highest completed level
     *         equals the total number of Adventure levels;
     *         otherwise {@code false}
     */
    public boolean isAdventureCompleted() {

        return highestCompletedLevel
                == LevelRepository.getLevelCount();
    }
}