package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;
import com.comp2042.model.level.LevelRepository;

import java.util.ArrayList;
import java.util.List;

// F09 - Available leaderboard categories.

/**
 * Provides the leaderboard categories available to players.
 *
 * <p>Adventure categories are generated from the existing
 * level definitions, while Endless categories are generated
 * from the available {@link Difficulty} values.</p>
 *
 * <p>This avoids maintaining a separate hardcoded list
 * of all supported leaderboard categories.</p>
 *
 * @see LeaderboardCategory
 * @see LevelRepository
 * @see Difficulty
 */
public final class LeaderboardCategories {

    /**
     * Prevents instantiation of this utility class.
     */
    private LeaderboardCategories() {
    }

    /**
     * Returns all available leaderboard categories.
     *
     * <p>Adventure categories appear first in ascending
     * level order, followed by Endless categories in
     * difficulty enum declaration order.</p>
     *
     * <p>The returned list is unmodifiable.</p>
     *
     * @return the ordered list of supported leaderboard categories
     */
    public static List<LeaderboardCategory> all() {

        List<LeaderboardCategory> categories =
                new ArrayList<>();

        int levelNumber = 1;

        while (true) {

            categories.add(
                    LeaderboardCategory.adventure(
                            levelNumber
                    )
            );

            if (LevelRepository.isFinalLevel(
                    levelNumber)) {

                break;
            }

            levelNumber++;
        }

        for (Difficulty difficulty
                : Difficulty.values()) {

            categories.add(
                    LeaderboardCategory.endless(
                            difficulty
                    )
            );
        }

        return List.copyOf(categories);
    }

    /**
     * Returns the default leaderboard category.
     *
     * @return the Endless category for Normal difficulty
     */
    public static LeaderboardCategory defaultCategory() {

        return LeaderboardCategory.endless(
                Difficulty.NORMAL
        );
    }
}