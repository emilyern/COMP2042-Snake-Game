package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import com.comp2042.model.GameOutcome;

import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

/**
 * Displays the standard end-of-game overlay within the gameplay scene.
 *
 * <p>F04 - Supports game-over, Endless victory and placement
 * exhaustion outcomes. Adventure victory is presented separately
 * through {@link AdventureWinDialog}.</p>
 *
 * <p>The overlay presents the final score, collected coin count,
 * outcome message and available navigation actions.</p>
 *
 * <p>Gameplay input is intercepted while the overlay is displayed.
 * Keyboard navigation remains available for its graphical buttons.</p>
 *
 * <p>Duplicate overlays are prevented, and the dismissal operation
 * can be safely invoked more than once without repeating navigation.</p>
 *
 * @see GameOutcome
 * @see AdventureWinDialog
 * @see com.comp2042.controller.GameController
 */
public final class GameEndOverlay {

    /** Classpath location of the game-end stylesheet. */
    private static final String STYLESHEET =
            "/css/game-end.css";

    /** Identifier used to locate an existing game-end overlay. */
    private static final String OVERLAY_ID =
            "game-end-overlay";

    /** Preferred and maximum width of the outcome card. */
    private static final double CARD_WIDTH = 300;

    /** Property key used to store an overlay's dismissal action. */
    private static final Object DISMISS_KEY =
            new Object();

    /**
     * Prevents instantiation of this utility class.
     */
    private GameEndOverlay() {
    }

    // =====================================================
    // Display end-of-game overlay
    // =====================================================

    /**
     * Creates and displays an overlay for the supplied gameplay outcome.
     *
     * <p>Validates the outcome against the current game mode before
     * locating the gameplay board container.</p>
     *
     * <p>If an overlay already exists, its registered dismissal
     * operation is returned instead of creating another overlay.</p>
     *
     * <p>The overlay provides replay and main-menu actions.
     * Adventure sessions additionally provide level selection
     * when a corresponding callback is supplied.</p>
     *
     * <p>Keyboard events are intercepted to isolate gameplay input
     * and support navigation between overlay buttons.</p>
     *
     * <p>The returned cleanup operation removes the overlay and
     * its keyboard event filter. Repeated cleanup calls have
     * no additional effect.</p>
     *
     * @param owner the stage containing the gameplay scene
     * @param game the game supplying final statistics and mode
     * @param outcome the resolved gameplay outcome
     * @param modeDescription the user-facing gameplay mode description
     * @param replayAction the operation restarting gameplay
     * @param levelSelectionAction the optional Adventure level
     *                             selection operation
     * @param mainMenuAction the operation returning to the main menu
     * @return the overlay dismissal operation, or a no-operation
     *         callback when an existing overlay has no registered action
     * @throws NullPointerException if a required argument, scene
     *         or stylesheet resource is null
     * @throws IllegalArgumentException if the outcome is unsupported
     *         or incompatible with the current mode
     * @throws IllegalStateException if the gameplay board container
     *         cannot be located
     */
    public static Runnable show(
            Stage owner,
            Game game,
            GameOutcome outcome,
            String modeDescription,
            Runnable replayAction,
            Runnable levelSelectionAction,
            Runnable mainMenuAction) {

        Objects.requireNonNull(owner);
        Objects.requireNonNull(game);
        Objects.requireNonNull(outcome);
        Objects.requireNonNull(modeDescription);
        Objects.requireNonNull(replayAction);
        Objects.requireNonNull(mainMenuAction);

        boolean adventure =
                game.getGameMode() == GameMode.ADVENTURE;

        validateOutcome(outcome, adventure);

        Scene scene = owner.getScene();

        StackPane boardPane = findBoardPane(scene);

        // Prevent duplicate end screen overlays.

        for (Node child : boardPane.getChildren()) {

            if (OVERLAY_ID.equals(child.getId())) {

                Object existingDismissAction =
                        child.getProperties().get(
                                DISMISS_KEY
                        );

                if (existingDismissAction
                        instanceof Runnable dismissAction) {

                    return dismissAction;
                }

                return () -> {};
            }
        }

        installStylesheet(scene);

        // =================================================
        // Overlay background
        // =================================================

        StackPane overlay = new StackPane();

        overlay.setId(OVERLAY_ID);

        overlay.getStyleClass().add("game-end-overlay");

        overlay.setAlignment(Pos.CENTER);

        overlay.setMinSize(0, 0);

        overlay.setPrefSize(0, 0);

        overlay.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );

