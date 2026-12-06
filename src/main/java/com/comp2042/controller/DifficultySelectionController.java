package com.comp2042.controller;

import com.comp2042.model.Difficulty;

import javafx.fxml.FXML;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Handles player interactions on the Endless difficulty
 * selection screen.
 *
 * <p>Players can select Easy, Normal or Hard difficulty,
 * or return to the preceding menu.</p>
 *
 * <p>The selected difficulty is reported through a callback.
 * Movement rates and border-wrapping rules remain defined
 * by {@link Difficulty}, rather than being duplicated
 * within the graphical controller.</p>
 *
 * <p>The controller must be configured before its event
 * handlers are invoked.</p>
 *
 * @see Difficulty
 * @see GameModeController
 * @see MainMenuController
 */
public final class DifficultySelectionController {

    /** Callback receiving the selected difficulty profile. */
    private Consumer<Difficulty> difficultySelectionAction;

    /** Operation returning to the preceding menu. */
    private Runnable backAction;

    /**
     * Configures difficulty selection and back navigation.
     *
     * <p>Both callbacks are validated before being assigned,
     * preventing incomplete configuration when an argument
     * is invalid.</p>
     *
     * @param difficultySelectionAction the callback receiving
     *                                  the selected difficulty
     * @param backAction the operation returning to the preceding menu
     * @throws NullPointerException if either callback is null
     */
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

    /**
     * Handles selection of Easy difficulty.
     *
     * @throws IllegalStateException if the controller
     *         has not been configured
     */
    @FXML
    public void handleEasy() {

        selectDifficulty(Difficulty.EASY);
    }

    /**
     * Handles selection of Normal difficulty.
     *
     * @throws IllegalStateException if the controller
     *         has not been configured
     */
    @FXML
    public void handleNormal() {

        selectDifficulty(Difficulty.NORMAL);
    }

    /**
     * Handles selection of Hard difficulty.
     *
     * @throws IllegalStateException if the controller
     *         has not been configured
     */
    @FXML
    public void handleHard() {

        selectDifficulty(Difficulty.HARD);
    }

    /**
     * Executes the configured back-navigation operation.
     *
     * @throws IllegalStateException if the back action
     *         has not been configured
     */
    @FXML
    public void handleBack() {

        if (backAction == null) {

            throw new IllegalStateException(
                    "Difficulty selection controller is not configured"
            );
        }

        backAction.run();
    }

    /**
     * Forwards the selected difficulty to the configured callback.
     *
     * @param difficulty the difficulty selected by the player
     * @throws IllegalStateException if the difficulty selection
     *         action has not been configured
     */
    private void selectDifficulty(Difficulty difficulty) {

        if (difficultySelectionAction == null) {

            throw new IllegalStateException(
                    "Difficulty selection controller is not configured"
            );
        }

        difficultySelectionAction.accept(difficulty);
    }
}