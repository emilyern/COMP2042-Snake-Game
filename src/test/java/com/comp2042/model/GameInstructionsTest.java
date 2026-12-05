package com.comp2042.model;

import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameInstructionsTest {

    private GameInstructions.Entry findEntry(
            InstructionTopic topic,
            String title) {

        return GameInstructions.getEntries(topic)
                .stream()
                .filter(entry -> entry.title().equals(title))
                .findFirst()
                .orElseThrow();
    }

    // Test 1
    @Test
    void shouldUseControlsAsDefaultTopic() {

        assertEquals(
                InstructionTopic.CONTROLS,
                GameInstructions.defaultTopic()
        );
    }

    // Test 2
    @Test
    void shouldSupportFourInstructionTopics() {

        assertArrayEquals(

                new InstructionTopic[]{
                        InstructionTopic.CONTROLS,
                        InstructionTopic.GAME_MODES,
                        InstructionTopic.POWER_UPS,
                        InstructionTopic.RULES
                },

                InstructionTopic.values()
        );
    }

    // Test 3
    @Test
    void allTopicsShouldContainMeaningfulInstructions() {

        for (InstructionTopic topic
                : InstructionTopic.values()) {

            List<GameInstructions.Entry> entries =
                    GameInstructions.getEntries(topic);

            assertFalse(entries.isEmpty());

            for (GameInstructions.Entry entry : entries) {

                assertFalse(entry.title().isBlank());

                assertFalse(entry.description().isBlank());
            }
        }
    }

    // Test 4
    @Test
    void shouldDescribeAllGameplayControls() {

        List<String> controls =
                GameInstructions
                        .getEntries(InstructionTopic.CONTROLS)
                        .stream()
                        .map(GameInstructions.Entry::title)
                        .toList();

        assertEquals(
                List.of(
                        "Arrow Keys",
                        "P",
                        "TAB",
                        "F11",
                        "+ / -",
                        "ESC"
                ),
                controls
        );
    }

    // Test 5
    @Test
    void controlDescriptionsShouldExplainTheirPurpose() {

        assertTrue(
                findEntry(
                        InstructionTopic.CONTROLS,
                        "Arrow Keys"
                ).description().contains("movement")
        );

        assertTrue(
                findEntry(
                        InstructionTopic.CONTROLS,
                        "P"
                ).description().contains("Pause or resume")
        );

        assertTrue(
                findEntry(
                        InstructionTopic.CONTROLS,
                        "TAB"
                ).description().contains("Restart")
        );

        assertTrue(
                findEntry(
                        InstructionTopic.CONTROLS,
                        "F11"
                ).description().contains("fullscreen")
        );

        assertTrue(
                findEntry(
                        InstructionTopic.CONTROLS,
                        "ESC"
                ).description().contains("main menu")
        );
    }

    // Test 6
    @Test
    void adventureInstructionsShouldUseConfiguredTarget() {

        GameInstructions.Entry adventure =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Adventure Mode"
                );

        assertTrue(
                adventure.description().contains(
                        String.valueOf(
                                GameConfig.DEFAULT_ADVENTURE_TARGET
                        )
                )
        );
    }

    // Test 7
    @Test
    void endlessInstructionsShouldDescribeSurvivalGameplay() {

        GameInstructions.Entry endless =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Endless Mode"
                );

        assertTrue(
                endless.description().contains("score")
        );

        assertTrue(
                endless.description().contains("collision")
        );

        assertTrue(
                endless.description().contains(
                        "no growth space remains"
                )
        );
    }

    // Test 8
    @Test
    void difficultyDescriptionsShouldMatchExistingDefinitions() {

        String[] names = {
                "Easy",
                "Normal",
                "Hard"
        };

        Difficulty[] difficulties = {
                Difficulty.EASY,
                Difficulty.NORMAL,
                Difficulty.HARD
        };

        for (int index = 0;
             index < difficulties.length;
             index++) {

            Difficulty difficulty =
                    difficulties[index];

            GameInstructions.Entry entry =
                    findEntry(
                            InstructionTopic.GAME_MODES,
                            names[index]
                    );

            assertTrue(
                    entry.description().contains(
                            String.valueOf(
                                    difficulty.getSpeed()
                            )
                    )
            );

            if (difficulty.isNoBorder()) {

                assertTrue(
                        entry.description().contains(
                                "Border wrapping enabled"
                        )
                );

            } else {

                assertTrue(
                        entry.description().contains(
                                "Solid board boundaries"
                        )
                );
            }
        }
    }

    // Test 9
    @Test
    void powerUpInstructionsShouldMatchCoinDefinitions() {

        List<GameInstructions.Entry> entries =
                GameInstructions.getEntries(
                        InstructionTopic.POWER_UPS
                );

        CoinType[] coinTypes =
                CoinType.values();

        assertEquals(
                coinTypes.length,
                entries.size()
        );

        for (int index = 0;
             index < coinTypes.length;
             index++) {

            CoinType type =
                    coinTypes[index];

            GameInstructions.Entry entry =
                    entries.get(index);

            assertTrue(
                    entry.title().contains(
                            "+" + type.getPoints() + " points"
                    )
            );

            assertEquals(
                    type.getImagePath(),
                    entry.imagePath()
            );
        }
    }

    // Test 10
    @Test
    void powerUpDescriptionsShouldExplainActualEffects() {

        List<GameInstructions.Entry> entries =
                GameInstructions.getEntries(
                        InstructionTopic.POWER_UPS
                );

        GameInstructions.Entry rainbow =
                entries.stream()
                        .filter(entry ->
                                entry.title().startsWith("Rainbow"))
                        .findFirst()
                        .orElseThrow();

        GameInstructions.Entry blue =
                entries.stream()
                        .filter(entry ->
                                entry.title().startsWith("Blue"))
                        .findFirst()
                        .orElseThrow();

        GameInstructions.Entry silver =
                entries.stream()
                        .filter(entry ->
                                entry.title().startsWith("Silver"))
                        .findFirst()
                        .orElseThrow();

        assertTrue(
                rainbow.description().contains(
                        String.valueOf(
                                CoinType.RAINBOW_SPEED_BONUS
                        )
                )
        );

        assertTrue(
                rainbow.description().contains(
                        "next coin collection"
                )
        );

        assertTrue(
                blue.description().contains("border wrapping")
        );

        assertTrue(
                silver.description().contains("obstacles")
        );
    }

    // Test 11
    @Test
    void rulesShouldDescribeGameplayRestrictions() {

        List<String> titles =
                GameInstructions
                        .getEntries(InstructionTopic.RULES)
                        .stream()
                        .map(GameInstructions.Entry::title)
                        .toList();

        assertEquals(
                List.of(
                        "Collect Coins",
                        "Avoid Self-Collision",
                        "Avoid Obstacles",
                        "Watch the Boundaries",
                        "Direction Restrictions",
                        "Adventure Completion",
                        "Endless Completion"
                ),
                titles
        );
    }

    // Test 12
    @Test
    void instructionListsShouldBeImmutable() {

        for (InstructionTopic topic
                : InstructionTopic.values()) {

            List<GameInstructions.Entry> entries =
                    GameInstructions.getEntries(topic);

            assertThrows(
                    UnsupportedOperationException.class,
                    () -> entries.add(
                            new GameInstructions.Entry(
                                    "Invalid",
                                    "Invalid entry"
                            )
                    )
            );
        }
    }

    // Test 13
    @Test
    void shouldRejectNullInstructionTopic() {

        assertThrows(
                NullPointerException.class,
                () -> GameInstructions.getEntries(null)
        );
    }
}