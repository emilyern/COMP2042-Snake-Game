
package com.comp2042.controller;

public class PlaybackControl {

    private enum State {
        READY,
        RUNNING,
        PAUSED,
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

        if (finished || state == State.DISPOSED) {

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

            case DISPOSED:
                break;
        }
    }

    public void reset() {

        // Disposed sessions cannot be restarted.
        if (state == State.DISPOSED) {

            return;
        }

        stop.run();

        state = State.READY;
    }

    public void onExit(Runnable navigateToMenu) {

        // Navigate only after successful disposal.
        if (dispose()) {

            navigateToMenu.run();
        }
    }

    public boolean dispose() {

        // Prevent duplicate disposal operations.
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
}
