package com.comp2042.controller;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelProgression;
import com.comp2042.model.level.LevelRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;

import java.util.Objects;
import java.util.function.IntConsumer;

public final class LevelSelectionController {

    @FXML
    private GridPane levelGrid;

    private LevelProgression progression;

    private IntConsumer levelSelectionAction;

    private Runnable backAction;

    public void configure(
            LevelProgression progression,
            IntConsumer levelSelectionAction,
            Runnable backAction) {

        configureActions(
                progression,
                levelSelectionAction,
                backAction
        );

        renderLevels();
    }

    // Independent configuration for unit testing.
    void configureActions(
            LevelProgression progression,
            IntConsumer levelSelectionAction,
            Runnable backAction) {

        Objects.requireNonNull(progression);
        Objects.requireNonNull(levelSelectionAction);
        Objects.requireNonNull(backAction);

        this.progression = progression;
        this.levelSelectionAction = levelSelectionAction;
        this.backAction = backAction;
    }

    boolean selectLevel(int levelNumber) {

        ensureConfigured();

        if (!progression.isUnlocked(levelNumber)) {
            return false;
        }

        levelSelectionAction.accept(levelNumber);

        return true;
    }

    @FXML
    public void handleBack() {

        ensureConfigured();

        backAction.run();
    }

    private void ensureConfigured() {

        if (progression == null) {
            throw new IllegalStateException(
                    "Level selection controller is not configured"
            );
        }
    }

    private void renderLevels() {

        levelGrid.getChildren().clear();

        for (LevelConfig level
                : LevelRepository.getLevels()) {

            int index = level.levelNumber() - 1;

            Button button = createLevelButton(level);

            levelGrid.add(
                    button,
                    index % 3,
                    index / 3
            );
        }
    }

    private Button createLevelButton(LevelConfig level) {

        int number = level.levelNumber();

        boolean unlocked =
                progression.isUnlocked(number);

        boolean completed =
                progression.isCompleted(number);

        String status =
                completed
                        ? "Completed"
                        : unlocked ? "Unlocked" : "Locked";

        String text = """
                LEVEL %d
                %s
                %d coins
                %s
                """.formatted(
                number,
                level.name(),
                level.coinTarget(),
                status
        ).strip();

        Button button = new Button(text);

        button.setId("levelButton" + number);

        button.setPrefSize(150, 132);

        button.setDisable(!unlocked);

        button.setWrapText(true);

        button.getStyleClass().add("level-card");

        button.getStyleClass().add(
                completed
                        ? "level-completed"
                        : unlocked
                        ? "level-unlocked"
                        : "level-locked"
        );

        button.setOnAction(
                event -> selectLevel(number)
        );

        return button;
    }
}