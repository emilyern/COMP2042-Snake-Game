package com.comp2042.controller;

import com.comp2042.model.GameState;
import com.comp2042.model.GameStateMachine;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/**
 * Coordinates gameplay lifecycle transitions and playback operations.
 *
 * <p>Lifecycle validation is delegated to
 * {@link GameStateMachine}, while animation playback,
 * pausing and stopping are performed through injected
 * callbacks.</p>
 *
 * <p>This separation allows lifecycle behaviour to be
 * tested independently of JavaFX animation components.</p>
 *
 * <p>R13 - Successful state changes can be reported to
 * an external observer through a transition callback.
 * The callback receives both the previous and current
 * gameplay states.</p>
 *
 * <p>F11 - Restored sessions can be initialised directly
 * in the paused state without starting animation playback.</p>
 *
 * @see GameStateMachine
 * @see GameState
 * @see InputHandler
 * @see PauseActions
 */
public class PlaybackControl {

    /** State machine governing valid gameplay transitions. */
    private final GameStateMachine stateMachine =
            new GameStateMachine();

    /** Operation starting or resuming gameplay playback. */
    private final Runnable play;

    /** Operation temporarily suspending gameplay playback. */
    private final Runnable pause;

    /** Operation stopping gameplay playback. */
    private final Runnable stop;

    // R13 - Observe successful lifecycle transitions.

    /**
     * Observer callback receiving the previous and current
     * states whenever a lifecycle transition occurs.
     */
    private final BiConsumer<GameState, GameState>
            stateChanged;

    // Preserve the existing constructor and regression tests.

    /**
     * Creates a playback controller without a registered
     * lifecycle observer.
     *
     * <p>This constructor preserves compatibility with
     * existing callers and regression tests by supplying
     * a no-operation transition callback.</p>
     *
     * @param play the operation starting or resuming playback
     * @param pause the operation pausing playback
     * @param stop the operation stopping playback
     */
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

    /**
     * Creates a playback controller with a lifecycle observer.
     *
     * <p>Playback operations and the transition observer
     * are supplied through constructor dependency injection.
     * The controller creates its own state machine to
     * maintain valid gameplay lifecycle transitions.</p>
     *
     * @param play the operation starting or resuming playback
     * @param pause the operation pausing playback
     * @param stop the operation stopping playback
     * @param stateChanged the callback receiving the previous
     *                     and current gameplay states
     * @throws NullPointerException if the observer callback is null
     */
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

    /**
     * Returns the current gameplay lifecycle state.
     *
     * @return the state maintained by the internal state machine
     */
    public GameState getState() {

        return stateMachine.getState();
    }

    // R13 - Notify only when the lifecycle state changes.

    /**
     * Reports a lifecycle transition to the registered observer.
     *
     * <p>The observer is invoked only when the current
     * state differs from the supplied previous state.
     * Operations that leave the state unchanged do not
     * generate transition notifications.</p>
     *
     * @param previous the lifecycle state before the operation
     */
    private void notifyStateChange(GameState previous) {

        GameState current = stateMachine.getState();

        if (previous != current) {

            stateChanged.accept(previous, current);
        }
    }

    // B13/R09 - Preserve movement-input acceptance.

    /**
     * Determines whether a movement command may be processed.
     *
     * <p>Movement requests are rejected when gameplay has
     * finished or the current lifecycle state does not
     * accept movement input.</p>
     *
     * <p>If the session is ready, playback is started and
     * the state machine transitions to the running state.
     * The successful transition is then reported to the
     * registered observer.</p>
     *
     * <p>Movement requests during an already running
     * session are accepted without restarting playback.</p>
     *
     * <p>This method does not validate a specific movement
     * direction or move the snake.</p>
     *
     * @param finished whether the game has finished
     * @return {@code true} if movement input may be processed;
     *         otherwise {@code false}
     */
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

