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

public final class AdventureWinDialog {

    private static final String STYLESHEET =
            "/css/adventure-win.css";

    private static final String OVERLAY_ID =
            "adventure-win-overlay";

    private AdventureWinDialog() {
    }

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
        boolean finalLevel = LevelRepository.isFinalLevel(levelNumber);

        installStylesheet(scene);

        StackPane overlay = new StackPane();
        overlay.setId(OVERLAY_ID);
        overlay.getStyleClass().add("adventure-win-overlay");
        overlay.setAlignment(Pos.CENTER);
        overlay.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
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

        HBox statistics = new HBox(10, coinStatistics, scoreStatistics);
        statistics.setAlignment(Pos.CENTER);
        statistics.setMaxWidth(Double.MAX_VALUE);

        Label progressionMessage = new Label(
                finalLevel
                        ? "Congratulations! All levels completed."
                        : "Level " + (levelNumber + 1) + " is unlocked!"
        );
        progressionMessage.getStyleClass().add("adventure-win-message");
        progressionMessage.setWrapText(true);
        progressionMessage.setMaxWidth(Double.MAX_VALUE);

        List<Button> buttons = new ArrayList<>();

        EventHandler<KeyEvent> keyboardHandler =
                event -> handleKeyboardInput(event, scene, buttons);

        Runnable dismissOverlay = () -> {
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, keyboardHandler);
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
        buttonGrid.getStyleClass().add("adventure-win-button-grid");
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

        scene.addEventFilter(KeyEvent.KEY_PRESSED, keyboardHandler);
        buttons.getFirst().requestFocus();
    }

    private static StackPane findBoardPane(Scene scene) {

        Objects.requireNonNull(scene, "Gameplay scene must not be null.");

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

    private static void installStylesheet(Scene scene) {

        String stylesheet = Objects.requireNonNull(
                AdventureWinDialog.class.getResource(STYLESHEET),
                "Adventure victory stylesheet is missing."
        ).toExternalForm();

        if (!scene.getStylesheets().contains(stylesheet)) {
            scene.getStylesheets().add(stylesheet);
        }
    }

    private static VBox createStatistic(String heading, String value) {

        Label headingLabel = new Label(heading);
        headingLabel.getStyleClass().add("adventure-win-stat-heading");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("adventure-win-stat-value");

        VBox statistic = new VBox(3, headingLabel, valueLabel);
        statistic.getStyleClass().add("adventure-win-statistic");
        statistic.setAlignment(Pos.CENTER);
        statistic.setPrefWidth(115);

        return statistic;
    }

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

            int currentIndex = buttons.indexOf(scene.getFocusOwner());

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
                            : Math.floorMod(currentIndex + direction, buttons.size());

            buttons.get(nextIndex).requestFocus();
        }

        event.consume();
    }
}