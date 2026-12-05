
package com.comp2042.view;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;

import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

public final class AdventureWinDialog {

    private static final String STYLESHEET =
            "/css/adventure-win.css";

    private static final String OVERLAY_ID =
            "adventure-win-overlay";

    private AdventureWinDialog() {
    }

    // =====================================================
    // Display Adventure victory overlay
    // =====================================================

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

        // Prevent duplicate victory overlays.
        if (boardPane.getChildren()
                .stream()
                .anyMatch(node ->
                        OVERLAY_ID.equals(node.getId()))) {

            return;
        }

        int levelNumber = level.levelNumber();

        boolean finalLevel =
                LevelRepository.isFinalLevel(levelNumber);

        installStylesheet(scene);

        // =================================================
        // Overlay background
        // =================================================

        StackPane overlay = new StackPane();

        overlay.setId(OVERLAY_ID);

        overlay.getStyleClass().add(
                "adventure-win-overlay"
        );

        overlay.setAlignment(Pos.CENTER);

        overlay.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );

        overlay.setPickOnBounds(true);

        // =================================================
        // Victory card
        // =================================================

        VBox card = new VBox(10);

        card.getStyleClass().add(
                "adventure-win-card"
        );

        card.setAlignment(Pos.CENTER);

        card.setPrefWidth(340);

        card.setMaxWidth(340);

        card.setMaxHeight(Region.USE_PREF_SIZE);

        // =================================================
        // Victory icon
        // =================================================

        Label victoryIcon = new Label("\u2605");

        victoryIcon.getStyleClass().add(
                "adventure-win-icon"
        );

        // =================================================
        // Victory title
        // =================================================

        Label title = new Label(
                finalLevel
                        ? "ADVENTURE COMPLETE!"
                        : "YOU WIN!"
        );

        title.getStyleClass().add(
                "adventure-win-title"
        );

        title.setWrapText(true);

        title.setMaxWidth(Double.MAX_VALUE);

        // =================================================
        // Level completion subtitle
        // =================================================

        Label subtitle = new Label(
                "Level "
                        + levelNumber
                        + " - "
                        + level.name()
                        + " Completed!"
        );

        subtitle.getStyleClass().add(
                "adventure-win-subtitle"
        );

        subtitle.setWrapText(true);

        subtitle.setMaxWidth(Double.MAX_VALUE);

        // =================================================
        // Victory statistics
        // =================================================

        VBox coinStatistics = createStatistic(
                "Coins Collected",
                collectedCoins + " / " + level.coinTarget()
        );

        VBox scoreStatistics = createStatistic(
                "Final Score",
                String.valueOf(finalScore)
        );

        HBox statistics = new HBox(
                12,
                coinStatistics,
                scoreStatistics
        );

        statistics.setAlignment(Pos.CENTER);

        statistics.setMaxWidth(Double.MAX_VALUE);

        // =================================================
        // Level progression message
        // =================================================

        Label progressionMessage = new Label(
                finalLevel
                        ? "Congratulations! All levels completed."
                        : "Level "
                        + (levelNumber + 1)
                        + " is unlocked!"
        );

        progressionMessage.getStyleClass().add(
                "adventure-win-message"
        );

        progressionMessage.setWrapText(true);

        progressionMessage.setMaxWidth(Double.MAX_VALUE);

        // =================================================
        // Navigation buttons
        // =================================================

        VBox buttonContainer = new VBox(8);

        buttonContainer.setAlignment(Pos.CENTER);

        buttonContainer.setFillWidth(true);

        List<Button> buttons = new ArrayList<>();

        // Intercept gameplay input while the overlay is shown.
        EventHandler<KeyEvent> keyboardHandler =
                event -> handleKeyboardInput(
                        event,
                        scene,
                        buttons
                );

        // Remove the overlay before executing navigation.
        Runnable dismissOverlay = () -> {

            scene.removeEventFilter(
                    KeyEvent.KEY_PRESSED,
                    keyboardHandler
            );

            boardPane.getChildren().remove(overlay);
        };

        // =================================================
        // Next level button
        // =================================================

        if (!finalLevel) {

            Button nextLevelButton = createButton(
                    "Next Level",
                    true,
                    dismissOverlay,
                    () -> playLevelAction.accept(
                            levelNumber + 1
                    )
            );

            buttons.add(nextLevelButton);

            buttonContainer.getChildren().add(
                    nextLevelButton
            );
        }

        // =================================================
        // Replay level button
        // =================================================

        Button replayButton = createButton(
                "Replay Level",
                finalLevel,
                dismissOverlay,
                () -> playLevelAction.accept(levelNumber)
        );

        buttons.add(replayButton);

        // =================================================
        // Level selection button
        // =================================================

        Button levelSelectionButton = createButton(
                "Level Selection",
                false,
                dismissOverlay,
                levelSelectionAction
        );

        buttons.add(levelSelectionButton);

        // =================================================
        // Main menu button
        // =================================================

        Button mainMenuButton = createButton(
                "Main Menu",
                false,
                dismissOverlay,
                mainMenuAction
        );

        buttons.add(mainMenuButton);

        buttonContainer.getChildren().addAll(
                replayButton,
                levelSelectionButton,
                mainMenuButton
        );

        // =================================================
        // Assemble victory card
        // =================================================

        card.getChildren().addAll(
                victoryIcon,
                title,
                subtitle,
                statistics,
                progressionMessage,
                buttonContainer
        );

        overlay.getChildren().add(card);

        // Attach directly to the existing gameplay board.
        boardPane.getChildren().add(overlay);

        overlay.toFront();

        scene.addEventFilter(
                KeyEvent.KEY_PRESSED,
                keyboardHandler
        );

        buttons.getFirst().requestFocus();
    }

    // =====================================================
    // Locate the gameplay board container
    // =====================================================

    private static StackPane findBoardPane(Scene scene) {

        Objects.requireNonNull(
                scene,
                "Gameplay scene must not be null."
        );

        Parent root = scene.getRoot();

        // Same layout structure used by PauseOverlay.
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
    // Load overlay stylesheet
    // =====================================================

    private static void installStylesheet(Scene scene) {

        String stylesheet = Objects.requireNonNull(
                AdventureWinDialog.class.getResource(
                        STYLESHEET
                ),
                "Adventure victory stylesheet is missing."
        ).toExternalForm();

        if (!scene.getStylesheets().contains(stylesheet)) {

            scene.getStylesheets().add(stylesheet);
        }
    }

    // =====================================================
    // Create statistic display
    // =====================================================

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
                4,
                headingLabel,
                valueLabel
        );

        statistic.getStyleClass().add(
                "adventure-win-statistic"
        );

        statistic.setAlignment(Pos.CENTER);

        statistic.setPrefWidth(140);

        return statistic;
    }

    // =====================================================
    // Create navigation button
    // =====================================================

    private static Button createButton(
            String text,
            boolean primary,
            Runnable dismissOverlay,
            Runnable action) {

        Button button = new Button(text);

        button.getStyleClass().add(
                "adventure-win-button"
        );

        button.getStyleClass().add(
                primary
                        ? "adventure-win-primary-button"
                        : "adventure-win-secondary-button"
        );

        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(event -> {

            dismissOverlay.run();

            action.run();
        });

        return button;
    }

    // =====================================================
    // Keyboard navigation
    // =====================================================

    private static void handleKeyboardInput(
            KeyEvent event,
            Scene scene,
            List<Button> buttons) {

        KeyCode key = event.getCode();

        // Allow keyboard activation of focused buttons.
        if (key == KeyCode.ENTER
                || key == KeyCode.SPACE) {

            return;
        }

        // Navigate between overlay buttons without
        // triggering the game's restart or movement controls.
        if (key == KeyCode.TAB
                || key == KeyCode.UP
                || key == KeyCode.DOWN) {

            int currentIndex =
                    buttons.indexOf(scene.getFocusOwner());

            int direction =
                    key == KeyCode.UP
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

        // Prevent gameplay keyboard controls from running
        // while the victory overlay is active.
        event.consume();
    }
}
