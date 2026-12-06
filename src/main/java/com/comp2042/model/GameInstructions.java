package com.comp2042.model;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardEntry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Provides the instructional content displayed on the
 * How to Play screen.
 *
 * <p>Instructions are organised into keyboard controls,
 * game modes, power-ups and general gameplay rules.
 * The instructional content is maintained separately
 * from the graphical components responsible for
 * displaying it.</p>
 *
 * <p>Where applicable, instruction values are obtained
 * from existing model definitions. These include
 * Adventure level objectives, difficulty settings,
 * coin scores and leaderboard limits.</p>
 *
 * <p>This class provides instructional information only.
 * It does not enforce gameplay rules or modify the
 * current game session.</p>
 *
 * @see InstructionTopic
 * @see Entry
 * @see CoinType
 * @see Difficulty
 * @see LevelRepository
 */
public final class GameInstructions {

    /**
     * Prevents instantiation of this utility class.
     */
    private GameInstructions() {
    }

    /**
     * Represents an immutable instructional entry.
     *
     * <p>Each entry contains a title, explanatory
     * description and an optional image resource path.
     * Entries can be displayed as instructional cards
     * independently of their underlying content.</p>
     *
     * @param title the heading of the instructional entry
     * @param description the explanatory instructional text
     * @param imagePath the associated image resource path,
     *                  or null when no image is required
     */
    public record Entry(
            String title,
            String description,
            String imagePath) {

        /**
         * Creates an instructional entry without
         * an associated image.
         *
         * @param title the heading of the instructional entry
         * @param description the explanatory instructional text
         */
        public Entry(String title, String description) {
            this(title, description, null);
        }
    }

    /**
     * Returns the instructional topic displayed
     * when the instructions screen is first opened.
     *
     * @return the keyboard controls topic
     */
    public static InstructionTopic defaultTopic() {
        return InstructionTopic.CONTROLS;
    }

    /**
     * Returns the instructional entries associated
     * with the requested topic.
     *
     * <p>The selected topic determines which group
     * of instructions is generated. Returned lists
     * are unmodifiable, preventing callers from
     * altering the instructional collection.</p>
     *
     * @param topic the requested instructional category
     * @return an unmodifiable list of instructional entries
     * @throws NullPointerException if the topic is null
     */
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

