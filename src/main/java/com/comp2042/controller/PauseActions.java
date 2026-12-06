package com.comp2042.controller;

import com.comp2042.model.GameState;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Coordinates the shared pause-menu and keyboard actions
 * for an active gameplay session.
 *
 * <p>F01 - Centralises pause, resume and main-menu
 * navigation operations so that keyboard commands
 * and graphical buttons use consistent lifecycle behaviour.</p>
 *
 * <p>Lifecycle transitions are delegated to
 * {@link PlaybackControl}. A transition notification
 * is published only when the gameplay state changes.</p>
 *
 * @see PlaybackControl
 * @see PauseKeyboardControl
 * @see GameState
 */
final class PauseActions {

    /** Controller responsible for gameplay lifecycle transitions. */
    private final PlaybackControl playbackControl;

    /** Supplies whether the current game has finished. */
    private final BooleanSupplier gameFinished;

    /** Publishes a transition using the previous gameplay state. */
    private final Consumer<GameState> publishTransition;

    /** Operation responsible for returning to the main menu. */
    private final Runnable navigateToMenu;

    /**
     * Creates a shared pause-action coordinator.
     *
     * <p>Gameplay operations are injected through callbacks,
     * allowing the pause actions to remain independent
     * of concrete graphical controls.</p>
     *
     * @param playbackControl the gameplay lifecycle controller
     * @param gameFinished the supplier of game completion status
     * @param publishTransition the callback receiving the previous
     *                          state after a successful transition
     * @param navigateToMenu the operation returning to the main menu
     * @throws NullPointerException if any argument is null
     */
    PauseActions(
            PlaybackControl playbackControl,
            BooleanSupplier gameFinished,
            Consumer<GameState> publishTransition,
            Runnable navigateToMenu) {

        this.playbackControl =
                Objects.requireNonNull(playbackControl);

        this.gameFinished =
                Objects.requireNonNull(gameFinished);

        this.publishTransition =
                Objects.requireNonNull(publishTransition);

        this.navigateToMenu =
                Objects.requireNonNull(navigateToMenu);
    }

    // F01 - Shared keyboard pause and resume action.

    /**
     * Attempts to toggle between running and paused gameplay.
     *
     * <p>The current lifecycle state is captured before
     * delegating the request to the playback controller.</p>
     *
     * <p>If the state changes, the transition callback
     * receives the previous state. Rejected requests
     * do not publish a transition.</p>
     */
    void toggle() {

        GameState previousState =
                playbackControl.getState();

        playbackControl.onPauseKey(
                gameFinished.getAsBoolean()
        );

        if (previousState
                != playbackControl.getState()) {

            publishTransition.accept(
                    previousState
            );
        }
    }

    // F01 - Resume button must only resume, not toggle.

    /**
     * Resumes gameplay only when the session is paused.
     *
     * <p>Unlike a general toggle operation, this method
     * cannot pause an already running game. This prevents
     * a resume-button action from accidentally triggering
     * another pause.</p>
     *
     * <p>The existing toggle operation is reused after
     * confirming that the current state is paused.</p>
     */
    void resume() {

        if (playbackControl.getState()
                != GameState.PAUSED) {

            return;
        }

        toggle();
    }

    // F01 - Leave the paused game through
    // the existing session-disposal mechanism.

    /**
     * Requests navigation to the main menu from paused gameplay.
     *
     * <p>The operation is ignored when the session is
     * not paused. Session disposal and navigation are
     * delegated to {@link PlaybackControl#onExit(Runnable)}
     * to preserve the existing cleanup behaviour.</p>
     */
    void exitToMenu() {

        if (playbackControl.getState()
                != GameState.PAUSED) {

            return;
        }

        playbackControl.onExit(
                navigateToMenu
        );
    }

    /**
     * Determines whether the current session is paused.
     *
     * @return {@code true} if the lifecycle state is
     *         {@link GameState#PAUSED}; otherwise {@code false}
     */
    boolean isPaused() {

        return playbackControl.getState()
                == GameState.PAUSED;
    }
}