        overlay.setPickOnBounds(true);

        // Prevent mouse events from reaching the game board.

        overlay.addEventHandler(
                MouseEvent.MOUSE_PRESSED,
                event -> event.consume()
        );

        overlay.addEventHandler(
                MouseEvent.MOUSE_RELEASED,
                event -> event.consume()
        );

        overlay.addEventHandler(
                MouseEvent.MOUSE_CLICKED,
                event -> event.consume()
        );

        // =================================================
        // End screen card
        // =================================================

        VBox card = new VBox(8);

        card.getStyleClass().add("game-end-card");

        card.setAlignment(Pos.CENTER);

        card.setMinWidth(0);

        card.setPrefWidth(CARD_WIDTH);

        card.setMaxWidth(CARD_WIDTH);

        card.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane.setMargin(
                card,
                new Insets(12)
        );

        // =================================================
        // Outcome icon and title
        // =================================================

        Label icon = createOutcomeIcon(outcome);

        Label title = createOutcomeTitle(outcome);

        // =================================================
        // Current game mode
        // =================================================

        Label subtitle = new Label(modeDescription);

        subtitle.getStyleClass().add("game-end-subtitle");

        subtitle.setWrapText(true);

        subtitle.setMaxWidth(Double.MAX_VALUE);

        // =================================================
        // Final score and coin statistics
        // =================================================

        HBox statistics = createStatistics(
                game,
                adventure
        );

        // =================================================
        // Result message
        // =================================================

        Label message = createOutcomeMessage(
                outcome,
                adventure
        );

        // =================================================
        // Navigation actions
        // =================================================

        List<Button> buttons = new ArrayList<>();

        EventHandler<KeyEvent> keyboardHandler =
                event -> handleKeyboardInput(
                        event,
                        scene,
                        buttons
                );

        AtomicBoolean dismissed =
                new AtomicBoolean(false);

        // F04 - Allow safe dismissal from navigation,
        // restart or session disposal.

        BooleanSupplier dismissOverlay = () -> {

            if (!dismissed.compareAndSet(
                    false,
                    true)) {

                return false;
            }

            scene.removeEventFilter(
                    KeyEvent.ANY,
                    keyboardHandler
            );

            boardPane.getChildren().remove(overlay);

            return true;
        };

        Runnable dismissAction =
                () -> dismissOverlay.getAsBoolean();

        overlay.getProperties().put(
                DISMISS_KEY,
                dismissAction
        );

        // =================================================
        // Primary replay button
        // =================================================

        Button replayButton = createButton(
                adventure
                        ? "Retry Level"
                        : "Play Again",
                true,
                dismissOverlay,
                replayAction
        );

        buttons.add(replayButton);

        // =================================================
        // Secondary navigation buttons
        // =================================================

        HBox secondaryButtons = new HBox(8);

        secondaryButtons.setAlignment(Pos.CENTER);

        secondaryButtons.setMaxWidth(Double.MAX_VALUE);

        // Display Level Selection only when a valid
        // Adventure navigation callback is available.

        if (adventure
                && levelSelectionAction != null) {

            Button levelSelectionButton =
                    createButton(
                            "Level Selection",
                            false,
                            dismissOverlay,
                            levelSelectionAction
                    );

            buttons.add(levelSelectionButton);

            HBox.setHgrow(
                    levelSelectionButton,
                    Priority.ALWAYS
            );

            secondaryButtons.getChildren().add(
                    levelSelectionButton
            );
        }

        Button mainMenuButton =
                createButton(
                        "Main Menu",
                        false,
                        dismissOverlay,
                        mainMenuAction
                );

        buttons.add(mainMenuButton);

        HBox.setHgrow(
                mainMenuButton,
                Priority.ALWAYS
        );

        secondaryButtons.getChildren().add(
                mainMenuButton
        );

        // =================================================
        // Assemble navigation layout
        // =================================================

        VBox navigation = new VBox(
                8,
                replayButton,
                secondaryButtons
        );

