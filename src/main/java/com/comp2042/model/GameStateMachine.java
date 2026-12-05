
package com.comp2042.model;

public final class GameStateMachine {

    private GameState state = GameState.READY;

    public GameState getState() {

        return state;
    }

    // R09 - Lifecycle transition queries.

    public boolean canStart() {

        return state == GameState.READY;
    }

    public boolean canPause() {

        return state == GameState.RUNNING;
    }

    public boolean canResume() {

        return state == GameState.PAUSED;
    }

    public boolean canReset() {

        return state != GameState.DISPOSED;
    }

    public boolean acceptsMovementInput() {

        return state == GameState.READY
                || state == GameState.RUNNING;
    }

    public boolean isFinished() {

        return state == GameState.FINISHED;
    }

    public boolean isDisposed() {

        return state == GameState.DISPOSED;
    }

    public boolean isTerminated() {

        return isFinished() || isDisposed();
    }

    // R09 - Start transition.
    public boolean start() {

        if (!canStart()) {

            return false;
        }

        state = GameState.RUNNING;

        return true;
    }

    // R09 - Pause transition.
    public boolean pause() {

        if (!canPause()) {

            return false;
        }

        state = GameState.PAUSED;

        return true;
    }

    /** F11 - A loaded session starts paused without running a movement tick. */
    public boolean restorePaused() {
        if (state != GameState.READY) return false;
        state = GameState.PAUSED;
        return true;
    }

    // R09 - Resume transition.
    public boolean resume() {

        if (!canResume()) {

            return false;
        }

        state = GameState.RUNNING;

        return true;
    }

    // R09 - Finish an active game session.
    public boolean finish() {

        if (isTerminated()) {

            return false;
        }

        state = GameState.FINISHED;

        return true;
    }

    // R09 - Reset any non-disposed session.
    public boolean reset() {

        if (!canReset()) {

            return false;
        }

        state = GameState.READY;

        return true;
    }

    // R09 - Permanently dispose the game session.
    public boolean dispose() {

        if (isDisposed()) {

            return false;
        }

        state = GameState.DISPOSED;

        return true;
    }
}
