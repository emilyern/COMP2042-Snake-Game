package com.comp2042.model.level;

import java.util.List;

public final class LevelRepository {

    private static final List<LevelConfig> LEVELS =
            List.of(

                    new LevelConfig(
                            1, "Beginner",
                            10, 6.0, 0, true
                    ),

                    new LevelConfig(
                            2, "Explorer",
                            20, 7.5, 3, true
                    ),

                    new LevelConfig(
                            3, "Challenger",
                            30, 8.5, 5, false
                    ),

                    new LevelConfig(
                            4, "Expert",
                            40, 10.5, 10, false
                    ),

                    new LevelConfig(
                            5, "Master",
                            50, 13.0, 15, false
                    )
            );

    private LevelRepository() {
    }

    public static List<LevelConfig> getLevels() {

        return LEVELS;
    }

    public static int getLevelCount() {

        return LEVELS.size();
    }

    public static LevelConfig getLevel(int levelNumber) {

        if (levelNumber < 1
                || levelNumber > getLevelCount()) {

            throw new IllegalArgumentException(
                    "Invalid level number: " + levelNumber
            );
        }

        return LEVELS.get(levelNumber - 1);
    }

    public static boolean isFinalLevel(int levelNumber) {

        getLevel(levelNumber);

        return levelNumber == getLevelCount();
    }
}