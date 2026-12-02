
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

        // Ignore input when the game is finished or paused.
        if (finished || state == State.PAUSED) {
            return false;
        }

        // Start animation only when the game is ready.
        if (state == State.READY) {

            play.run();

            state = State.RUNNING;
        }

        return true;
    }

    public void onPauseKey(boolean finished) {

        // Finished games cannot be paused or resumed.
        if (finished) {
            return;
        }

        switch (state) {

            case READY:
                // Gameplay has not started.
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
}
