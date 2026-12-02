
package com.comp2042.controller;

public class PlaybackControl {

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

        if (finished) {
            return false;
        }

        play.run();

        return true;
    }

    public void onPauseKey(boolean finished) {

        stop.run();
    }

    public void reset() {

        stop.run();
    }
}
