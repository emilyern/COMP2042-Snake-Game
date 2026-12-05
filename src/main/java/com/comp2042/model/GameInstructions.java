
package com.comp2042.model;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.powerup.CoinType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class GameInstructions {

    private GameInstructions() {
    }

    public record Entry(
            String title,
            String description,
            String imagePath) {

        public Entry(String title, String description) {

            this(title, description, null);
        }
    }

    public static InstructionTopic defaultTopic() {

        return InstructionTopic.CONTROLS;
    }

    public static List<Entry> getEntries(
            InstructionTopic topic) {

        Objects.requireNonNull(
                topic,
                "Instruction topic must not be null"
        );

        return switch (topic) {

            case CONTROLS -> controls();

            case GAME_MODES -> gameModes();

            case POWER_UPS -> powerUps();

            case RULES -> rules();
        };
    }

    // =====================================================
    // Controls
    // =====================================================

    private static List<Entry> controls() {

        return List.of(

                new Entry(
                        "Arrow Keys",
                        "Start the game and control the snake's movement."
                ),

                new Entry(
                        "P",
                        "Pause or resume the current game. "
                                + "All active power-up and recovery "
                                + "countdowns freeze while paused."
                ),

                new Entry(
                        "TAB",
                        "Restart the current game using the same "
                                + "configuration. On an end screen, "
                                + "use TAB or Shift+TAB to navigate "
                                + "between buttons."
                ),

                new Entry(
                        "Enter / Space",
                        "Activate the selected button "
                                + "on an end screen."
                ),

                new Entry(
                        "F11",
                        "Toggle fullscreen mode."
                ),

                new Entry(
                        "+ / -",
                        "Enter or leave fullscreen mode."
                ),

                new Entry(
                        "ESC",
                        "Exit fullscreen or return to the main menu."
                )
        );
    }

    // =====================================================
    // Game modes
    // =====================================================

    private static List<Entry> gameModes() {

        List<Entry> entries =
                new ArrayList<>();

        entries.add(
                new Entry(
                        "Adventure Mode",
                        "Complete progressive levels by collecting "
                                + "the required number of coins. "
                                + "Begin with the first level and unlock "
                                + "the remaining levels through successful "
                                + "completion."
                )
        );

        entries.addAll(
                adventureLevelEntries()
        );

        entries.add(
                new Entry(
                        "Level Progression",
                        "Complete the current level to unlock the next level. "
                                + "Unlocked levels can be selected from "
                                + "the Adventure level selection screen."
                )
        );

        entries.add(
                new Entry(
                        "Coin Objectives",
                        "Every collected coin counts as one coin towards "
                                + "the level objective, regardless of its "
                                + "score value or power-up effect."
                )
        );

        entries.add(
                new Entry(
                        "Level Completion",
                        "Collect the required number of coins to display "
                                + "the YOU WIN! screen. Continue to the next "
                                + "level or return to the main menu."
                )
        );

        entries.add(
                new Entry(
                        "Adventure Completion",
                        "Complete the final level to finish Adventure Mode."
                )
        );

        entries.add(
                new Entry(
                        "Adventure Game Over",
                        "After a fatal collision, retry the current level, "
                                + "return to the level selection screen "
                                + "or return to the main menu."
                )
        );

        entries.add(
                new Entry(
                        "Endless Mode",
                        "Survive as long as possible and achieve "
                                + "the highest possible score. "
                                + "Gameplay ends after an unprotected collision "
                                + "or when no growth space remains."
                )
        );

        entries.add(
                new Entry(
                        "Endless Game Over",
                        "After a fatal collision, select Play Again "
                                + "to restart with the same difficulty "
                                + "or return to the main menu."
                )
        );

        entries.add(
                new Entry(
                        "Endless Victory",
                        "Complete the board to display the YOU WIN! "
                                + "screen. Select Play Again to restart "
                                + "or return to the main menu."
                )
        );

        entries.add(
                difficultyEntry(
                        "Easy",
                        Difficulty.EASY
                )
        );

        entries.add(
                difficultyEntry(
                        "Normal",
                        Difficulty.NORMAL
                )
        );

        entries.add(
                difficultyEntry(
                        "Hard",
                        Difficulty.HARD
                )
        );

        return List.copyOf(entries);
    }

    // =====================================================
    // Adventure level instructions
    // =====================================================

    private static List<Entry> adventureLevelEntries() {

        List<Entry> entries =
                new ArrayList<>();

        int levelNumber = 1;

        while (true) {

            LevelConfig level =
                    LevelRepository.getLevel(
                            levelNumber
                    );

            entries.add(
                    adventureLevelEntry(level)
            );

            if (LevelRepository.isFinalLevel(
                    levelNumber)) {

                break;
            }

            levelNumber++;
        }

        return List.copyOf(entries);
    }

    private static Entry adventureLevelEntry(
            LevelConfig level) {

        String title =
                "Level "
                        + level.levelNumber()
                        + " - "
                        + level.name();

        String description =
                "Collect "
                        + level.coinTarget()
                        + " coins to complete this level.";

        return new Entry(
                title,
                description
        );
    }

    // =====================================================
    // Endless difficulty instructions
    // =====================================================

    private static Entry difficultyEntry(
            String title,
            Difficulty difficulty) {

        String borderDescription =
                difficulty.isNoBorder()
                        ? "Border wrapping enabled."
                        : "Solid board boundaries by default.";

        String description =
                "Endless Mode. Base movement rate: "
                        + difficulty.getSpeed()
                        + " moves per second. "
                        + borderDescription;

        return new Entry(
                title,
                description
        );
    }

    // =====================================================
    // F06 - Power-up instructions
    // =====================================================

    private static List<Entry> powerUps() {

        return Arrays.stream(
                        CoinType.values()
                )
                .map(GameInstructions::coinEntry)
                .toList();
    }


    private static Entry coinEntry(
            CoinType coinType) {

        String name = switch (coinType) {

            case NORMAL -> "Normal Coin";

            case GOLD -> "Gold Coin";

            case RAINBOW -> "Rainbow Coin";

            case BLUE -> "Blue Coin (Ghost)";

            case SILVER -> "Silver Coin";

            case SHIELD -> "Shield Coin (Green)";

            case SLOW_MOTION -> "Slow Motion Coin (Purple)";
        };

        String description = switch (coinType) {

            case NORMAL ->
                    "Grows the snake and increases the score. "
                            + "Does not cancel active power-ups.";

            case GOLD ->
                    "Awards more score points than a normal coin. "
                            + "Awards 15 points per collection. "
                            + "Does not cancel active power-ups.";

            case RAINBOW ->
                    "Increases the movement rate by "
                            + CoinType.RAINBOW_SPEED_BONUS
                            + " for 6 seconds. Collecting another "
                            + "Rainbow Coin refreshes its duration. "
                            + "Replaces Slow Motion if active.";

            case BLUE ->
                    "Enables border wrapping for 8 seconds. "
                            + "The snake can cross board boundaries "
                            + "and emerge on the opposite side. "
                            + "Does not protect against obstacles "
                            + "or self-collision. Collecting another "
                            + "Blue Coin refreshes its duration.";

            case SILVER ->
                    "Generates additional obstacles when "
                            + "space is available on the board. "
                            + "Only appears when no obstacles "
                            + "are currently present.";

            case SHIELD ->
                    "Identified by its green colour. Protects against "
                            + "one fatal collision for up to 10 seconds. "
                            + "Protection is consumed on impact. "
                            + "A 750 ms recovery window allows the "
                            + "player to select a safe direction. "
                            + "Collecting another Shield Coin "
                            + "refreshes its duration without "
                            + "stacking protection.";

            case SLOW_MOTION ->
                    "Identified by its purple colour. Reduces the "
                            + "base movement rate by 35% for 8 seconds. "
                            + "Collecting another Slow Motion Coin "
                            + "refreshes its duration without stacking "
                            + "the speed reduction. "
                            + "Replaces Rainbow if active.";
        };

        String title =
                name + " — +" + coinType.getPoints()
                        + " points";

        return new Entry(
                title,
                description,
                coinType.getImagePath()
        );
    }


    // =====================================================
    // General gameplay rules
    // =====================================================

    private static List<Entry> rules() {

        return List.of(

                new Entry(
                        "Collect Coins",
                        "Collect coins to increase your score "
                                + "and grow the snake. In Adventure Mode, "
                                + "each collected coin contributes one "
                                + "towards the current level objective."
                ),

                new Entry(
                        "Avoid Self-Collision",
                        "Colliding with occupied parts of the "
                                + "snake's body ends the game unless "
                                + "an active Shield prevents the collision."
                ),

                new Entry(
                        "Avoid Obstacles",
                        "Colliding with an obstacle ends the game "
                                + "unless an active Shield absorbs "
                                + "the collision."
                ),

                new Entry(
                        "Watch the Boundaries",
                        "Crossing a board boundary ends the game "
                                + "when border wrapping is disabled, "
                                + "unless an active Shield absorbs "
                                + "the collision."
                ),

                new Entry(
                        "Direction Restrictions",
                        "The snake cannot immediately reverse "
                                + "its direction."
                ),

                new Entry(
                        "Adventure Completion",
                        "Complete the required coin objective "
                                + "to win the current level. Complete "
                                + "the final level to finish Adventure Mode."
                ),

                new Entry(
                        "Endless Completion",
                        "Continue collecting coins and increasing "
                                + "your score until an unprotected collision "
                                + "or complete board occupancy."
                ),

                new Entry(
                        "Game Over Screen",
                        "The game over screen displays your final score "
                                + "and collected coin count. Restart or "
                                + "return to the main menu."
                ),

                new Entry(
                        "Placement Exhaustion",
                        "If no available space remains for another coin "
                                + "before the required objective is completed, "
                                + "the game displays GAME ENDED instead "
                                + "of declaring a victory."
                ),

                new Entry(
                        "End Screen Navigation",
                        "Use TAB or Shift+TAB to navigate between buttons. "
                                + "Press Enter or Space to activate "
                                + "the selected button."
                ),

                // F06 - Timed power-up rules.

                new Entry(
                        "Power-Up Timing",
                        "Timed power-ups count down during active gameplay. "
                                + "Pause freezes their remaining durations "
                                + "and resume continues the countdown. "
                                + "Normal and Gold Coins do not cancel "
                                + "active effects."
                ),

                new Entry(
                        "Power-Up Interactions",
                        "Rainbow and Slow Motion cannot be active "
                                + "at the same time. Collecting either "
                                + "replaces the other. Shield and Ghost "
                                + "can coexist with either speed effect. "
                                + "Repeated collection refreshes duration "
                                + "without stacking the effect."
                ),

                new Entry(
                        "Power-Up HUD",
                        "Active power-ups appear below the gameplay board. "
                                + "Each card displays the effect name, "
                                + "remaining time and progress bar. "
                                + "Expired or consumed effects disappear "
                                + "automatically."
                ),

                new Entry(
                        "Shield Recovery",
                        "Shield prevents one fatal collision without "
                                + "moving the snake into an invalid cell. "
                                + "Movement is suspended for at least "
                                + "750 ms of active gameplay time. "
                                + "Choose a safe direction before "
                                + "movement resumes."
                ),

                new Entry(
                        "Power-Up Availability",
                        "When power-ups are disabled, only Normal Coins "
                                + "appear. Silver Coins cannot appear "
                                + "while obstacles already exist."
                ),

                new Entry(
                        "Power-Up Reset",
                        "Restarting the game, completing a level, "
                                + "reaching Game Over or Victory, "
                                + "or leaving the gameplay session "
                                + "clears all active power-ups. "
                                + "Effects never carry into the next level."
                )
        );
    }
}
