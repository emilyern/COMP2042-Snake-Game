package com.comp2042.view;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;

import javafx.event.EventHandler;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

/**
 * Displays the victory overlay following successful completion
 * of an Adventure level.
 *
 * <p>F07 - Presents the completed level, collected coin count,
 * final score and available progression options.</p>
 *
 * <p>For ordinary level completion, the player can proceed
 * to the next level, replay the current level, return to
 * level selection or return to the main menu.</p>
 *
 * <p>Completing the final Adventure level displays an
 * Adventure completion message and removes the Next Level
 * option from the available navigation actions.</p>
 *
 * <p>The overlay is displayed within the existing gameplay
 * scene rather than opening a separate application window.</p>
 *
 * <p>Level progression and gameplay creation remain the
 * responsibility of the calling controller. Navigation
 * operations are supplied through callbacks.</p>
 *
 * @see LevelConfig
 * @see LevelRepository
 * @see GameEndOverlay
 * @see com.comp2042.controller.MainMenuController
 */
public final class AdventureWinDialog {

    /** Classpath location of the Adventure victory stylesheet. */
    private static final String STYLESHEET =
            "/css/adventure-win.css";

    /** Identifier used to detect an existing victory overlay. */
    private static final String OVERLAY_ID =
            "adventure-win-overlay";

    /**
     * Prevents instantiation of this utility class.
     */
    private AdventureWinDialog() {
    }

    /**
     * Displays the victory overlay for a completed Adventure level.
     *
     * <p>Checks whether a victory overlay already exists
     * before creating graphical components. Duplicate
     * victory overlays are not created.</p>
     *
     * <p>The level repository determines whether the completed
     * level is the final Adventure level. This controls the
     * victory heading, progression message and available
     * navigation buttons.</p>
     *
     * <p>The final statistics are supplied by the caller,
     * while the configured coin target is obtained from
     * the completed level definition.</p>
     *
     * <p>The overlay registers a keyboard event filter for
     * button navigation. Selecting a navigation action removes
     * the overlay and its event filter before executing
     * the supplied callback.</p>
     *
     * <p>This method assumes that successful level completion
     * and progression have already been processed by the caller.</p>
     *
     * @param owner the stage containing the gameplay scene
     * @param level the configuration of the completed Adventure level
     * @param collectedCoins the final number of collected coins
     * @param finalScore the final gameplay score
     * @param playLevelAction the callback starting a selected level
     * @param levelSelectionAction the operation reopening level selection
     * @param mainMenuAction the operation returning to the main menu
     * @throws NullPointerException if a required object, gameplay
     *         scene or stylesheet resource is null
     * @throws IllegalArgumentException if the configured level number
     *         is outside the supported Adventure level range
     * @throws IllegalStateException if the gameplay board container
     *         cannot be located
     */
    public static void show(
            Stage owner,
            LevelConfig level,
            int collectedCoins,
            int finalScore,
            IntConsumer playLevelAction,
            Runnable levelSelectionAction,
            Runnable mainMenuAction) {

        Objects.requireNonNull(owner);
        Objects.requireNonNull(level);
        Objects.requireNonNull(playLevelAction);
        Objects.requireNonNull(levelSelectionAction);
        Objects.requireNonNull(mainMenuAction);

        Scene scene = owner.getScene();

        StackPane boardPane = findBoardPane(scene);

        if (boardPane.getChildren()
                .stream()
                .anyMatch(node -> OVERLAY_ID.equals(node.getId()))) {
            return;
        }

        int levelNumber = level.levelNumber();

        boolean finalLevel =
                LevelRepository.isFinalLevel(levelNumber);

        installStylesheet(scene);

        StackPane overlay = new StackPane();

        overlay.setId(OVERLAY_ID);

        overlay.getStyleClass().add("adventure-win-overlay");

        overlay.setAlignment(Pos.CENTER);

        overlay.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );

        overlay.setPickOnBounds(true);

        VBox card = new VBox(8);

        card.getStyleClass().add("adventure-win-card");

        card.setAlignment(Pos.CENTER);

        card.setPrefWidth(300);

        card.setMaxWidth(300);

        card.setMaxHeight(Region.USE_PREF_SIZE);

        Label victoryIcon = new Label("\u2605");

        victoryIcon.getStyleClass().add("adventure-win-icon");

        Label title = new Label(
                finalLevel
                        ? "ADVENTURE COMPLETE!"
                        : "YOU WIN!"
        );

        title.getStyleClass().add("adventure-win-title");

        title.setWrapText(true);

