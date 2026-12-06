package com.comp2042.model.level;

import java.util.List;

/**
 * Provides the predefined configurations for Adventure levels.
 *
 * <p>This utility class acts as a central catalogue of
 * level definitions. Each level specifies its coin target,
 * movement rate, initial obstacles and border behaviour.</p>
 *
 * <p>Keeping level definitions in one location prevents
 * duplication across gameplay configuration, level selection,
 * progression and instructional content.</p>
 *
 * <p>The level collection is immutable and ordered by
 * consecutive level numbers starting at one.</p>
 *
 * @see LevelConfig
 * @see LevelProgression
 * @see AdventureProgressService
 */
public final class LevelRepository {

    /**
     * Immutable collection of predefined Adventure levels
     * in progression order.
     *
     * <p>Later levels require more collected coins,
     * increase the movement rate and introduce more
     * obstacles. Border wrapping is disabled from
     * level three onwards.</p>
     */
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

    /**
     * Prevents instantiation of this utility class.
     */
    private LevelRepository() {
    }

    /**
     * Returns all predefined Adventure level configurations.
     *
     * <p>The returned list is unmodifiable, and each
     * configuration is an immutable record.</p>
     *
     * @return the ordered, unmodifiable list of levels
     */
    public static List<LevelConfig> getLevels() {

        return LEVELS;
    }

    /**
     * Returns the total number of available Adventure levels.
     *
     * @return the number of predefined levels
     */
    public static int getLevelCount() {

        return LEVELS.size();
    }

    /**
     * Retrieves the configuration for the specified level.
     *
     * <p>Level numbers are one-based and are converted
     * into zero-based list indices after validation.</p>
     *
     * @param levelNumber the requested Adventure level number
     * @return the configuration associated with the level
     * @throws IllegalArgumentException if the level number
     *         is outside the supported level range
     */
    public static LevelConfig getLevel(int levelNumber) {

        if (levelNumber < 1
                || levelNumber > getLevelCount()) {

            throw new IllegalArgumentException(
                    "Invalid level number: " + levelNumber
            );
        }

        return LEVELS.get(levelNumber - 1);
    }

    /**
     * Determines whether the specified level is the
     * final level of Adventure Mode.
     *
     * <p>The level number is validated before checking
     * whether it matches the total level count.</p>
     *
     * @param levelNumber the Adventure level to check
     * @return {@code true} if the specified level is
     *         the final level; otherwise {@code false}
     * @throws IllegalArgumentException if the level number
     *         is invalid
     */
    public static boolean isFinalLevel(int levelNumber) {

        getLevel(levelNumber);

        return levelNumber == getLevelCount();
    }
}