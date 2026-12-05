
package com.comp2042.model;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class GameInstructionsTest {

    // =====================================================
    // Test helpers
    // =====================================================

    private GameInstructions.Entry findEntry(
            InstructionTopic topic,
            String title) {

        return GameInstructions.getEntries(topic)
                .stream()
                .filter(entry ->
                        entry.title().equals(title))
                .findFirst()
                .orElseThrow();
    }

    private GameInstructions.Entry findCoinEntry(
            String name) {

        return GameInstructions
                .getEntries(InstructionTopic.POWER_UPS)
                .stream()
                .filter(entry ->
                        entry.title().startsWith(name))
                .findFirst()
                .orElseThrow();
    }

    private List<String> getTitles(
            InstructionTopic topic) {

        return GameInstructions.getEntries(topic)
                .stream()
                .map(GameInstructions.Entry::title)
                .toList();
    }

    private String description(
            InstructionTopic topic,
            String title) {

        return findEntry(topic, title)
                .description()
                .toLowerCase(Locale.ROOT);
    }

    // =====================================================
    // F03 - Main menu and instructions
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

            assertFalse(
                    entries.isEmpty()
            );

            for (GameInstructions.Entry entry
                    : entries) {

                assertFalse(
                        entry.title().isBlank()
                );

                assertFalse(
                        entry.description().isBlank()
                );
            }
        }
    }

    // Test 4

    @Test
    void shouldDescribeAllGameplayControls() {

        List<String> controls =
                getTitles(
                        InstructionTopic.CONTROLS
                );

        assertTrue(
                controls.containsAll(
                        List.of(
                                "Arrow Keys",
                                "P",
                                "TAB",
                                "F11",
                                "+ / -",
                                "ESC"
                        )
                )
        );

        // F04 - End-screen keyboard activation.

        assertTrue(
                controls.stream()
                        .anyMatch(title ->
                                title.contains("Enter")
                                        && title.contains("Space"))
        );
    }

    // Test 5

    @Test
    void controlDescriptionsShouldExplainTheirPurpose() {

        assertTrue(
                description(
                        InstructionTopic.CONTROLS,
                        "Arrow Keys"
                ).contains("movement")
        );

        assertTrue(
                description(
                        InstructionTopic.CONTROLS,
                        "P"
                ).contains("pause or resume")
        );

        assertTrue(
                description(
                        InstructionTopic.CONTROLS,
                        "TAB"
                ).contains("restart")
        );

        assertTrue(
                description(
                        InstructionTopic.CONTROLS,
                        "F11"
                ).contains("fullscreen")
        );

        assertTrue(
                description(
                        InstructionTopic.CONTROLS,
                        "ESC"
                ).contains("main menu")
        );
    }

    // Test 6 - F07 Adventure overview.

    @Test
    void adventureInstructionsShouldDescribeProgressiveLevels() {

        String adventure =
                description(
                        InstructionTopic.GAME_MODES,
                        "Adventure Mode"
                );

        assertTrue(
                adventure.contains(
                        "progressive levels"
                )
        );

        assertTrue(
                adventure.contains(
                        "required number of coins"
                )
        );

        assertTrue(
                adventure.contains("unlock")
        );
    }

    // Test 7

    @Test
    void endlessInstructionsShouldDescribeSurvivalGameplay() {

        String endless =
                description(
                        InstructionTopic.GAME_MODES,
                        "Endless Mode"
                );

        assertTrue(
                endless.contains("score")
        );

        assertTrue(
                endless.contains("collision")
        );

        assertTrue(
                endless.contains(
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

    // Test 9 - Match all registered coin definitions.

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
                            "+" + type.getPoints()
                                    + " points"
                    )
            );

            assertEquals(
                    type.getImagePath(),
                    entry.imagePath()
            );
        }
    }

    // =====================================================
    // F06 - Updated power-up instructions
    // =====================================================

    // Test 10 - Timed effect descriptions.

    @Test
    void powerUpDescriptionsShouldExplainActualEffects() {

        List<GameInstructions.Entry> entries =
                GameInstructions.getEntries(
                        InstructionTopic.POWER_UPS
                );

        GameInstructions.Entry normal =
                findCoinEntry("Normal");

        GameInstructions.Entry gold =
                findCoinEntry("Gold");

        GameInstructions.Entry rainbow =
                findCoinEntry("Rainbow");

        GameInstructions.Entry blue =
                findCoinEntry("Blue");

        GameInstructions.Entry silver =
                findCoinEntry("Silver");

        GameInstructions.Entry shield =
                findCoinEntry("Shield");

        GameInstructions.Entry slowMotion =
                findCoinEntry("Slow Motion");

        assertAll(

                // Seven registered coin types.

                () -> assertEquals(
                        7,
                        entries.size(),
                        "All seven coin types must be described"
                ),

                // Normal and Gold.

                () -> assertTrue(
                        normal.description().contains(
                                "score"
                        ),
                        "Normal Coin must describe scoring"
                ),

                () -> assertTrue(
                        gold.description().contains(
                                "more score points"
                        ),
                        "Gold Coin must describe bonus scoring"
                ),

                // Rainbow.

                () -> assertTrue(
                        rainbow.description().contains(
                                String.valueOf(
                                        CoinType.RAINBOW_SPEED_BONUS
                                )
                        ),
                        "Rainbow must describe its speed bonus"
                ),

                () -> assertTrue(
                        rainbow.description().contains(
                                "6 seconds"
                        ),
                        "Rainbow must describe its timed duration"
                ),

                () -> assertFalse(
                        rainbow.description().contains(
                                "next coin collection"
                        ),
                        "Rainbow no longer expires on collection"
                ),

                // Blue / Ghost.

                () -> assertTrue(
                        blue.description().contains(
                                "border wrapping"
                        ),
                        "Blue must describe border wrapping"
                ),

                () -> assertTrue(
                        blue.description().contains(
                                "8 seconds"
                        ),
                        "Blue must describe its timed duration"
                ),

                // Silver.

                () -> assertTrue(
                        silver.description().contains(
                                "obstacles"
                        ),
                        "Silver must describe obstacle generation"
                ),

                // Shield.

                () -> assertTrue(
                        shield.description().contains(
                                "one fatal collision"
                        ),
                        "Shield must describe single-hit protection"
                ),

                () -> assertTrue(
                        shield.description().contains(
                                "10 seconds"
                        ),
                        "Shield must describe its timed duration"
                ),

                // Slow Motion.

                () -> assertTrue(
                        slowMotion.description().contains(
                                "35%"
                        ),
                        "Slow Motion must describe speed reduction"
                ),

                () -> assertTrue(
                        slowMotion.description().contains(
                                "8 seconds"
                        ),
                        "Slow Motion must describe its timed duration"
                )
        );
    }

    // Test 11

    @Test
    void rulesShouldDescribeGameplayRestrictions() {

        List<String> titles =
                getTitles(
                        InstructionTopic.RULES
                );

        assertTrue(
                titles.containsAll(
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
                        )
                )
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
                        .getEntries(
                                InstructionTopic.GAME_MODES
                        )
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
                                    "Level "
                                            + (index + 1)
                                            + " - "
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
                    LevelRepository.getLevel(
                            levelNumber
                    );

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

        String progression =
                description(
                        InstructionTopic.GAME_MODES,
                        "Level Progression"
                );

        assertTrue(
                progression.contains(
                        "unlock the next level"
                )
        );

        assertTrue(
                progression.contains(
                        "level selection screen"
                )
        );
    }

    // Test 17

    @Test
    void shouldExplainCoinObjectivesIndependentlyOfScore() {

        String objectives =
                description(
                        InstructionTopic.GAME_MODES,
                        "Coin Objectives"
                );

        assertTrue(
                objectives.contains(
                        "counts as one coin"
                )
        );

        assertTrue(
                objectives.contains(
                        "score value"
                )
        );

        assertTrue(
                objectives.contains(
                        "power-up effect"
                )
        );
    }

    // Test 18

    @Test
    void shouldExplainLevelAndAdventureCompletion() {

        String levelCompletion =
                description(
                        InstructionTopic.GAME_MODES,
                        "Level Completion"
                );

        String adventureCompletion =
                description(
                        InstructionTopic.GAME_MODES,
                        "Adventure Completion"
                );

        assertTrue(
                levelCompletion.contains(
                        "you win!"
                )
        );

        assertTrue(
                levelCompletion.contains(
                        "next level"
                )
        );

        assertTrue(
                levelCompletion.contains(
                        "main menu"
                )
        );

        assertTrue(
                adventureCompletion.contains(
                        "final level"
                )
        );

        assertTrue(
                adventureCompletion.contains(
                        "finish adventure mode"
                )
        );
    }

    // Test 19

    @Test
    void adventureRulesShouldExplainCoinBasedCompletion() {

        String collectCoins =
                description(
                        InstructionTopic.RULES,
                        "Collect Coins"
                );

        String completion =
                description(
                        InstructionTopic.RULES,
                        "Adventure Completion"
                );

        assertTrue(
                collectCoins.contains(
                        "each collected coin contributes one"
                )
        );

        assertTrue(
                completion.contains(
                        "required coin objective"
                )
        );

        assertTrue(
                completion.contains(
                        "win the current level"
                )
        );

        assertTrue(
                completion.contains(
                        "final level"
                )
        );
    }

    // =====================================================
    // F04 - Game Over and Victory Screens
    // =====================================================

    // Test 20 - Adventure Game Over instructions.

    @Test
    void adventureGameOverShouldExplainNavigationOptions() {

        String gameOver =
                description(
                        InstructionTopic.GAME_MODES,
                        "Adventure Game Over"
                );

        assertAll(

                () -> assertTrue(
                        gameOver.contains("retry")
                ),

                () -> assertTrue(
                        gameOver.contains(
                                "level selection"
                        )
                ),

                () -> assertTrue(
                        gameOver.contains(
                                "main menu"
                        )
                )
        );
    }

    // Test 21 - Endless Game Over instructions.

    @Test
    void endlessGameOverShouldExplainReplayOptions() {

        String gameOver =
                description(
                        InstructionTopic.GAME_MODES,
                        "Endless Game Over"
                );

        assertTrue(
                gameOver.contains("play again")
        );

        assertTrue(
                gameOver.contains("main menu")
        );
    }

    // Test 22 - Endless Victory instructions.

    @Test
    void endlessVictoryShouldExplainCompletion() {

        String victory =
                description(
                        InstructionTopic.GAME_MODES,
                        "Endless Victory"
                );

        assertFalse(
                victory.isBlank()
        );

        assertTrue(
                victory.contains("you win")
                        || victory.contains("victory")
                        || victory.contains("win screen")
        );

        assertTrue(
                victory.contains("play again")
        );

        assertTrue(
                victory.contains("main menu")
        );
    }

    // Test 23 - Placement exhaustion is not victory.
    // Verify the GAME ENDED outcome explicitly.

    @Test
    void placementExhaustionShouldExplainGameEndedOutcome() {

        String exhaustion =
                description(
                        InstructionTopic.RULES,
                        "Placement Exhaustion"
                );

        assertAll(

                () -> assertTrue(
                        exhaustion.contains("game ended"),
                        "Must describe the GAME ENDED outcome"
                ),

                () -> assertTrue(
                        exhaustion.contains("coin"),
                        "Must explain coin placement exhaustion"
                ),

                () -> assertTrue(
                        exhaustion.contains("space"),
                        "Must explain unavailable board space"
                ),

                () -> assertTrue(
                        exhaustion.contains("victory"),
                        "Must distinguish exhaustion from victory"
                )
        );
    }

    // Test 24 - Final gameplay statistics.

    @Test
    void gameOverScreenShouldDescribeFinalStatistics() {

        String gameOver =
                description(
                        InstructionTopic.RULES,
                        "Game Over Screen"
                );

        assertTrue(
                gameOver.contains("score")
        );

        assertTrue(
                gameOver.contains("coin")
        );
    }

    // Test 25 - End-screen keyboard navigation.

    @Test
    void endScreenNavigationShouldExplainKeyboardControls() {

        String navigation =
                description(
                        InstructionTopic.RULES,
                        "End Screen Navigation"
                );

        assertAll(

                () -> assertTrue(
                        navigation.contains("tab")
                ),

                () -> assertTrue(
                        navigation.contains("enter")
                ),

                () -> assertTrue(
                        navigation.contains("space")
                )
        );
    }
}