        navigation.setAlignment(Pos.CENTER);

        navigation.setFillWidth(true);

        navigation.setMaxWidth(Double.MAX_VALUE);

        // =================================================
        // Assemble end screen
        // =================================================

        card.getChildren().addAll(
                icon,
                title,
                subtitle,
                statistics,
                message,
                navigation
        );

        overlay.getChildren().add(card);

        // Display inside the existing gameplay scene.

        boardPane.getChildren().add(overlay);

        overlay.toFront();

        // Disable gameplay keyboard input.

        scene.addEventFilter(
                KeyEvent.ANY,
                keyboardHandler
        );

        replayButton.requestFocus();

        // Return the cleanup action to the controller.

        return dismissAction;
    }

    // =====================================================
    // Validate supported outcomes
    // =====================================================

    /**
     * Validates that the outcome is supported by this overlay.
     *
     * <p>Adventure victory requires its dedicated victory dialog.
     * Endless victory is not valid for an Adventure session.</p>
     *
     * @param outcome the outcome to validate
     * @param adventure whether the current game uses Adventure Mode
     * @throws IllegalArgumentException if the outcome is unsupported
     *         or incompatible with Adventure Mode
     */
    private static void validateOutcome(
            GameOutcome outcome,
            boolean adventure) {

        // F07 already provides Adventure victory handling.

        if (outcome == GameOutcome.ADVENTURE_VICTORY) {

            throw new IllegalArgumentException(
                    "Adventure victory must use AdventureWinDialog."
            );
        }

        if (adventure
                && outcome == GameOutcome.ENDLESS_VICTORY) {

            throw new IllegalArgumentException(
                    "Endless victory requires Endless Mode."
            );
        }
    }

    // =====================================================
    // Outcome icon
    // =====================================================

    /**
     * Creates an icon representing the gameplay outcome.
     *
     * <p>Victory uses a star, game over uses a cross,
     * and placement exhaustion uses an exclamation mark.
     * Each supported outcome receives its own CSS style class.</p>
     *
     * @param outcome the gameplay outcome being displayed
     * @return the configured outcome icon label
     * @throws IllegalArgumentException if the outcome is Adventure victory
     */
    private static Label createOutcomeIcon(
            GameOutcome outcome) {

        String symbol = switch (outcome) {

            case ENDLESS_VICTORY -> "\u2605";

            case GAME_OVER -> "\u2716";

            case PLACEMENT_EXHAUSTED -> "!";

            case ADVENTURE_VICTORY ->
                    throw new IllegalArgumentException(
                            "Unsupported outcome."
                    );
        };

        Label icon = new Label(symbol);

        icon.getStyleClass().add("game-end-icon");

        String styleClass = switch (outcome) {

            case ENDLESS_VICTORY ->
                    "game-end-icon-victory";

            case GAME_OVER ->
                    "game-end-icon-defeat";

            case PLACEMENT_EXHAUSTED ->
                    "game-end-icon-warning";

            case ADVENTURE_VICTORY ->
                    throw new IllegalArgumentException(
                            "Unsupported outcome."
                    );
        };

        icon.getStyleClass().add(styleClass);

        return icon;
    }

    // =====================================================
    // Outcome title
    // =====================================================

    /**
     * Creates the main heading for the gameplay outcome.
     *
     * <p>Maps the resolved outcome to a user-facing heading
     * and applies the shared game-end title styling.</p>
     *
     * @param outcome the gameplay outcome being displayed
     * @return the configured heading label
     * @throws IllegalArgumentException if the outcome is Adventure victory
     */
    private static Label createOutcomeTitle(
            GameOutcome outcome) {

        String text = switch (outcome) {

            case ENDLESS_VICTORY -> "YOU WIN!";

            case GAME_OVER -> "GAME OVER";

            case PLACEMENT_EXHAUSTED -> "GAME ENDED";

            case ADVENTURE_VICTORY ->
                    throw new IllegalArgumentException(
                            "Unsupported outcome."
                    );
        };

        Label title = new Label(text);

        title.getStyleClass().add("game-end-title");

        title.setWrapText(true);

        title.setMaxWidth(Double.MAX_VALUE);

        return title;
    }

    // =====================================================
    // Final result message
    // =====================================================

    /**
     * Creates an explanatory message for the gameplay outcome.
     *
     * <p>Game-over messages differ between Adventure and Endless
     * modes to reflect their respective objectives.</p>
     *
     * <p>Victory messages receive additional success styling.</p>
     *
     * @param outcome the resolved gameplay outcome
     * @param adventure whether the game uses Adventure Mode
     * @return the configured outcome message label
     * @throws IllegalArgumentException if the outcome is Adventure victory
     */
    private static Label createOutcomeMessage(
            GameOutcome outcome,
            boolean adventure) {

        String text = switch (outcome) {

            case ENDLESS_VICTORY ->
                    "Congratulations! Board completed.";

            case GAME_OVER ->
                    adventure
                            ? "Try again to complete this level."
                            : "Try again to beat your score.";

            case PLACEMENT_EXHAUSTED ->
                    "No available space for another coin.";

            case ADVENTURE_VICTORY ->
                    throw new IllegalArgumentException(
                            "Unsupported outcome."
                    );
        };

        Label message = new Label(text);

        message.getStyleClass().add("game-end-message");

        if (outcome.isVictory()) {

            message.getStyleClass().add(
                    "game-end-success-message"
            );
        }

        message.setWrapText(true);

        message.setMaxWidth(Double.MAX_VALUE);

        return message;
    }

    // =====================================================
    // Final score and coin statistics
    // =====================================================

    /**
     * Creates the final gameplay statistics display.
     *
     * <p>Obtains the final score and collected coin count
     * directly from the game model. Adventure sessions also
     * display the effective coin objective target.</p>
     *
     * @param game the game supplying final statistics
     * @param adventure whether Adventure objective information is required
     * @return a horizontal container holding both statistics
     */
    private static HBox createStatistics(
            Game game,
            boolean adventure) {

        String score =
                String.valueOf(
                        game.getScorePoints()
                );

        String collectedCoins =
                String.valueOf(
                        game.getCollectedCoinCount()
                );

        if (adventure) {

            collectedCoins +=
                    " / " + game.getObjectiveTarget();
        }

        VBox scoreStatistic =
                createStatistic(
                        "Final Score",
                        score
                );

        VBox coinStatistic =
                createStatistic(
                        "Coins Collected",
                        collectedCoins
                );

        HBox statistics = new HBox(
                10,
                scoreStatistic,
                coinStatistic
        );

        statistics.setAlignment(Pos.CENTER);

        statistics.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(
                scoreStatistic,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                coinStatistic,
                Priority.ALWAYS
        );

        return statistics;
    }

    /**
     * Creates a styled graphical statistic.
     *
     * <p>Combines a descriptive heading and its associated
     * value using a reusable vertical layout.</p>
     *
     * @param heading the statistic description
     * @param value the formatted statistic value
     * @return the configured statistic container
     */
    private static VBox createStatistic(
            String heading,
            String value) {

        Label headingLabel = new Label(heading);

        headingLabel.getStyleClass().add(
                "game-end-stat-heading"
        );

        Label valueLabel = new Label(value);

        valueLabel.getStyleClass().add(
                "game-end-stat-value"
        );

        VBox statistic = new VBox(
                3,
                headingLabel,
                valueLabel
        );

        statistic.getStyleClass().add("game-end-statistic");

        statistic.setAlignment(Pos.CENTER);

        statistic.setMinWidth(0);

        statistic.setPrefWidth(115);

        statistic.setMaxWidth(Double.MAX_VALUE);

        return statistic;
    }

    // =====================================================
    // Navigation button factory
    // =====================================================

    /**
     * Creates a navigation button with guarded overlay dismissal.
     *
     * <p>The supplied navigation action runs only when the
     * dismissal operation reports successful first-time removal.
     * This prevents repeated activation from executing navigation
     * more than once for the same overlay.</p>
     *
     * @param text the button label
     * @param primary whether primary action styling should be used
     * @param dismissOverlay the guarded operation removing the overlay
     * @param action the navigation operation following dismissal
     * @return the configured navigation button
     */
    private static Button createButton(
            String text,
            boolean primary,
            BooleanSupplier dismissOverlay,
            Runnable action) {

        Button button = new Button(text);

        button.getStyleClass().add("game-end-button");

        button.getStyleClass().add(
                primary
                        ? "game-end-primary-button"
                        : "game-end-secondary-button"
        );

        button.setMinWidth(0);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setWrapText(true);

        button.setOnAction(event -> {

            // Execute navigation only once.

            if (dismissOverlay.getAsBoolean()) {

                action.run();
            }
        });

        return button;
    }

    // =====================================================
    // Find existing gameplay board
    // =====================================================

    /**
     * Locates the board container within the gameplay scene.
     *
     * <p>Supports a BorderPane with a central StackPane
     * or a scene whose root is itself a StackPane.</p>
     *
     * @param scene the gameplay scene
     * @return the container receiving the overlay
     * @throws NullPointerException if the scene is null
     * @throws IllegalStateException if neither supported
     *         board structure is available
     */
    private static StackPane findBoardPane(
            Scene scene) {

        Objects.requireNonNull(
                scene,
                "Gameplay scene must not be null."
        );

        Parent root = scene.getRoot();

        if (root instanceof BorderPane borderPane
                && borderPane.getCenter()
                instanceof StackPane boardPane) {

            return boardPane;
        }

        if (root instanceof StackPane stackPane) {

            return stackPane;
        }

        throw new IllegalStateException(
                "Unable to locate the gameplay board container."
        );
    }

    // =====================================================
    // Load stylesheet
    // =====================================================

    /**
     * Installs the game-end stylesheet if it is not already present.
     *
     * @param scene the gameplay scene receiving the stylesheet
     * @throws NullPointerException if the stylesheet resource is missing
     */
    private static void installStylesheet(
            Scene scene) {

        String stylesheet =
                Objects.requireNonNull(
                        GameEndOverlay.class.getResource(
                                STYLESHEET
                        ),
                        "Game end stylesheet is missing."
                ).toExternalForm();

        if (!scene.getStylesheets()
                .contains(stylesheet)) {

            scene.getStylesheets().add(stylesheet);
        }
    }

    // =====================================================
    // Keyboard navigation and input isolation
    // =====================================================

    /**
     * Handles keyboard navigation while the game-end overlay is visible.
     *
     * <p>Typed and released key events are consumed without
     * performing navigation. Enter and Space activate the
     * currently focused overlay button, or focus the first
     * button if no overlay button is focused.</p>
     *
     * <p>Tab and the arrow keys move focus between buttons.
     * Shift+Tab, Left and Up navigate backwards.
     * Other supported navigation keys move forwards.</p>
     *
     * <p>Focus wraps around the button collection using
     * modular arithmetic. All keyboard events are consumed
     * to prevent ordinary gameplay commands from being processed.</p>
     *
     * @param event the keyboard event being processed
     * @param scene the scene supplying the current focus owner
     * @param buttons the non-empty ordered list of navigation buttons
     */
    private static void handleKeyboardInput(
            KeyEvent event,
            Scene scene,
            List<Button> buttons) {

        // Block typed and released gameplay events.

        if (event.getEventType()
                != KeyEvent.KEY_PRESSED) {

            event.consume();

            return;
        }

        KeyCode key = event.getCode();

        int currentIndex =
                buttons.indexOf(
                        scene.getFocusOwner()
                );

        // Activate the currently focused overlay button.

        if (key == KeyCode.ENTER
                || key == KeyCode.SPACE) {

            event.consume();

            if (currentIndex >= 0) {

                buttons.get(currentIndex).fire();

            } else {

                buttons.getFirst().requestFocus();
            }

            return;
        }

        // Navigate between overlay buttons.

        if (key == KeyCode.TAB
                || key == KeyCode.UP
                || key == KeyCode.DOWN
                || key == KeyCode.LEFT
                || key == KeyCode.RIGHT) {

            int direction =
                    key == KeyCode.LEFT
                            || key == KeyCode.UP
                            || (key == KeyCode.TAB
                            && event.isShiftDown())
                            ? -1
                            : 1;

            int nextIndex =
                    currentIndex < 0
                            ? 0
                            : Math.floorMod(
                            currentIndex + direction,
                            buttons.size()
                    );

            buttons.get(nextIndex).requestFocus();
        }

        // Prevent gameplay controls while the
        // end screen is displayed.

        event.consume();
    }
}