
package com.comp2042.controller;

public class PlaybackControl {

    private enum State {
        READY,
        RUNNING,
        PAUSED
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

        if (finished || state == State.PAUSED) {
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
        }
    }

    public void reset() {

        stop.run();

        state = State.READY;
    }

    // B14 - Extract existing exit behaviour for testing.
    public void onExit(Runnable navigateToMenu) {

        navigateToMenu.run();
    }
}
