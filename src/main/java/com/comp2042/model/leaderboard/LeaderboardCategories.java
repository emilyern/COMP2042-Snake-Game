
package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;
import com.comp2042.model.level.LevelRepository;

import java.util.ArrayList;
import java.util.List;

// F09 - Available leaderboard categories.
public final class LeaderboardCategories {

    private LeaderboardCategories() {
    }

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

    public static LeaderboardCategory defaultCategory() {

        return LeaderboardCategory.endless(
                Difficulty.NORMAL
        );
    }
}
