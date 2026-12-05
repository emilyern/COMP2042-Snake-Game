
package com.comp2042.model;

import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardEntry;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardInstructionsTest {

    private List<GameInstructions.Entry> rules() {

        return GameInstructions.getEntries(
                InstructionTopic.RULES
        );
    }

    private GameInstructions.Entry entry(String title) {

        return rules().stream()
                .filter(value -> value.title().equals(title))
                .findFirst()
                .orElseThrow();
    }

    private String description(String title) {

        return entry(title)
                .description()
                .toLowerCase(Locale.ROOT);
    }

    @Test
    void shouldContainAllLeaderboardInstructions() {

        List<String> titles = rules().stream()
                .map(GameInstructions.Entry::title)
                .toList();

        assertTrue(titles.containsAll(
                List.of(
                        "High Score",
                        "Leaderboard",
                        "Leaderboard Rankings",
                        "Save Your Score",
                        "Saved Leaderboard Records"
                )
        ));
    }

    @Test
    void shouldExplainCategorySpecificHighScore() {

        String text = description("High Score");

        assertTrue(text.contains("gameplay hud"));
        assertTrue(text.contains("adventure level"));
        assertTrue(text.contains("endless difficulty"));
        assertTrue(text.contains("saved high score"));
    }

    @Test
    void shouldExplainNewRecordIndicator() {

        String text = description("High Score");

        assertTrue(text.contains("star"));
        assertTrue(text.contains("exceeds"));
    }

    @Test
    void shouldExplainLeaderboardNavigation() {

        String text = description("Leaderboard");

        assertTrue(text.contains("main menu"));

        assertTrue(text.contains(
                "top " + Leaderboard.MAX_ENTRIES
        ));
    }

    @Test
    void shouldExplainSeparateLeaderboardCategories() {

        String text = description("Leaderboard");

        assertTrue(text.contains("each adventure level"));
        assertTrue(text.contains("endless difficulty"));
    }

    @Test
    void shouldExplainScoreRankingPriority() {

        String text =
                description("Leaderboard Rankings");

        assertTrue(text.contains("highest score first"));
    }

    @Test
    void shouldExplainCoinCountTieBreaker() {

        String text =
                description("Leaderboard Rankings");

        assertTrue(text.contains("scores are equal"));
        assertTrue(text.contains("collected coins"));
    }

    @Test
    void shouldExplainAchievementTimeTieBreaker() {

        String text =
                description("Leaderboard Rankings");

        assertTrue(text.contains("earliest achievement"));
    }

    @Test
    void shouldExplainScoreQualification() {

        String text = description("Save Your Score");

        assertTrue(text.contains("after gameplay ends"));
        assertTrue(text.contains("qualifying positive score"));
    }

    @Test
    void shouldExplainPlayerNameRequirements() {

        String text = description("Save Your Score");

        assertTrue(text.contains(
                "1 and " + LeaderboardEntry.MAX_NAME_LENGTH
        ));

        assertTrue(text.contains("trimming spaces"));
    }

    @Test
    void shouldExplainSaveAndSkipActions() {

        String text = description("Save Your Score");

        assertTrue(text.contains("save score"));
        assertTrue(text.contains("skip"));
        assertTrue(text.contains("without saving"));
    }

    @Test
    void shouldExplainLocalPersistence() {

        String text =
                description("Saved Leaderboard Records");

        assertTrue(text.contains("stored locally"));
        assertTrue(text.contains("closing and reopening"));
    }

    @Test
    void shouldExplainUnsavedScoreBehaviour() {

        assertTrue(
                description("Saved Leaderboard Records")
                        .contains("unsaved scores are not recorded")
        );
    }

    @Test
    void shouldPreserveExistingGameplayRules() {

        assertNotNull(entry("Collect Coins"));
        assertNotNull(entry("Avoid Self-Collision"));
        assertNotNull(entry("Avoid Obstacles"));
        assertNotNull(entry("Power-Up Timing"));
        assertNotNull(entry("Shield Recovery"));
        assertNotNull(entry("Placement Exhaustion"));
    }

    @Test
    void leaderboardInstructionsShouldNotRequireImages() {

        assertNull(entry("High Score").imagePath());
        assertNull(entry("Leaderboard").imagePath());
        assertNull(entry("Leaderboard Rankings").imagePath());
        assertNull(entry("Save Your Score").imagePath());
        assertNull(entry("Saved Leaderboard Records").imagePath());
    }

    @Test
    void instructionsShouldRemainImmutable() {

        assertThrows(
                UnsupportedOperationException.class,
                () -> rules().clear()
        );
    }

    @Test
    void instructionsShouldNotContainDuplicateTitles() {

        long distinctTitles = rules().stream()
                .map(GameInstructions.Entry::title)
                .distinct()
                .count();

        assertEquals(
                (long) rules().size(),
                distinctTitles
        );
    }
}
