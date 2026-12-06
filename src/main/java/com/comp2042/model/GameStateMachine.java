package com.comp2042.model;

/**
 * Manages the lifecycle transitions of a game session.
 *
 * <p>This class implements an explicit finite-state machine
 * using {@link GameState}. It centralises the rules governing
 * when a session may start, pause, resume, finish, reset
 * or be disposed.</p>
 *
 * <p>Transition methods return a Boolean result indicating
 * whether the requested transition was accepted. Rejected
 * transitions leave the existing state unchanged.</p>
 *
 * <p>The state machine manages lifecycle state only.
 * Animation, input handling, graphical overlays and other
 * gameplay side effects are handled by external components.</p>
 *
 * @see GameState
 * @see GameOutcome
 */
public final class GameStateMachine {

    /** Current lifecycle state, initially ready to start. */
    private GameState state = GameState.READY;

    /**
     * Returns the current lifecycle state.
     *
     * @return the current game state
     */
    public GameState getState() {

        return state;
    }

    // R09 - Lifecycle transition queries.

    /**
     * Determines whether the game can be started.
     *
     * @return {@code true} if the session is in
     *         {@link GameState#READY}
     */
    public boolean canStart() {

        return state == GameState.READY;
    }

    /**
     * Determines whether the game can be paused.
     *
     * @return {@code true} if the session is in
     *         {@link GameState#RUNNING}
     */
    public boolean canPause() {

        return state == GameState.RUNNING;
    }

    /**
     * Determines whether a paused game can be resumed.
     *
     * @return {@code true} if the session is in
     *         {@link GameState#PAUSED}
     */
    public boolean canResume() {

        return state == GameState.PAUSED;
    }

    /**
     * Determines whether the session can be reset.
     *
     * <p>A disposed session cannot be reused.</p>
     *
     * @return {@code true} if the session has not been disposed
     */
    public boolean canReset() {

        return state != GameState.DISPOSED;
    }

    /**
     * Determines whether movement input is permitted
     * in the current lifecycle state.
     *
     * <p>Movement input is accepted while the session
     * is ready or running. Input is rejected while
     * the session is paused, finished or disposed.</p>
     *
     * @return {@code true} if movement input is permitted
     */
    public boolean acceptsMovementInput() {

        return state == GameState.READY
                || state == GameState.RUNNING;
    }

    /**
     * Determines whether the game has finished.
     *
     * @return {@code true} if the session is in
     *         {@link GameState#FINISHED}
     */
    public boolean isFinished() {

        return state == GameState.FINISHED;
    }

    /**
     * Determines whether the session has been disposed.
     *
     * @return {@code true} if the session is in
     *         {@link GameState#DISPOSED}
     */
    public boolean isDisposed() {

        return state == GameState.DISPOSED;
    }

    /**
     * Determines whether the current gameplay session
     * is no longer active.
     *
     * <p>Both finished and disposed sessions are treated
     * as terminated. However, a finished session may
     * still be reset, whereas a disposed session cannot.</p>
     *
     * @return {@code true} if the session is finished
     *         or disposed
     */
    public boolean isTerminated() {

        return isFinished() || isDisposed();
    }

    // R09 - Start transition.

    /**
     * Attempts to start the game.
     *
     * <p>Only a ready session can transition to the
     * running state.</p>
     *
     * @return {@code true} if the transition from READY
     *         to RUNNING succeeds; otherwise {@code false}
     */
    public boolean start() {

        if (!canStart()) {

            return false;
        }

        state = GameState.RUNNING;

        return true;
    }

    // R09 - Pause transition.

    /**
     * Attempts to pause the game.
     *
     * <p>Only a running session can transition to
     * the paused state.</p>
     *
     * @return {@code true} if the transition from RUNNING
     *         to PAUSED succeeds; otherwise {@code false}
     */
    public boolean pause() {

        if (!canPause()) {

            return false;
        }

        state = GameState.PAUSED;

        return true;
    }

    /**
     * Initialises a restored game directly in the paused state.
     *
     * <p>This transition is used by the Save and Load
     * Game feature. A restored session does not need to
     * enter the running state before being paused.</p>
     *
     * <p>No gameplay movement is performed by this
     * state transition.</p>
     *
     * @return {@code true} if the transition from READY
     *         to PAUSED succeeds; otherwise {@code false}
     */
    public boolean restorePaused() {
        if (state != GameState.READY) return false;
        state = GameState.PAUSED;
        return true;
    }

    // R09 - Resume transition.

    /**
     * Attempts to resume a paused game.
     *
     * <p>Only a paused session can transition back
     * to the running state.</p>
     *
     * @return {@code true} if the transition from PAUSED
     *         to RUNNING succeeds; otherwise {@code false}
     */
    public boolean resume() {

        if (!canResume()) {

            return false;
        }

        state = GameState.RUNNING;

        return true;
    }

    // R09 - Finish an active game session.

    /**
     * Attempts to mark the current session as finished.
     *
     * <p>Ready, running and paused sessions may be
     * marked as finished. Already finished or disposed
     * sessions reject the transition.</p>
     *
     * @return {@code true} if the transition to FINISHED
     *         succeeds; otherwise {@code false}
     */
    public boolean finish() {

        if (isTerminated()) {

            return false;
        }

        state = GameState.FINISHED;

        return true;
    }

    // R09 - Reset any non-disposed session.

    /**
     * Attempts to reset the session lifecycle.
     *
     * <p>Any non-disposed session can return to the
     * ready state. Resetting an already ready session
     * is also permitted.</p>
     *
     * <p>This operation resets only the lifecycle state.
     * The caller is responsible for resetting scores,
     * snake positions, obstacles and other gameplay data.</p>
     *
     * @return {@code true} if the reset is accepted;
     *         otherwise {@code false}
     */
    public boolean reset() {

        if (!canReset()) {

            return false;
        }

        state = GameState.READY;

        return true;
    }

    // R09 - Permanently dispose the game session.

    /**
     * Permanently marks the session as disposed.
     *
     * <p>Disposal is accepted from any state except
     * DISPOSED. Once disposed, the session cannot be
     * started, resumed or reset.</p>
     *
     * <p>This operation changes the lifecycle state only;
     * external components remain responsible for releasing
     * graphical, animation and audio resources.</p>
     *
     * @return {@code true} if disposal succeeds;
     *         otherwise {@code false}
     */
    public boolean dispose() {

        if (isDisposed()) {

            return false;
        }

        state = GameState.DISPOSED;

        return true;
    }
}