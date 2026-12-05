
package com.comp2042.model;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;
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

    // =====================================================
    // F03 - Existing instruction tests
    // =====================================================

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

    // Test 4 - Updated for F04.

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
                        "Enter / Space",
                        "F11",
                        "+ / -",
                        "ESC"
                ),
                controls
        );
    }

    // Test 5 - Updated for F04.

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

        String tabDescription =
                findEntry(
                        InstructionTopic.CONTROLS,
                        "TAB"
                ).description();

        assertTrue(
                tabDescription.contains("Restart")
        );

        assertTrue(
                tabDescription.contains(
                        "outside an end screen"
                )
        );

        assertTrue(
                tabDescription.contains(
                        "navigate between buttons"
                )
        );

        assertTrue(
                findEntry(
                        InstructionTopic.CONTROLS,
                        "Enter / Space"
                ).description().contains(
                        "Activate the selected button"
                )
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
    void adventureInstructionsShouldDescribeProgressiveLevels() {

        GameInstructions.Entry adventure =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Adventure Mode"
                );

        assertTrue(
                adventure.description().contains(
                        "progressive levels"
                )
        );

        assertTrue(
                adventure.description().contains(
                        "required number of coins"
                )
        );

        assertTrue(
                adventure.description().contains("unlock")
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
                            String.valueOf(difficulty.getSpeed())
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
                blue.description().contains(
                        "border wrapping"
                )
        );

        assertTrue(
                silver.description().contains("obstacles")
        );
    }

    // Test 11 - Updated for F04.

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
                        "Endless Completion",
                        "Game Over Screen",
                        "Placement Exhaustion",
                        "End Screen Navigation"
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

    // =====================================================
    // F07 - Adventure Mode Level System
    // =====================================================

    // Test 14

    @Test
    void shouldDisplayAllFiveAdventureLevels() {

        List<GameInstructions.Entry> levelEntries =
                GameInstructions
                        .getEntries(InstructionTopic.GAME_MODES)
                        .stream()
                        .filter(entry ->
                                entry.title().matches(
                                        "Level \\d+ - .+"
                                ))
                        .toList();

        assertEquals(
                5,
                levelEntries.size()
        );

        for (int index = 0;
             index < levelEntries.size();
             index++) {

            assertTrue(
                    levelEntries.get(index)
                            .title()
                            .startsWith(
                                    "Level " + (index + 1) + " - "
                            )
            );
        }
    }

    // Test 15

    @Test
    void adventureLevelInstructionsShouldMatchRepository() {

        int[] expectedTargets = {
                10,
                20,
                30,
                40,
                50
        };

        for (int levelNumber = 1;
             levelNumber <= expectedTargets.length;
             levelNumber++) {

            LevelConfig level =
                    LevelRepository.getLevel(levelNumber);

            String expectedTitle =
                    "Level "
                            + level.levelNumber()
                            + " - "
                            + level.name();

            GameInstructions.Entry entry =
                    findEntry(
                            InstructionTopic.GAME_MODES,
                            expectedTitle
                    );

            assertEquals(
                    expectedTargets[levelNumber - 1],
                    level.coinTarget()
            );

            assertEquals(
                    "Collect "
                            + level.coinTarget()
                            + " coins to complete this level.",
                    entry.description()
            );
        }
    }

    // Test 16

    @Test
    void shouldExplainLevelUnlockingAndSelection() {

        GameInstructions.Entry entry =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Level Progression"
                );

        assertTrue(
                entry.description().contains(
                        "unlock the next level"
                )
        );

        assertTrue(
                entry.description().contains(
                        "level selection screen"
                )
        );
    }

    // Test 17

    @Test
    void shouldExplainCoinObjectivesIndependentlyOfScore() {

        GameInstructions.Entry entry =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Coin Objectives"
                );

        assertTrue(
                entry.description().contains(
                        "counts as one coin"
                )
        );

        assertTrue(
                entry.description().contains(
                        "score value"
                )
        );

        assertTrue(
                entry.description().contains(
                        "power-up effect"
                )
        );
    }

    // Test 18 - Extended for F04.

    @Test
    void shouldExplainLevelAndAdventureCompletion() {

        GameInstructions.Entry levelCompletion =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Level Completion"
                );

        GameInstructions.Entry adventureCompletion =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Adventure Completion"
                );

        assertTrue(
                levelCompletion.description().contains(
                        "YOU WIN!"
                )
        );

        assertTrue(
                levelCompletion.description().contains(
                        "next level"
                )
        );

        assertTrue(
                levelCompletion.description().contains(
                        "replay the completed level"
                )
        );

        assertTrue(
                levelCompletion.description().contains(
                        "Level Selection"
                )
        );

        assertTrue(
                levelCompletion.description().contains(
                        "main menu"
                )
        );

        assertTrue(
                adventureCompletion.description().contains(
                        "final level"
                )
        );

        assertTrue(
                adventureCompletion.description().contains(
                        "finish Adventure Mode"
                )
        );
    }

    // Test 19

    @Test
    void adventureRulesShouldExplainCoinBasedCompletion() {

        GameInstructions.Entry collectCoins =
                findEntry(
                        InstructionTopic.RULES,
                        "Collect Coins"
                );

        GameInstructions.Entry completion =
                findEntry(
                        InstructionTopic.RULES,
                        "Adventure Completion"
                );

        assertTrue(
                collectCoins.description().contains(
                        "each collected coin contributes one"
                )
        );

        assertTrue(
                completion.description().contains(
                        "required coin objective"
                )
        );

        assertTrue(
                completion.description().contains(
                        "win the current level"
                )
        );

        assertTrue(
                completion.description().contains(
                        "final level"
                )
        );
    }

    // =====================================================
    // F04 - Game Over and Victory Screen instructions
    // =====================================================

    // Test 20 - Adventure defeat navigation.

    @Test
    void shouldExplainAdventureGameOverNavigation() {

        String description =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Adventure Game Over"
                ).description();

        assertAll(
                () -> assertTrue(
                        description.contains("Retry Level")
                ),

                () -> assertTrue(
                        description.contains(
                                "restart the current level"
                        )
                ),

                () -> assertTrue(
                        description.contains("Level Selection")
                ),

                () -> assertTrue(
                        description.contains("Main Menu")
                ),

                () -> assertTrue(
                        description.contains(
                                "does not unlock the next level"
                        )
                ),

                () -> assertTrue(
                        description.contains(
                                "or remove previously unlocked levels"
                        )
                )
        );
    }

    // Test 21 - Endless defeat navigation.

    @Test
    void shouldExplainEndlessGameOverNavigation() {

        String description =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Endless Game Over"
                ).description();

        assertAll(
                () -> assertTrue(
                        description.contains("Play Again")
                ),

                () -> assertTrue(
                        description.contains("same difficulty")
                ),

                () -> assertTrue(
                        description.contains(
                                "selected difficulty"
                        )
                ),

                () -> assertTrue(
                        description.contains("Main Menu")
                )
        );
    }

    // Test 22 - Endless victory instructions.

    @Test
    void shouldExplainEndlessVictoryNavigation() {

        String description =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Endless Victory"
                ).description();

        assertAll(
                () -> assertTrue(
                        description.contains("YOU WIN!")
                ),

                () -> assertTrue(
                        description.contains(
                                "completion condition"
                        )
                ),

                () -> assertTrue(
                        description.contains("Play Again")
                ),

                () -> assertTrue(
                        description.contains("Main Menu")
                ),

                () -> assertTrue(
                        description.contains(
                                "selected difficulty"
                        )
                )
        );
    }

    // Test 23 - Placement exhaustion is not a victory.

    @Test
    void shouldExplainPlacementExhaustionAsSeparateOutcome() {

        String description =
                findEntry(
                        InstructionTopic.RULES,
                        "Placement Exhaustion"
                ).description();

        assertAll(
                () -> assertTrue(
                        description.contains(
                                "another coin cannot be placed"
                        )
                ),

                () -> assertTrue(
                        description.contains("GAME ENDED")
                ),

                () -> assertTrue(
                        description.contains(
                                "not counted as a victory"
                        )
                )
        );
    }

    // Test 24 - Final statistics.

    @Test
    void shouldExplainFinalScoreAndCollectedCoins() {

        String adventureDescription =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Adventure Game Over"
                ).description();

        String endlessDescription =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Endless Game Over"
                ).description();

        String victoryDescription =
                findEntry(
                        InstructionTopic.GAME_MODES,
                        "Endless Victory"
                ).description();

        String ruleDescription =
                findEntry(
                        InstructionTopic.RULES,
                        "Game Over Screen"
                ).description();

        for (String description : List.of(
                adventureDescription,
                endlessDescription,
                victoryDescription,
                ruleDescription)) {

            assertTrue(
                    description.contains("final score")
            );

            assertTrue(
                    description.contains("collected coins")
            );
        }
    }

    // Test 25 - Keyboard navigation.

    @Test
    void shouldExplainEndScreenKeyboardNavigation() {

        String tabDescription =
                findEntry(
                        InstructionTopic.CONTROLS,
                        "TAB"
                ).description();

        String arrowDescription =
                findEntry(
                        InstructionTopic.CONTROLS,
                        "Arrow Keys"
                ).description();

        String activationDescription =
                findEntry(
                        InstructionTopic.CONTROLS,
                        "Enter / Space"
                ).description();

        String navigationDescription =
                findEntry(
                        InstructionTopic.RULES,
                        "End Screen Navigation"
                ).description();

        assertAll(
                () -> assertTrue(
                        tabDescription.contains("Shift + TAB")
                ),

                () -> assertTrue(
                        tabDescription.contains(
                                "navigate between buttons"
                        )
                ),

                () -> assertTrue(
                        arrowDescription.contains(
                                "navigate between buttons"
                        )
                ),

                () -> assertTrue(
                        activationDescription.contains(
                                "Activate the selected button"
                        )
                ),

                () -> assertTrue(
                        navigationDescription.contains(
                                "Gameplay stops"
                        )
                ),

                () -> assertTrue(
                        navigationDescription.contains("mouse")
                ),

                () -> assertTrue(
                        navigationDescription.contains("arrow keys")
                ),

                () -> assertTrue(
                        navigationDescription.contains("Shift + TAB")
                ),

                () -> assertTrue(
                        navigationDescription.contains("Enter or Space")
                )
        );
    }
}
