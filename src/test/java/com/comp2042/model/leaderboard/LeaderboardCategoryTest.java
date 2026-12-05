
package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardCategoryTest {

    // Test 1

    @Test
    void shouldCreateAdventureCategory() {

        LeaderboardCategory category =
                LeaderboardCategory.adventure(1);

        assertEquals(
                GameMode.ADVENTURE,
                category.mode()
        );

        assertEquals(1, category.levelNumber());

        assertNull(category.difficulty());
    }

    // Test 2

    @Test
    void shouldCreateEndlessCategory() {

        LeaderboardCategory category =
                LeaderboardCategory.endless(
                        Difficulty.NORMAL
                );

        assertEquals(
                GameMode.ENDLESS,
                category.mode()
        );

        assertEquals(
                Difficulty.NORMAL,
                category.difficulty()
        );

        assertEquals(
                0,
                category.levelNumber()
        );
    }

    // Test 3

    @Test
    void differentAdventureLevelsShouldBeSeparate() {

        assertNotEquals(
                LeaderboardCategory.adventure(1),
                LeaderboardCategory.adventure(2)
        );
    }

    // Test 4

    @Test
    void differentEndlessDifficultiesShouldBeSeparate() {

        assertNotEquals(
                LeaderboardCategory.endless(
                        Difficulty.EASY
                ),
                LeaderboardCategory.endless(
                        Difficulty.HARD
                )
        );
    }

    // Test 5

    @Test
    void identicalAdventureCategoriesShouldBeEqual() {

        assertEquals(
                LeaderboardCategory.adventure(3),
                LeaderboardCategory.adventure(3)
        );
    }

    // Test 6

    @Test
    void identicalEndlessCategoriesShouldBeEqual() {

        assertEquals(
                LeaderboardCategory.endless(
                        Difficulty.NORMAL
                ),
                LeaderboardCategory.endless(
                        Difficulty.NORMAL
                )
        );
    }

    // Test 7

    @Test
    void shouldRejectInvalidAdventureLevel() {

        assertThrows(
                IllegalArgumentException.class,
                () -> LeaderboardCategory.adventure(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> LeaderboardCategory.adventure(-1)
        );
    }

    // Test 8

    @Test
    void shouldRejectAdventureDifficulty() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardCategory(
                        GameMode.ADVENTURE,
                        Difficulty.HARD,
                        1
                )
        );
    }

    // Test 9

    @Test
    void shouldRejectEndlessLevelNumber() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaderboardCategory(
                        GameMode.ENDLESS,
                        Difficulty.NORMAL,
                        1
                )
        );
    }

    // Test 10

    @Test
    void shouldRejectNullDifficulty() {

        assertThrows(
                NullPointerException.class,
                () -> LeaderboardCategory.endless(null)
        );
    }

    // Test 11

    @Test
    void shouldRejectNullGameMode() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardCategory(
                        null,
                        null,
                        0
                )
        );
    }

    // Test 12

    @Test
    void adventureShouldHaveReadableDisplayName() {

        assertEquals(
                "Adventure - Level 3",
                LeaderboardCategory.adventure(3)
                        .getDisplayName()
        );
    }

    // Test 13

    @Test
    void endlessShouldHaveReadableDisplayNames() {

        assertAll(

                () -> assertEquals(
                        "Endless - Easy",
                        LeaderboardCategory.endless(
                                Difficulty.EASY
                        ).getDisplayName()
                ),

                () -> assertEquals(
                        "Endless - Normal",
                        LeaderboardCategory.endless(
                                Difficulty.NORMAL
                        ).getDisplayName()
                ),

                () -> assertEquals(
                        "Endless - Hard",
                        LeaderboardCategory.endless(
                                Difficulty.HARD
                        ).getDisplayName()
                )
        );
    }
}