        title.setMaxWidth(Double.MAX_VALUE);

        Label subtitle = new Label(
                "Level "
                        + levelNumber
                        + " - "
                        + level.name()
                        + " Completed!"
        );

        subtitle.getStyleClass().add("adventure-win-subtitle");

        subtitle.setWrapText(true);

        subtitle.setMaxWidth(Double.MAX_VALUE);

        VBox coinStatistics = createStatistic(
                "Coins Collected",
                collectedCoins + " / " + level.coinTarget()
        );

        VBox scoreStatistics = createStatistic(
                "Final Score",
                String.valueOf(finalScore)
        );

        HBox statistics = new HBox(
                10,
                coinStatistics,
                scoreStatistics
        );

        statistics.setAlignment(Pos.CENTER);

        statistics.setMaxWidth(Double.MAX_VALUE);

        Label progressionMessage = new Label(
                finalLevel
                        ? "Congratulations! All levels completed."
                        : "Level " + (levelNumber + 1) + " is unlocked!"
        );

        progressionMessage.getStyleClass().add(
                "adventure-win-message"
        );

        progressionMessage.setWrapText(true);

        progressionMessage.setMaxWidth(Double.MAX_VALUE);

        List<Button> buttons = new ArrayList<>();

        EventHandler<KeyEvent> keyboardHandler =
                event -> handleKeyboardInput(
                        event,
                        scene,
                        buttons
                );

        Runnable dismissOverlay = () -> {

            scene.removeEventFilter(
                    KeyEvent.KEY_PRESSED,
                    keyboardHandler
            );

            boardPane.getChildren().remove(overlay);
        };

        Button nextLevelButton = null;

        if (!finalLevel) {

            nextLevelButton = createButton(
                    "Next Level",
                    true,
                    dismissOverlay,
                    () -> playLevelAction.accept(levelNumber + 1)
            );

            buttons.add(nextLevelButton);
        }

        Button replayButton = createButton(
                "Replay Level",
                finalLevel,
                dismissOverlay,
                () -> playLevelAction.accept(levelNumber)
        );

        buttons.add(replayButton);

        Button levelSelectionButton = createButton(
                "Level Selection",
                false,
                dismissOverlay,
                levelSelectionAction
        );

        buttons.add(levelSelectionButton);

        Button mainMenuButton = createButton(
                "Main Menu",
                false,
                dismissOverlay,
                mainMenuAction
        );

        buttons.add(mainMenuButton);

        GridPane buttonGrid = new GridPane();

        buttonGrid.getStyleClass().add(
                "adventure-win-button-grid"
        );

        buttonGrid.setAlignment(Pos.CENTER);

        buttonGrid.setHgap(10);

        buttonGrid.setVgap(10);

        if (!finalLevel) {

            buttonGrid.add(nextLevelButton, 0, 0);

            buttonGrid.add(replayButton, 1, 0);

            buttonGrid.add(levelSelectionButton, 0, 1);

            buttonGrid.add(mainMenuButton, 1, 1);

        } else {

            buttonGrid.add(replayButton, 0, 0);

            buttonGrid.add(levelSelectionButton, 1, 0);

            buttonGrid.add(mainMenuButton, 0, 1, 2, 1);
        }

        for (Button button : buttons) {

            button.setMaxWidth(Double.MAX_VALUE);

            GridPane.setFillWidth(button, true);

            GridPane.setHalignment(button, HPos.CENTER);
        }

        card.getChildren().addAll(
                victoryIcon,
                title,
                subtitle,
                statistics,
                progressionMessage,
                buttonGrid
        );

        overlay.getChildren().add(card);

        boardPane.getChildren().add(overlay);

        overlay.toFront();

        scene.addEventFilter(
                KeyEvent.KEY_PRESSED,
                keyboardHandler
        );

