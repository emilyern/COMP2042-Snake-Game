package com.comp2042.model.level;

import java.util.OptionalInt;

public final class LevelProgression {

    private int highestCompletedLevel = 0;

    public int getHighestCompletedLevel() {

        return highestCompletedLevel;
    }

    public int getHighestUnlockedLevel() {

        return Math.min(
                highestCompletedLevel + 1,
                LevelRepository.getLevelCount()
        );
    }

    public boolean isUnlocked(int levelNumber) {

        LevelRepository.getLevel(levelNumber);

        return levelNumber <= getHighestUnlockedLevel();
    }

    public boolean isCompleted(int levelNumber) {

        LevelRepository.getLevel(levelNumber);

        return levelNumber <= highestCompletedLevel;
    }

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

    public OptionalInt getNextLevel(int levelNumber) {

        if (!isCompleted(levelNumber)
                || LevelRepository.isFinalLevel(levelNumber)) {

            return OptionalInt.empty();
        }

        return OptionalInt.of(levelNumber + 1);
    }

    public boolean isAdventureCompleted() {

        return highestCompletedLevel
                == LevelRepository.getLevelCount();
    }
}