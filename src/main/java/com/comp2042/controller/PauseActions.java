package com.comp2042.controller;

import com.comp2042.model.GameState;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

final class PauseActions {

    private final PlaybackControl playbackControl;

    private final BooleanSupplier gameFinished;

    private final Consumer<GameState> publishTransition;

    private final Runnable navigateToMenu;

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
    void resume() {

        if (playbackControl.getState()
                != GameState.PAUSED) {

            return;
        }

        toggle();
    }

    // F01 - Leave the paused game through
    // the existing session-disposal mechanism.
    void exitToMenu() {

        if (playbackControl.getState()
                != GameState.PAUSED) {

            return;
        }

        playbackControl.onExit(
                navigateToMenu
        );
    }

    boolean isPaused() {

        return playbackControl.getState()
                == GameState.PAUSED;
    }
}