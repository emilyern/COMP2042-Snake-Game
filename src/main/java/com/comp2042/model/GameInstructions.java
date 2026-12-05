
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

    // F03 - Immutable instruction entry.

    public record Entry(
            String title,
            String description,
            String imagePath) {

        public Entry(
                String title,
                String description) {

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
                        "Start the game and control the snake's movement. "
                                + "Use the arrow keys to navigate between "
                                + "buttons when an end screen is displayed."
                ),

                new Entry(
                        "P",
                        "Pause or resume the current game."
                ),

                new Entry(
                        "TAB",
                        "Restart the current game using the same "
                                + "configuration outside an end screen. "
                                + "On an end screen, use TAB or Shift + TAB "
                                + "to navigate between buttons."
                ),

                // F04 - Keyboard activation of end-screen buttons.

                new Entry(
                        "Enter / Space",
                        "Activate the selected button when a Game Over "
                                + "or Victory screen is displayed."
                ),

                new Entry(
                        "F11",
                        "Toggle fullscreen mode during gameplay."
                ),

                new Entry(
                        "+ / -",
                        "Enter or leave fullscreen mode during gameplay."
                ),

                new Entry(
                        "ESC",
                        "Exit fullscreen or return to the main menu "
                                + "during gameplay. Use the Main Menu "
                                + "button when an end screen is displayed."
                )
        );
    }

    // =====================================================
    // Game modes
    // =====================================================

    private static List<Entry> gameModes() {

        List<Entry> entries = new ArrayList<>();

        // F07 - Adventure Mode overview.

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

        // F07 - Generate instructions from level definitions.

        entries.addAll(adventureLevelEntries());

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

        // F04/F07 - Explain Adventure victory navigation.

        entries.add(
                new Entry(
                        "Level Completion",
                        "Collect the required number of coins to display "
                                + "the YOU WIN! screen. Continue to the next level "
                                + "when available, replay the completed level, "
                                + "return to Level Selection or return to "
                                + "the main menu."
                )
        );

        // F04 - Explain Adventure defeat navigation.

        entries.add(
                new Entry(
                        "Adventure Game Over",
                        "When the snake dies, the Game Over screen displays "
                                + "your final score and collected coins. "
                                + "Choose Retry Level to restart the current level, "
                                + "Level Selection to choose an unlocked level, "
                                + "or Main Menu to exit gameplay. "
                                + "Losing does not unlock the next level "
                                + "or remove previously unlocked levels."
                )
        );

        entries.add(
                new Entry(
                        "Adventure Completion",
                        "Complete the final level to finish Adventure Mode."
                )
        );

        // Existing Endless Mode instructions.

        entries.add(
                new Entry(
                        "Endless Mode",
                        "Survive as long as possible and achieve "
                                + "the highest possible score. "
                                + "Gameplay ends after a collision "
                                + "or when no growth space remains."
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

        // F04 - Explain Endless defeat and replay.

        entries.add(
                new Entry(
                        "Endless Game Over",
                        "After a fatal collision, the Game Over screen "
                                + "displays your selected difficulty, "
                                + "final score and collected coins. "
                                + "Choose Play Again to restart with the same "
                                + "difficulty or Main Menu to exit gameplay."
                )
        );

        // F04 - Explain Endless victory.

        entries.add(
                new Entry(
                        "Endless Victory",
                        "Fulfil the Endless Mode completion condition "
                                + "to display the YOU WIN! screen. "
                                + "Review your final score, collected coins "
                                + "and selected difficulty. "
                                + "Choose Play Again or Main Menu."
                )
        );

        return List.copyOf(entries);
    }

    // =====================================================
    // Adventure level instructions
    // =====================================================

    // F07 - Use the repository as the source of level data.

    private static List<Entry> adventureLevelEntries() {

        List<Entry> entries = new ArrayList<>();

        int levelNumber = 1;

        while (true) {

            LevelConfig level =
                    LevelRepository.getLevel(levelNumber);

            entries.add(
                    adventureLevelEntry(level)
            );

            if (LevelRepository.isFinalLevel(levelNumber)) {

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
    // Power-ups
    // =====================================================

    private static List<Entry> powerUps() {

        return Arrays.stream(CoinType.values())
                .map(GameInstructions::coinEntry)
                .toList();
    }


    private static Entry coinEntry(CoinType coinType) {

        String name = switch (coinType) {

            case NORMAL -> "Normal Coin";

            case GOLD -> "Gold Coin";

            case RAINBOW -> "Rainbow Coin";

            case BLUE -> "Blue Coin";

            case SILVER -> "Silver Coin";

            case SHIELD -> "Shield Coin (S)";

            case SLOW_MOTION -> "Slow Motion Coin (M)";
        };

        String description = switch (coinType) {

            case NORMAL ->
                    "Grows the snake and increases the score.";

            case GOLD ->
                    "Awards more score points than a normal coin.";

            case RAINBOW ->
                    "Increases the movement rate by "
                            + CoinType.RAINBOW_SPEED_BONUS
                            + " for 6 seconds.";

            case BLUE ->
                    "Enables border wrapping for 8 seconds.";

            case SILVER ->
                    "Generates additional obstacles when "
                            + "space is available on the board.";

            case SHIELD ->
                    "Protects against one fatal collision "
                            + "for up to 10 seconds. After absorbing "
                            + "a collision, the player has a brief "
                            + "opportunity to change direction.";

            case SLOW_MOTION ->
                    "Reduces the base movement rate by 35% "
                            + "for 8 seconds.";
        };

        String title =
                name + " — +" + coinType.getPoints() + " points";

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
                                + "snake's body ends the game."
                ),

                new Entry(
                        "Avoid Obstacles",
                        "Colliding with an obstacle ends the game."
                ),

                new Entry(
                        "Watch the Boundaries",
                        "Crossing a board boundary ends the game "
                                + "when border wrapping is disabled."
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
                                + "your score until a collision "
                                + "or complete board occupancy. "
                                + "Successful completion displays "
                                + "the YOU WIN! screen."
                ),

                // F04 - Explain final statistics.

                new Entry(
                        "Game Over Screen",
                        "A fatal collision displays an in-game Game Over "
                                + "screen containing your final score "
                                + "and collected coins."
                ),

                // F04 - Distinguish placement failure from victory.

                new Entry(
                        "Placement Exhaustion",
                        "If no available space remains for another coin "
                                + "before the required objective is completed, "
                                + "the game displays GAME ENDED instead "
                                + "of declaring a victory."
                ),

                // F04 - Explain interaction with result overlays.

                new Entry(
                        "End Screen Navigation",
                        "Gameplay stops when an end screen is displayed. "
                                + "Use the mouse, arrow keys, TAB or Shift + TAB "
                                + "to select a button. "
                                + "Press Enter or Space to activate "
                                + "the selected button."
                )
        );
    }
}
