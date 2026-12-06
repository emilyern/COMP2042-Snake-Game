package com.comp2042.controller;

import java.util.Objects;

// F02 - Independent main menu actions.

/**
 * Coordinates the primary actions available from the main menu.
 *
 * <p>Menu operations are supplied through callbacks, allowing
 * navigation behaviour to remain independent of JavaFX
 * controls and concrete scene implementations.</p>
 *
 * <p>This separation supports independent testing of menu
 * actions without creating the graphical interface.</p>
 *
 * @see MainMenuController
 */
final class MenuActions {

    /** Operation invoked when the player selects Play. */
    private final Runnable playAction;

    /** Operation displaying the game instructions. */
    private final Runnable instructionsAction;

    /** Operation displaying the application settings. */
    private final Runnable settingsAction;

    /**
     * Creates a coordinator for the primary menu actions.
     *
     * @param playAction the operation starting game selection
     * @param instructionsAction the operation displaying instructions
     * @param settingsAction the operation displaying settings
     * @throws NullPointerException if any action is null
     */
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

    /**
     * Executes the configured play action.
     */
    void playGame() {

        playAction.run();
    }

    /**
     * Executes the configured instructions action.
     */
    void showInstructions() {

        instructionsAction.run();
    }

    /**
     * Executes the configured settings action.
     */
    void showSettings() {

        settingsAction.run();
    }
}