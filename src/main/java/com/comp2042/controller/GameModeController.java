package com.comp2042.controller;

import com.comp2042.model.GameMode;

import javafx.fxml.FXML;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Handles player interactions on the game mode selection screen.
 *
 * <p>Players can select Adventure Mode, Endless Mode or
 * return to the preceding menu.</p>
 *
 * <p>Selection and navigation operations are supplied
 * through callbacks. The controller reports the selected
 * mode without directly constructing gameplay sessions
 * or managing scene transitions.</p>
 *
 * <p>The controller must be configured before its event
 * handlers are invoked.</p>
 *
 * @see GameMode
 * @see MainMenuController
 */
public final class GameModeController {

    /** Callback receiving the selected gameplay mode. */
    private Consumer<GameMode> modeSelectionAction;

    /** Operation returning to the preceding menu. */
    private Runnable backAction;

    /**
     * Configures mode selection and back navigation.
     *
     * <p>Both callbacks are validated before being stored.</p>
     *
     * @param modeSelectionAction the callback receiving
     *                            the selected game mode
     * @param backAction the operation returning to the preceding menu
     * @throws NullPointerException if either callback is null
     */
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

    /**
     * Handles selection of Adventure Mode.
     *
     * @throws IllegalStateException if the controller
     *         has not been configured
     */
    @FXML
    public void handleAdventure() {

        selectMode(GameMode.ADVENTURE);
    }

    /**
     * Handles selection of Endless Mode.
     *
     * @throws IllegalStateException if the controller
     *         has not been configured
     */
    @FXML
    public void handleEndless() {

        selectMode(GameMode.ENDLESS);
    }

    /**
     * Executes the configured back-navigation action.
     *
     * @throws IllegalStateException if the back action
     *         has not been configured
     */
    @FXML
    public void handleBack() {

        if (backAction == null) {

            throw new IllegalStateException(
                    "Game mode controller is not configured"
            );
        }

        backAction.run();
    }

    /**
     * Forwards the selected mode to the configured callback.
     *
     * @param gameMode the gameplay mode selected by the player
     * @throws IllegalStateException if the mode selection
     *         action has not been configured
     */
    private void selectMode(GameMode gameMode) {

        if (modeSelectionAction == null) {

            throw new IllegalStateException(
                    "Game mode controller is not configured"
            );
        }

        modeSelectionAction.accept(gameMode);
    }
}