            case RULES -> rulesWithAudio();
        };
    }

    // =====================================================
    // Controls
    // =====================================================

    /**
     * Creates the keyboard control instructions.
     *
     * <p>Includes movement using arrow keys and WASD,
     * buffered direction changes, pause and resume,
     * restart, fullscreen controls and keyboard
     * navigation of game outcome screens.</p>
     *
     * @return an unmodifiable list of keyboard instructions
     */
    private static List<Entry> controls() {

        return List.of(

                new Entry(
                        "Arrow Keys",
                        "Start the game and control the snake's "
                                + "movement."
                ),

                // F13 - Alternative movement controls.
                new Entry(
                        "WASD",
                        "Use W to move up, A to move left, "
                                + "S to move down and D to move right. "
                                + "WASD can start gameplay and can "
                                + "be combined with arrow keys."
                ),

                // F13 - Responsive movement buffering.
                new Entry(
                        "Buffered Movement",
                        "Queue up to two valid direction changes "
                                + "before the next movement tick. "
                                + "One direction change is executed "
                                + "per movement tick in input order. "
                                + "Duplicate and reverse directions "
                                + "are ignored. Additional inputs "
                                + "are ignored when the buffer is full."
                ),

                new Entry(
                        "P",
                        "Pause or resume the current game. "
                                + "Active power-up countdowns freeze "
                                + "while gameplay is paused. "
                                + "Buffered directions are preserved "
                                + "and new movement inputs are ignored."
                ),

                new Entry(
                        "TAB",
                        "Restart the current game using the same "
                                + "configuration. Restarting clears "
                                + "all buffered movement inputs. "
                                + "When a game end screen is displayed, "
                                + "use TAB to navigate between buttons."
                ),

                new Entry(
                        "Enter / Space",
                        "Activate the currently focused button "
                                + "on a game end screen."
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

    /**
     * Creates instructions describing the available
     * gameplay modes.
     *
     * <p>Adventure instructions explain level objectives,
     * progression, unlocking and outcome navigation.
     * Endless instructions explain survival, scoring,
     * completion and difficulty selection.</p>
     *
     * <p>Adventure level entries and Endless difficulty
     * entries are generated using their existing
     * configuration definitions.</p>
     *
     * @return an unmodifiable list of game mode instructions
     */
    private static List<Entry> gameModes() {

        List<Entry> entries = new ArrayList<>();

        entries.add(new Entry(
                "Adventure Mode",
                "Complete progressive levels by collecting "
                        + "the required number of coins. "
                        + "Begin with the first level and unlock "
                        + "the remaining levels through "
                        + "successful completion."
        ));

        entries.addAll(adventureLevelEntries());

        entries.add(new Entry(
                "Level Progression",
                "Complete the current level to unlock "
                        + "the next level. Unlocked levels "
                        + "can be selected from the "
                        + "Adventure level selection screen."
        ));

        entries.add(new Entry(
                "Coin Objectives",
                "Every collected coin counts as one coin "
                        + "towards the level objective, "
                        + "regardless of its score value "
                        + "or power-up effect."
        ));

        entries.add(new Entry(
                "Level Completion",
                "Collect the required number of coins "
                        + "to display the YOU WIN! screen. "
                        + "Continue to the next level, "
                        + "return to level selection "
                        + "or return to the main menu."
        ));

        entries.add(new Entry(
                "Adventure Completion",
                "Complete the final level to finish "
                        + "Adventure Mode. Replay the final "
                        + "level or return to level selection "
                        + "or the main menu."
        ));

        entries.add(new Entry(
                "Adventure Game Over",
                "An unprotected fatal collision displays "
                        + "the GAME OVER screen, including "
                        + "your final score, collected coins "
                        + "and current Adventure level. "
                        + "Select Retry Level to restart the "
                        + "current level, Level Selection to "
                        + "choose another unlocked level, "
                        + "or Main Menu to leave Adventure Mode. "
                        + "Losing does not unlock the next level."
        ));

        entries.add(new Entry(
                "Endless Mode",
                "Survive as long as possible and achieve "
                        + "the highest possible score. "
                        + "Gameplay ends after an unprotected "
                        + "collision or when no growth space "
                        + "remains."
        ));

        entries.add(new Entry(
                "Endless Game Over",
                "An unprotected fatal collision displays "
                        + "the GAME OVER screen, including "
                        + "your final score, collected coins "
                        + "and selected difficulty. "
                        + "Select Play Again to restart with "
                        + "the same difficulty or Main Menu "
                        + "to return to the main menu."
        ));

        entries.add(new Entry(
                "Endless Victory",
                "Complete the required coin objective "
                        + "to display the YOU WIN! screen. "
                        + "Select Play Again to start another "
                        + "game using the same difficulty "
                        + "or Main Menu to leave gameplay."
        ));

        entries.add(
                difficultyEntry("Easy", Difficulty.EASY)
        );

        entries.add(
                difficultyEntry("Normal", Difficulty.NORMAL)
        );

        entries.add(
                difficultyEntry("Hard", Difficulty.HARD)
        );

        return List.copyOf(entries);
    }

    // =====================================================
    // F07 - Adventure level instructions
    // =====================================================

    /**
     * Generates instructional entries for all configured
     * Adventure levels.
     *
     * <p>Level configurations are retrieved sequentially
     * from {@link LevelRepository}, starting at level one
     * and continuing until the final level is reached.</p>
     *
     * <p>This avoids maintaining a separate hardcoded list
     * of level names and coin objectives in the
     * instructional content.</p>
     *
     * @return an unmodifiable list of Adventure level instructions
     */
    private static List<Entry> adventureLevelEntries() {

        List<Entry> entries = new ArrayList<>();

        int levelNumber = 1;

        while (true) {

            LevelConfig level =
                    LevelRepository.getLevel(levelNumber);

            entries.add(adventureLevelEntry(level));

            if (LevelRepository.isFinalLevel(levelNumber)) {
                break;
            }

            levelNumber++;
        }

        return List.copyOf(entries);
    }

    /**
     * Creates an instructional entry for a specific
     * Adventure level.
     *
     * <p>The level number, name and configured coin
     * target are obtained directly from the supplied
     * level configuration.</p>
     *
     * @param level the Adventure level configuration
     * @return an instructional entry describing the level
     *         and its configured coin objective
     */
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

        return new Entry(title, description);
    }

    // =====================================================
    // F05 - Endless difficulty instructions
    // =====================================================

    /**
     * Creates an instructional entry describing an
     * Endless difficulty profile.
     *
     * <p>The base movement rate and default border
     * behaviour are obtained from the existing
     * {@link Difficulty} definition.</p>
     *
     * @param title the user-facing name of the difficulty
     * @param difficulty the difficulty profile to describe
     * @return an instructional entry containing the
     *         movement rate and border behaviour
     */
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

        return new Entry(title, description);
    }

    // =====================================================
    // F06 - Power-up instructions
    // =====================================================

    /**
     * Creates instructional entries for every
     * supported coin type.
     *
     * <p>Each {@link CoinType} value is mapped to
     * an instructional entry using
     * {@link #coinEntry(CoinType)}.</p>
     *
     * @return an unmodifiable list of coin instructions
     *         in enum declaration order
     */
    private static List<Entry> powerUps() {

        return Arrays.stream(CoinType.values())
                .map(GameInstructions::coinEntry)
                .toList();
    }

    /**
     * Creates an instructional entry describing
     * a particular coin type.
     *
     * <p>The entry includes the coin's user-facing name,
     * score value, gameplay effect and image resource.
     * The score and image path are obtained directly
     * from the supplied coin type.</p>
     *
     * <p>Effect descriptions explain the existing
     * power-up behaviour, durations, replacement rules
     * and relevant gameplay restrictions. The descriptions
     * do not activate or enforce the effects themselves.</p>
     *
     * @param coinType the coin type to describe
     * @return an instructional entry containing the coin's
     *         name, score, description and image path
     */
    private static Entry coinEntry(CoinType coinType) {

        String name = switch (coinType) {

            case NORMAL -> "Normal Coin";

            case GOLD -> "Gold Coin";

            case RAINBOW -> "Rainbow Coin";

            case BLUE -> "Blue Coin (Ghost)";

            case SILVER -> "Silver Coin";

            case SHIELD -> "Shield Coin (Green)";

            case SLOW_MOTION ->
                    "Slow Motion Coin (Purple)";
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
                    "Identified by its green colour. Protects "
                            + "against one fatal collision for up to "
                            + "10 seconds. Protection is consumed "
                            + "on impact. A 750 ms recovery window "
                            + "allows the player to select a safe "
                            + "direction. Collecting another Shield "
                            + "Coin refreshes its duration without "
                            + "stacking protection.";

            case SLOW_MOTION ->
                    "Identified by its purple colour. Reduces "
                            + "the base movement rate by 35% for "
                            + "8 seconds. Collecting another "
                            + "Slow Motion Coin refreshes its "
                            + "duration without stacking the speed "
                            + "reduction. Replaces Rainbow if active.";
        };

        String title =
                name
                        + " — +"
                        + coinType.getPoints()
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

    /**
     * Creates the general gameplay rule instructions.
     *
     * <p>Includes coin collection, snake growth,
     * collision behaviour, movement restrictions,
     * game completion conditions, placement exhaustion
     * and outcome navigation.</p>
     *
     * <p>Also explains power-up timing, interactions,
     * Shield recovery, special coin availability and
     * effect cleanup when a game session ends or restarts.</p>
     *
     * @return an unmodifiable list of general gameplay rules
     */
    private static List<Entry> rules() {

        return List.of(

                new Entry(
                        "Collect Coins",
                        "Collect coins to increase your score "
                                + "and grow the snake. In Adventure "
                                + "Mode, each collected coin "
                                + "contributes one towards the "
                                + "current level objective."
                ),

                new Entry(
                        "Avoid Self-Collision",
                        "Colliding with occupied parts of the "
                                + "snake's body ends the game "
                                + "unless an active Shield "
                                + "protects the snake."
                ),

                new Entry(
                        "Avoid Obstacles",
                        "Colliding with an obstacle ends the game "
                                + "unless an active Shield "
                                + "protects the snake."
                ),

                new Entry(
                        "Watch the Boundaries",
                        "Crossing a board boundary ends the game "
                                + "when border wrapping is disabled, "
                                + "unless an active Shield "
                                + "protects the snake."
                ),

                new Entry(
                        "Direction Restrictions",
                        "The snake cannot immediately reverse "
                                + "its direction. Buffered directions "
                                + "are validated against the previous "
                                + "queued direction, preventing "
                                + "invalid 180-degree turns."
                ),

                new Entry(
                        "Adventure Completion",
                        "Complete the required coin objective "
                                + "to win the current level. "
                                + "Complete the final level "
                                + "to finish Adventure Mode."
                ),

                new Entry(
                        "Endless Completion",
                        "Continue collecting coins and increasing "
                                + "your score until an unprotected "
                                + "collision or complete board "
                                + "occupancy. Completing the required "
                                + "coin objective results in victory."
                ),

                new Entry(
                        "Game Over Screen",
                        "A fatal collision displays the GAME OVER "
                                + "screen. The screen displays your "
                                + "final score, the number of collected "
                                + "coins (coins collected), and the "
                                + "current game mode, including the "
                                + "selected difficulty or Adventure level. "
                                + "In Endless Mode, select Play Again "
                                + "to restart. In Adventure Mode, select "
                                + "Retry Level to restart or Level Selection "
                                + "to choose another unlocked level. "
                                + "Main Menu returns to the main menu."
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
                        "Use the displayed buttons to replay, "
                                + "retry a level, continue to the next "
                                + "level, return to level selection "
                                + "or return to the main menu. "
                                + "Use TAB to navigate and "
                                + "Enter or Space to activate "
                                + "the focused button."
                ),

                new Entry(
                        "Power-Up Timing",
                        "Timed power-ups count down during active "
                                + "gameplay. When you pause the game, "
                                + "all active power-up timers freeze. "
                                + "When you resume, each countdown "
                                + "continues from its remaining time."
                ),

                new Entry(
                        "Power-Up Interactions",
                        "Rainbow and Slow Motion cannot be active "
                                + "at the same time. Collecting one "
                                + "replaces the other. Shield, Ghost "
                                + "and one speed effect can coexist. "
                                + "Collecting the same power-up "
                                + "refreshes its duration without "
                                + "stacking its effect. Normal and "
                                + "Gold Coins do not cancel active "
                                + "power-ups."
                ),

                new Entry(
                        "Power-Up HUD",
                        "Active power-ups are displayed below "
                                + "the gameplay board. Each active "
                                + "effect displays its remaining time "
                                + "and a progress bar. Expired or "
                                + "consumed effects are removed "
                                + "from the HUD."
                ),

                new Entry(
                        "Shield Recovery",
                        "An active Shield protects against one "
                                + "fatal collision. The snake does "
                                + "not move into the invalid cell. "
                                + "Protection is consumed immediately "
                                + "and a 750 ms recovery period "
                                + "allows the player to select a "
                                + "safe direction. Unsafe buffered "
                                + "directions are cleared after "
                                + "the protected collision."
                ),

                new Entry(
                        "Power-Up Availability",
                        "Only Normal Coins appear when power-ups "
                                + "are disabled. When enabled, "
                                + "special coins are generated using "
                                + "weighted probabilities. Silver "
                                + "Coins only appear when no "
                                + "obstacles are currently present."
                ),

                new Entry(
                        "Power-Up Reset",
                        "Restarting, completing a level, game over, "
                                + "victory or leaving the current game "
                                + "clears all active power-ups. "
                                + "Power-up effects never carry "
                                + "into the next level or a new "
                                + "game session."
                )
        );
    }

    // =====================================================
    // F09 - Leaderboard and high score instructions
    // =====================================================

    /**
     * Extends the general gameplay rules with
     * leaderboard and high score instructions.
     *
     * <p>Describes high score presentation, leaderboard
     * categories, ranking criteria, player name
     * requirements, score submission and local storage.</p>
     *
     * <p>Leaderboard capacity and maximum player name
     * length are obtained from the existing model
     * constants rather than duplicated in these
     * instructions.</p>
     *
     * @return an unmodifiable list containing the general
     *         rules and leaderboard instructions
     * @see Leaderboard
     * @see LeaderboardEntry
     */
    private static List<Entry> rulesWithLeaderboard() {

        List<Entry> entries =
                new ArrayList<>(rules());

        entries.add(new Entry(
                "High Score",
                "The gameplay HUD displays the best score "
                        + "for the current Adventure level "
                        + "or Endless difficulty. "
                        + "A star appears when your current "
                        + "score exceeds the saved high score."
        ));

        entries.add(new Entry(
                "Leaderboard",
                "Select Leaderboard from the main menu "
                        + "to view the Top "
                        + Leaderboard.MAX_ENTRIES
                        + " records for each Adventure level "
                        + "and Endless difficulty."
        ));

        entries.add(new Entry(
                "Leaderboard Rankings",
                "Players are ranked by highest score first. "
                        + "If scores are equal, the higher "
                        + "number of collected coins takes "
                        + "priority. If both values are equal, "
                        + "the earliest achievement takes "
                        + "priority."
        ));

        entries.add(new Entry(
                "Save Your Score",
                "After gameplay ends, a qualifying positive "
                        + "score allows you to enter your "
                        + "player name. Names must contain "
                        + "between 1 and "
                        + LeaderboardEntry.MAX_NAME_LENGTH
                        + " characters after trimming spaces. "
                        + "Select Save Score to save your "
                        + "result or Skip to continue "
                        + "without saving."
        ));

        entries.add(new Entry(
                "Saved Leaderboard Records",
                "Leaderboard records are stored locally "
                        + "and remain available after closing "
                        + "and reopening the game. "
                        + "Unsaved scores are not recorded. "
                        + "Adventure levels and Endless "
                        + "difficulties maintain separate "
                        + "rankings."
        ));

        return List.copyOf(entries);
    }

    // =====================================================
    // F10 - Sound system instructions
    // =====================================================

    /**
     * Extends the gameplay and leaderboard rules with
     * audio settings and saved-game instructions.
     *
     * <p>Audio instructions explain background music,
     * sound effects, high score feedback, pause
     * behaviour, volume adjustment and persistence
     * of audio preferences.</p>
     *
     * <p>Saved-game instructions explain independent
     * save slots, saving unfinished sessions, loading
     * saved gameplay, restoring buffered movement
     * and invalidating completed sessions.</p>
     *
     * <p>This method produces the complete instructional
     * collection displayed under
     * {@link InstructionTopic#RULES}.</p>
     *
     * @return an unmodifiable list containing general
     *         gameplay rules, leaderboard instructions,
     *         audio instructions and save/load instructions
     */
    private static List<Entry> rulesWithAudio() {

        List<Entry> entries =
                new ArrayList<>(rulesWithLeaderboard());

        entries.add(new Entry(
                "Background Music",
                "The main menu and gameplay use separate "
                        + "looping background music tracks. "
                        + "Menu music continues when navigating "
                        + "between menu pages. Gameplay music "
                        + "starts when entering a game."
        ));

        entries.add(new Entry(
                "Sound Effects",
                "Normal coins, Gold Coins, special coins, "
                        + "shield protection, menu interactions, "
                        + "Game Over and Victory have sound "
                        + "effects. Audio feedback does not "
                        + "change the gameplay rules."
        ));

        entries.add(new Entry(
                "High Score Sound",
                "A special sound plays the first time your "
                        + "current score exceeds the saved "
                        + "high score during a game session. "
                        + "The achievement sound does not repeat "
                        + "for every subsequent score increase."
        ));

        entries.add(new Entry(
                "Music and Pause",
                "Press P to pause gameplay and background "
                        + "music. Resuming gameplay continues "
                        + "the music. Game Over and Victory "
                        + "stop gameplay music before playing "
                        + "the corresponding outcome sound."
        ));

        entries.add(new Entry(
                "Audio Settings",
                "Select Settings from the main menu to "
                        + "enable or disable background music "
                        + "and sound effects independently. "
                        + "Adjust each volume slider from "
                        + "0% to 100%."
        ));

        entries.add(new Entry(
                "Save Audio Preferences",
                "Select Save Settings to apply and store "
                        + "your audio preferences locally. "
                        + "Saved preferences remain available "
                        + "after closing and reopening the game. "
                        + "Back to Main Menu or ESC discards "
                        + "unsaved changes."
        ));

        entries.add(new Entry(
                "Restore Audio Defaults",
                "Select Restore Defaults to enable both "
                        + "audio channels and restore music "
                        + "volume to 50% and sound effects "
                        + "volume to 70%. Select Save Settings "
                        + "to apply the default configuration."
        ));

        // =================================================
        // F11/F13 - Save and load instructions
        // =================================================

        entries.add(new Entry(
                "Save Game",
                "Press P during an unfinished game, "
                        + "then select Save Game. "
                        + "Confirm before replacing an existing "
                        + "save for that mode. Adventure and "
                        + "Endless each have one independent "
                        + "save slot. Buffered movement "
                        + "directions are also saved."
        ));

        entries.add(new Entry(
                "Continue Game",
                "Select Continue Game in the main menu, "
                        + "then Load Game. Your snake, score, "
                        + "coin, obstacles and remaining power-up "
                        + "time are restored. The game starts "
                        + "paused; press P or Resume Game to play. "
                        + "Buffered movement directions are "
                        + "restored and executed in their "
                        + "original order after resuming."
        ));

        entries.add(new Entry(
                "Saved Game Completion",
                "Deleting an unfinished save does not remove "
                        + "Adventure level unlocks, leaderboard "
                        + "records or audio settings. Completing "
                        + "a game invalidates its saved session "
                        + "so the same game cannot be submitted "
                        + "repeatedly."
        ));

        return List.copyOf(entries);
    }
}