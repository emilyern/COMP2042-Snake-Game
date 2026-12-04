package com.comp2042.controller;

// F01 - Process one pause action per physical key press.
final class PauseKeyGuard {

    private boolean pressed;

    boolean press() {

        if (pressed) {

            return false;
        }

        pressed = true;

        return true;
    }

    void release() {

        pressed = false;
    }

    void reset() {

        pressed = false;
    }

    boolean isPressed() {

        return pressed;
    }
}