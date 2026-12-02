
package com.comp2042.controller;

import java.util.function.BooleanSupplier;

public class PlaybackControl {

    private enum State {
        READY,
        RUNNING,
        PAUSED,
        FINISHED,
        DISPOSED
    }

    private State state = State.READY;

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

    public boolean onArrow(boolean finished) {

        if (finished
                || state == State.PAUSED
                || state == State.FINISHED
                || state == State.DISPOSED) {

            return false;
        }

        if (state == State.READY) {

            play.run();

            state = State.RUNNING;
        }

        return true;
    }

    public void onPauseKey(boolean finished) {

        if (finished) {

            return;
        }

        switch (state) {

            case READY:
                break;

            case RUNNING:
                pause.run();

                state = State.PAUSED;
                break;

            case PAUSED:
                play.run();

                state = State.RUNNING;
                break;

            case FINISHED:
            case DISPOSED:
                break;
        }
    }

    public void reset() {

        if (state == State.DISPOSED) {

            return;
        }

        stop.run();

        state = State.READY;
    }

    public void onExit(Runnable navigateToMenu) {

        if (dispose()) {

            navigateToMenu.run();
        }
    }

    public boolean dispose() {

        if (state == State.DISPOSED) {

            return false;
        }

        state = State.DISPOSED;

        stop.run();

        return true;
    }

    public boolean isDisposed() {

        return state == State.DISPOSED;
    }

    // B15 - Terminate animation when gameplay finishes.
    public boolean checkFinished(boolean finished) {

        if (state == State.DISPOSED
                || state == State.FINISHED) {

            return true;
        }

        if (finished) {

            state = State.FINISHED;

            stop.run();

            return true;
        }

        return false;
    }

    // B15 - Preserve final display updates before termination.
    public void completeTick(
            Runnable updateDisplay,
            BooleanSupplier finished) {

        updateDisplay.run();

        checkFinished(finished.getAsBoolean());
    }
}
