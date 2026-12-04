package com.comp2042.controller;

import java.util.Objects;

// F02 - Independent main menu actions.
final class MenuActions {

    private final Runnable playAction;

    private final Runnable instructionsAction;

    private final Runnable settingsAction;

    MenuActions(
            Runnable playAction,
            Runnable instructionsAction,
            Runnable settingsAction) {

        this.playAction =
                Objects.requireNonNull(playAction);

        this.instructionsAction =
                Objects.requireNonNull(instructionsAction);

        this.settingsAction =
                Objects.requireNonNull(settingsAction);
    }

    void playGame() {

        playAction.run();
    }

    void showInstructions() {

        instructionsAction.run();
    }

    void showSettings() {

        settingsAction.run();
    }
}