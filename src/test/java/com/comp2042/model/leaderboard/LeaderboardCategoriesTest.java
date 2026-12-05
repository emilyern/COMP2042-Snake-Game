
package com.comp2042.model.leaderboard;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardCategoriesTest {

    // Test 1

    @Test
    void shouldProvideEightCategories() {

        assertEquals(
                8,
                LeaderboardCategories.all().size()
        );
    }

    // Test 2

    @Test
    void shouldProvideAllAdventureLevels() {

        List<Integer> levels =
                LeaderboardCategories.all()
                        .stream()
                        .filter(category ->
                                category.mode()
                                        == GameMode.ADVENTURE)
                        .map(LeaderboardCategory::levelNumber)
                        .toList();

        assertEquals(
                List.of(1, 2, 3, 4, 5),
                levels
        );
    }

    // Test 3

    @Test
    void shouldProvideAllEndlessDifficulties() {

        List<Difficulty> difficulties =
                LeaderboardCategories.all()
                        .stream()
                        .filter(category ->
                                category.mode()
                                        == GameMode.ENDLESS)
                        .map(LeaderboardCategory::difficulty)
                        .toList();

        assertEquals(
                List.of(
                        Difficulty.EASY,
                        Difficulty.NORMAL,
                        Difficulty.HARD
                ),
                difficulties
        );
    }

    // Test 4

    @Test
    void categoriesShouldNotContainDuplicates() {

        List<LeaderboardCategory> categories =
                LeaderboardCategories.all();

        assertEquals(
                categories.size(),
                new HashSet<>(categories).size()
        );
    }

    // Test 5

    @Test
    void defaultCategoryShouldBeEndlessNormal() {

        assertEquals(
                LeaderboardCategory.endless(
                        Difficulty.NORMAL
                ),
                LeaderboardCategories.defaultCategory()
        );
    }

    // Test 6

    @Test
    void defaultCategoryShouldBeAvailable() {

        assertTrue(
                LeaderboardCategories.all()
                        .contains(
                                LeaderboardCategories
                                        .defaultCategory()
                        )
        );
    }

    // Test 7

    @Test
    void categoryListShouldBeImmutable() {

        assertThrows(
                UnsupportedOperationException.class,
                () -> LeaderboardCategories.all().clear()
        );
    }

    // Test 8

    @Test
    void adventureCategoriesShouldAppearBeforeEndless() {

        List<LeaderboardCategory> categories =
                LeaderboardCategories.all();

        assertEquals(
                GameMode.ADVENTURE,
                categories.getFirst().mode()
        );

        assertEquals(
                GameMode.ENDLESS,
                categories.getLast().mode()
        );
    }
}
