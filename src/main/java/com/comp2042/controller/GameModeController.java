package com.comp2042.controller;

import com.comp2042.model.GameMode;

import javafx.fxml.FXML;

import java.util.Objects;
import java.util.function.Consumer;

public final class GameModeController {

    private Consumer<GameMode> modeSelectionAction;

    private Runnable backAction;

    public void configure(
            Consumer<GameMode> modeSelectionAction,
            Runnable backAction) {

        Objects.requireNonNull(modeSelectionAction);

        Objects.requireNonNull(backAction);

        this.modeSelectionAction =
                modeSelectionAction;

        this.backAction =
                backAction;
    }

    @FXML
    public void handleAdventure() {

        selectMode(GameMode.ADVENTURE);
    }

    @FXML
    public void handleEndless() {

        selectMode(GameMode.ENDLESS);
    }

    @FXML
    public void handleBack() {

        if (backAction == null) {

            throw new IllegalStateException(
                    "Game mode controller is not configured"
            );
        }

        backAction.run();
    }

    private void selectMode(GameMode gameMode) {

        if (modeSelectionAction == null) {

            throw new IllegalStateException(
                    "Game mode controller is not configured"
            );
        }

        modeSelectionAction.accept(gameMode);
    }
}