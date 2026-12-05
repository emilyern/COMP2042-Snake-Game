package com.comp2042.controller;

import com.comp2042.model.Difficulty;

import javafx.fxml.FXML;

import java.util.Objects;
import java.util.function.Consumer;

public final class DifficultySelectionController {

    private Consumer<Difficulty> difficultySelectionAction;

    private Runnable backAction;

    public void configure(
            Consumer<Difficulty> difficultySelectionAction,
            Runnable backAction) {

        Objects.requireNonNull(
                difficultySelectionAction,
                "Difficulty selection action must not be null"
        );

        Objects.requireNonNull(
                backAction,
                "Back action must not be null"
        );

        this.difficultySelectionAction =
                difficultySelectionAction;

        this.backAction =
                backAction;
    }

    @FXML
    public void handleEasy() {

        selectDifficulty(Difficulty.EASY);
    }

    @FXML
    public void handleNormal() {

        selectDifficulty(Difficulty.NORMAL);
    }

    @FXML
    public void handleHard() {

        selectDifficulty(Difficulty.HARD);
    }

    @FXML
    public void handleBack() {

        if (backAction == null) {

            throw new IllegalStateException(
                    "Difficulty selection controller is not configured"
            );
        }

        backAction.run();
    }

    private void selectDifficulty(Difficulty difficulty) {

        if (difficultySelectionAction == null) {

            throw new IllegalStateException(
                    "Difficulty selection controller is not configured"
            );
        }

        difficultySelectionAction.accept(difficulty);
    }
}