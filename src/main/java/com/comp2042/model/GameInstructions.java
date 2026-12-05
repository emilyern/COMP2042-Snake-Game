package com.comp2042.model;

import com.comp2042.model.powerup.CoinType;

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
                        "Pause or resume the current game."
                ),

                new Entry(
                        "TAB",
                        "Restart the current game using the same configuration."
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

        return List.of(

                new Entry(
                        "Adventure Mode",
                        "Collect "
                                + GameConfig.DEFAULT_ADVENTURE_TARGET
                                + " coins to complete the current challenge."
                ),

                new Entry(
                        "Endless Mode",
                        "Survive as long as possible and achieve "
                                + "the highest possible score. "
                                + "Gameplay ends after a collision "
                                + "or when no growth space remains."
                ),

                difficultyEntry(
                        "Easy",
                        Difficulty.EASY
                ),

                difficultyEntry(
                        "Normal",
                        Difficulty.NORMAL
                ),

                difficultyEntry(
                        "Hard",
                        Difficulty.HARD
                )
        );
    }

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
        };

        String description = switch (coinType) {

            case NORMAL ->
                    "Grows the snake and increases the score.";

            case GOLD ->
                    "Awards more score points than a normal coin.";

            case RAINBOW ->
                    "Increases the movement rate by "
                            + CoinType.RAINBOW_SPEED_BONUS
                            + " until the next coin collection or restart.";

            case BLUE ->
                    "Enables border wrapping until the next "
                            + "coin collection or restart.";

            case SILVER ->
                    "Generates additional obstacles when "
                            + "space is available on the board.";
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
                                + "and grow the snake."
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
                                + "to win the current challenge."
                ),

                new Entry(
                        "Endless Completion",
                        "Continue collecting coins and increasing "
                                + "your score until a collision "
                                + "or complete board occupancy."
                )
        );
    }
}