        buttons.getFirst().requestFocus();
    }

    /**
     * Locates the existing gameplay board container.
     *
     * <p>Supports a BorderPane containing a central StackPane
     * or a scene whose root is itself a StackPane.</p>
     *
     * @param scene the gameplay scene containing the board
     * @return the container receiving the victory overlay
     * @throws NullPointerException if the scene is null
     * @throws IllegalStateException if the gameplay board
     *         container cannot be located
     */
    private static StackPane findBoardPane(Scene scene) {

        Objects.requireNonNull(
                scene,
                "Gameplay scene must not be null."
        );

        Parent root = scene.getRoot();

        if (root instanceof BorderPane borderPane
                && borderPane.getCenter() instanceof StackPane boardPane) {
            return boardPane;
        }

        if (root instanceof StackPane stackPane) {
            return stackPane;
        }

        throw new IllegalStateException(
                "Unable to locate the gameplay board container."
        );
    }

    /**
     * Installs the Adventure victory stylesheet.
     *
     * <p>The stylesheet resource must exist on the classpath.
     * Its URL is added only when the scene does not already
     * contain the same stylesheet.</p>
     *
     * @param scene the gameplay scene receiving the stylesheet
     * @throws NullPointerException if the stylesheet resource is missing
     */
    private static void installStylesheet(Scene scene) {

        String stylesheet = Objects.requireNonNull(
                AdventureWinDialog.class.getResource(STYLESHEET),
                "Adventure victory stylesheet is missing."
        ).toExternalForm();

        if (!scene.getStylesheets().contains(stylesheet)) {
            scene.getStylesheets().add(stylesheet);
        }
    }

    /**
     * Creates a graphical statistic for the completed level.
     *
     * <p>Combines the statistic heading and formatted value
     * within a consistently styled vertical container.</p>
     *
     * @param heading the descriptive statistic heading
     * @param value the formatted statistic value
     * @return the configured statistic container
     */
    private static VBox createStatistic(
            String heading,
            String value) {

        Label headingLabel = new Label(heading);

        headingLabel.getStyleClass().add(
                "adventure-win-stat-heading"
        );

        Label valueLabel = new Label(value);

        valueLabel.getStyleClass().add(
                "adventure-win-stat-value"
        );

        VBox statistic = new VBox(
                3,
                headingLabel,
                valueLabel
        );

        statistic.getStyleClass().add(
                "adventure-win-statistic"
        );

        statistic.setAlignment(Pos.CENTER);

        statistic.setPrefWidth(115);

        return statistic;
    }

    /**
     * Creates a navigation button for the victory overlay.
     *
     * <p>Primary and secondary buttons receive different
     * CSS style classes.</p>
     *
     * <p>When activated, the button first executes the
     * overlay dismissal callback and then executes the
     * associated navigation operation.</p>
     *
     * @param text the navigation button label
     * @param primary whether primary action styling is required
     * @param dismissOverlay the operation removing the overlay
     * @param action the navigation operation following dismissal
     * @return the configured navigation button
     */
    private static Button createButton(
            String text,
            boolean primary,
            Runnable dismissOverlay,
            Runnable action) {

        Button button = new Button(text);

        button.getStyleClass().add("adventure-win-button");

        button.getStyleClass().add(
                primary
                        ? "adventure-win-primary-button"
                        : "adventure-win-secondary-button"
        );

        button.setOnAction(event -> {

            dismissOverlay.run();

            action.run();
        });

        return button;
    }

    /**
     * Handles keyboard press events while the victory overlay is visible.
     *
     * <p>Enter and Space are left unconsumed by this handler
     * so that standard JavaFX button activation remains available.</p>
     *
     * <p>Tab and the arrow keys navigate between the
     * overlay's buttons. Left, Up and Shift+Tab move
     * backwards through the ordered button collection.</p>
     *
     * <p>Other supported navigation keys move forwards.
     * Modular arithmetic allows focus to wrap around
     * the beginning and end of the collection.</p>
     *
     * <p>All other key presses received by this handler
     * are consumed to prevent ordinary gameplay commands.</p>
     *
     * @param event the keyboard press event
     * @param scene the scene supplying the current focus owner
     * @param buttons the non-empty ordered collection of navigation buttons
     */
    private static void handleKeyboardInput(
            KeyEvent event,
            Scene scene,
            List<Button> buttons) {

        KeyCode key = event.getCode();

        if (key == KeyCode.ENTER || key == KeyCode.SPACE) {
            return;
        }

        if (key == KeyCode.TAB
                || key == KeyCode.UP
                || key == KeyCode.DOWN
                || key == KeyCode.LEFT
                || key == KeyCode.RIGHT) {

            int currentIndex =
                    buttons.indexOf(scene.getFocusOwner());

            int direction;

            if (key == KeyCode.LEFT || key == KeyCode.UP) {

                direction = -1;

            } else if (key == KeyCode.TAB && event.isShiftDown()) {

                direction = -1;

            } else {

                direction = 1;
            }

            int nextIndex =
                    currentIndex < 0
                            ? 0
                            : Math.floorMod(
                            currentIndex + direction,
                            buttons.size()
                    );

            buttons.get(nextIndex).requestFocus();
        }

        event.consume();
    }
}