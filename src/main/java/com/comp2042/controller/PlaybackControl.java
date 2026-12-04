
package com.comp2042.controller;

import com.comp2042.model.GameState;
import com.comp2042.model.GameStateMachine;

import java.util.function.BooleanSupplier;

public class PlaybackControl {

    // R09 - Delegate lifecycle state management.
    private final GameStateMachine stateMachine =
            new GameStateMachine();

    private final Runnable play;

    private final Runnable pause;

    private final Runnable stop;

    public PlaybackControl(
            Runnable play,
            Runnable pause,
            Runnable stop) {

        this.play = play;

        this.pause = pause;

        this.stop = stop;
    }

    // R09 - Expose the current lifecycle state.
    public GameState getState() {

        return stateMachine.getState();
    }

    // B13/R09 - Preserve movement-input acceptance.
    public boolean onArrow(boolean finished) {

        if (finished
                || !stateMachine.acceptsMovementInput()) {

            return false;
        }

        // Start only when the session is ready.
        if (stateMachine.canStart()) {

            play.run();

            stateMachine.start();
        }

        return true;
    }

    // B13/R09 - Preserve pause and resume behaviour.
    public void onPauseKey(boolean finished) {

        if (finished) {

            return;
        }

        if (stateMachine.canPause()) {

            pause.run();

            stateMachine.pause();

        } else if (stateMachine.canResume()) {

            play.run();

            stateMachine.resume();
        }
    }

    // B13/R09 - Reset any non-disposed session.
    public void reset() {

        if (!stateMachine.canReset()) {

            return;
        }

        stop.run();

        stateMachine.reset();
    }

    // B14 - Dispose before returning to the menu.
    public void onExit(Runnable navigateToMenu) {

        if (dispose()) {

            navigateToMenu.run();
        }
    }

    // B14/R09 - Preserve idempotent disposal.
    public boolean dispose() {

        if (!stateMachine.dispose()) {

            return false;
        }

        stop.run();

        return true;
    }

    public boolean isDisposed() {

        return stateMachine.isDisposed();
    }

    // B15/R09 - Stop completed game sessions.
    public boolean checkFinished(boolean finished) {

        if (stateMachine.isTerminated()) {

            return true;
        }

        if (finished) {

            stateMachine.finish();

            stop.run();

            return true;
        }

        return false;
    }

    // B15 - Preserve display-update and
    // termination-check ordering.
    public void completeTick(
            Runnable updateDisplay,
            BooleanSupplier finished) {

        updateDisplay.run();

        checkFinished(
                finished.getAsBoolean()
        );
    }
}
