
package com.comp2042.controller;

import com.comp2042.model.GameState;
import com.comp2042.model.GameStateMachine;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

public class PlaybackControl {

    private final GameStateMachine stateMachine =
            new GameStateMachine();

    private final Runnable play;

    private final Runnable pause;

    private final Runnable stop;

    // R13 - Observe successful lifecycle transitions.
    private final BiConsumer<GameState, GameState>
            stateChanged;

    // Preserve the existing constructor and regression tests.
    public PlaybackControl(
            Runnable play,
            Runnable pause,
            Runnable stop) {

        this(
                play,
                pause,
                stop,
                (previous, current) -> {
                    // No observer registered.
                }
        );
    }

    // R13 - Optional lifecycle observer.
    public PlaybackControl(
            Runnable play,
            Runnable pause,
            Runnable stop,
            BiConsumer<GameState, GameState> stateChanged) {

        this.play = play;

        this.pause = pause;

        this.stop = stop;

        this.stateChanged =
                Objects.requireNonNull(stateChanged);
    }

    public GameState getState() {

        return stateMachine.getState();
    }

    // R13 - Notify only when the lifecycle state changes.
    private void notifyStateChange(GameState previous) {

        GameState current = stateMachine.getState();

        if (previous != current) {

            stateChanged.accept(previous, current);
        }
    }

    // B13/R09 - Preserve movement-input acceptance.
    public boolean onArrow(boolean finished) {

        if (finished
                || !stateMachine.acceptsMovementInput()) {

            return false;
        }

        if (stateMachine.canStart()) {

            GameState previous = getState();

            play.run();

            stateMachine.start();

            notifyStateChange(previous);
        }

        return true;
    }

    // B13/R09 - Preserve pause and resume behaviour.
    public void onPauseKey(boolean finished) {

        if (finished) {

            return;
        }

        GameState previous = getState();

        if (stateMachine.canPause()) {

            pause.run();

            stateMachine.pause();

            notifyStateChange(previous);

        } else if (stateMachine.canResume()) {

            play.run();

            stateMachine.resume();

            notifyStateChange(previous);
        }
    }

    /** F11 - Prepare restored gameplay without starting playback. */
    public void restorePaused() {
        GameState previous = getState();
        if (!stateMachine.restorePaused()) {
            throw new IllegalStateException("Only a new session can be restored");
        }
        notifyStateChange(previous);
    }

    // B13/R09 - Reset any non-disposed session.
    public void reset() {

        if (!stateMachine.canReset()) {

            return;
        }

        GameState previous = getState();

        stop.run();

        stateMachine.reset();

        notifyStateChange(previous);
    }

    // B14 - Dispose before menu navigation.
    public void onExit(Runnable navigateToMenu) {

        if (dispose()) {

            navigateToMenu.run();
        }
    }

    // B14/R09 - Preserve idempotent disposal.
    public boolean dispose() {

        GameState previous = getState();

        if (!stateMachine.dispose()) {

            return false;
        }

        stop.run();

        notifyStateChange(previous);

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

            GameState previous = getState();

            stateMachine.finish();

            stop.run();

            notifyStateChange(previous);

            return true;
        }

        return false;
    }

    // B15 - Preserve display-update ordering.
    public void completeTick(
            Runnable updateDisplay,
            BooleanSupplier finished) {

        updateDisplay.run();

        checkFinished(
                finished.getAsBoolean()
        );
    }
}