    /**
     * Attempts to pause or resume the current gameplay session.
     *
     * <p>Finished gameplay rejects the request. Running
     * gameplay invokes the pause operation and transitions
     * to the paused state. Paused gameplay invokes the
     * play operation and returns to the running state.</p>
     *
     * <p>Other lifecycle states do not accept the request.
     * Successful transitions are reported to the observer.</p>
     *
     * @param finished whether the game has finished
     */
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

    /**
     * F11 - Prepares restored gameplay without starting playback.
     *
     * <p>A newly created session transitions directly from
     * the ready state to the paused state. The animation
     * playback callback is not invoked.</p>
     *
     * <p>This allows a saved game to be reconstructed and
     * presented to the player before active movement resumes.</p>
     *
     * @throws IllegalStateException if the session is not
     *         in its initial ready state
     */
    public void restorePaused() {
        GameState previous = getState();
        if (!stateMachine.restorePaused()) {
            throw new IllegalStateException("Only a new session can be restored");
        }
        notifyStateChange(previous);
    }

    // B13/R09 - Reset any non-disposed session.

    /**
     * Resets the playback lifecycle to its initial state.
     *
     * <p>Disposed sessions cannot be reset. For other
     * sessions, playback is stopped before the state
     * machine returns to the ready state.</p>
     *
     * <p>The observer is notified only when the reset
     * produces a different lifecycle state.</p>
     *
     * <p>Resetting gameplay data such as the snake,
     * score and obstacles remains the responsibility
     * of the calling controller.</p>
     */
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

    /**
     * Disposes the current gameplay session before
     * invoking the supplied navigation operation.
     *
     * <p>Navigation occurs only when disposal succeeds.
     * Repeated exit requests from an already disposed
     * session do not invoke navigation again.</p>
     *
     * @param navigateToMenu the operation returning to the main menu
     */
    public void onExit(Runnable navigateToMenu) {

        if (dispose()) {

            navigateToMenu.run();
        }
    }

    // B14/R09 - Preserve idempotent disposal.

    /**
     * Permanently disposes the gameplay session.
     *
     * <p>Once the state machine accepts disposal, playback
     * is stopped and the transition observer is notified.</p>
     *
     * <p>Subsequent disposal requests are rejected without
     * stopping playback or publishing another transition.</p>
     *
     * @return {@code true} if the session was newly disposed;
     *         {@code false} if it was already disposed
     */
    public boolean dispose() {

        GameState previous = getState();

        if (!stateMachine.dispose()) {

            return false;
        }

        stop.run();

        notifyStateChange(previous);

        return true;
    }

    /**
     * Determines whether the gameplay session has been disposed.
     *
     * @return {@code true} if the session is permanently disposed
     */
    public boolean isDisposed() {

        return stateMachine.isDisposed();
    }

    // B15/R09 - Stop completed game sessions.

    /**
     * Checks whether gameplay has terminated and stops
     * newly finished sessions.
     *
     * <p>Already finished or disposed sessions immediately
     * return true without repeating the stop operation.</p>
     *
     * <p>If the session has not terminated but the supplied
     * completion condition is true, the state machine is
     * marked finished, playback is stopped and the
     * successful transition is reported to the observer.</p>
     *
     * @param finished whether the gameplay completion
     *                 condition has been satisfied
     * @return {@code true} if gameplay is terminated or
     *         becomes finished during this operation;
     *         otherwise {@code false}
     */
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

    /**
     * Completes a gameplay tick by updating presentation
     * before checking the game completion condition.
     *
     * <p>The supplied display operation is executed first.
     * The completion condition is then evaluated and passed
     * to {@link #checkFinished(boolean)}.</p>
     *
     * <p>This ordering preserves the existing display-update
     * behaviour when a movement tick ends the game.</p>
     *
     * @param updateDisplay the operation updating gameplay presentation
     * @param finished the supplier of the game completion condition
     */
    public void completeTick(
            Runnable updateDisplay,
            BooleanSupplier finished) {

        updateDisplay.run();

        checkFinished(
                finished.getAsBoolean()
        );
    }
}