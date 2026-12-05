
package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class AudioInstructionsTest {

    private List<GameInstructions.Entry> rules() {

        return GameInstructions.getEntries(
                InstructionTopic.RULES
        );
    }

    private GameInstructions.Entry entry(String title) {

        return rules()
                .stream()
                .filter(item -> item.title().equals(title))
                .findFirst()
                .orElseThrow(
                        () -> new AssertionError(
                                "Missing instruction: " + title
                        )
                );
    }

    private String description(String title) {

        return entry(title)
                .description()
                .toLowerCase(Locale.ROOT);
    }

    private List<String> audioTitles() {

        return List.of(
                "Background Music",
                "Sound Effects",
                "High Score Sound",
                "Music and Pause",
                "Audio Settings",
                "Save Audio Preferences",
                "Restore Audio Defaults"
        );
    }

    @Test
    void shouldIncludeAllAudioInstructions() {

        for (String title : audioTitles()) {

            assertNotNull(entry(title));
        }
    }

    @Test
    void shouldExplainBackgroundMusicTracks() {

        String text = description("Background Music");

        assertTrue(text.contains("main menu"));

        assertTrue(text.contains("gameplay"));

        assertTrue(text.contains("looping"));
    }

    @Test
    void shouldExplainMenuMusicContinuity() {

        String text = description("Background Music");

        assertTrue(
                text.contains("continues when navigating")
        );
    }

    @Test
    void shouldExplainGameplaySoundEffects() {

        String text = description("Sound Effects");

        assertTrue(text.contains("normal coins"));

        assertTrue(text.contains("gold coins"));

        assertTrue(text.contains("special coins"));

        assertTrue(text.contains("shield protection"));

        assertTrue(text.contains("game over"));

        assertTrue(text.contains("victory"));
    }

    @Test
    void shouldExplainHighScoreSoundBehaviour() {

        String text = description("High Score Sound");

        assertTrue(text.contains("first time"));

        assertTrue(text.contains("saved high score"));

        assertTrue(text.contains("does not repeat"));
    }

    @Test
    void shouldExplainMusicPauseAndResume() {

        String text = description("Music and Pause");

        assertTrue(text.contains("pause"));

        assertTrue(text.contains("resuming"));

        assertTrue(text.contains("continues"));
    }

    @Test
    void shouldExplainMusicStoppingAtGameCompletion() {

        String text = description("Music and Pause");

        assertTrue(text.contains("game over"));

        assertTrue(text.contains("victory"));

        assertTrue(text.contains("stop gameplay music"));
    }

    @Test
    void shouldExplainIndependentAudioControls() {

        String text = description("Audio Settings");

        assertTrue(text.contains("settings"));

        assertTrue(text.contains("background music"));

        assertTrue(text.contains("sound effects"));

        assertTrue(text.contains("independently"));
    }

    @Test
    void shouldExplainVolumeRange() {

        String text = description("Audio Settings");

        assertTrue(text.contains("0%"));

        assertTrue(text.contains("100%"));
    }

    @Test
    void shouldExplainSavingAndPersistence() {

        String text =
                description("Save Audio Preferences");

        assertTrue(text.contains("save settings"));

        assertTrue(text.contains("locally"));

        assertTrue(text.contains("reopening"));
    }

    @Test
    void shouldExplainDiscardingUnsavedChanges() {

        String text =
                description("Save Audio Preferences");

        assertTrue(text.contains("back to main menu"));

        assertTrue(text.contains("esc"));

        assertTrue(text.contains("unsaved changes"));
    }

    @Test
    void shouldExplainDefaultAudioPreferences() {

        String text =
                description("Restore Audio Defaults");

        assertTrue(text.contains("50%"));

        assertTrue(text.contains("70%"));

        assertTrue(text.contains("save settings"));
    }

    @Test
    void shouldPreserveExistingGameplayInstructions() {

        for (String title : List.of(
                "Collect Coins",
                "Avoid Self-Collision",
                "Avoid Obstacles",
                "Game Over Screen",
                "Power-Up Timing",
                "Shield Recovery",
                "High Score",
                "Leaderboard",
                "Leaderboard Rankings",
                "Save Your Score")) {

            assertNotNull(entry(title));
        }
    }

    @Test
    void audioInstructionsShouldHaveUniqueTitles() {

        for (String title : audioTitles()) {

            long count = rules()
                    .stream()
                    .filter(item -> item.title().equals(title))
                    .count();

            assertEquals(1L, count);
        }
    }

    @Test
    void audioInstructionsShouldBeTextOnly() {

        for (String title : audioTitles()) {

            assertNull(entry(title).imagePath());

            assertFalse(entry(title).description().isBlank());
        }
    }

    @Test
    void instructionsShouldRemainImmutable() {

        assertThrows(
                UnsupportedOperationException.class,
                () -> rules().add(
                        new GameInstructions.Entry(
                                "Unexpected",
                                "Unexpected instruction"
                        )
                )
        );
    }
}
