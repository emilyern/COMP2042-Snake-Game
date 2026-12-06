package com.comp2042.controller;

// F01 - Process one pause action per physical key press.

/**
 * Prevents repeated pause actions while a keyboard key
 * remains pressed.
 *
 * <p>A physical key press may generate multiple keyboard
 * events through the operating system's key-repeat
 * behaviour. This guard records whether the key is
 * already pressed so that repeated events do not trigger
 * additional pause or resume operations.</p>
 *
 * <p>A release or reset clears the pressed state,
 * allowing the next physical key press to be accepted.</p>
 *
 * @see PauseKeyboardControl
 */
final class PauseKeyGuard {

    /** Whether the current physical key press has been accepted. */
    private boolean pressed;

    /**
     * Attempts to register a new physical key press.
     *
     * <p>If the key is already marked as pressed,
     * the repeated event is rejected.</p>
     *
     * @return {@code true} if this is the first accepted
     *         press since release or reset;
     *         otherwise {@code false}
     */
    boolean press() {

        if (pressed) {

            return false;
        }

        pressed = true;

        return true;
    }

    /**
     * Records the release of the guarded keyboard key.
     *
     * <p>The next press may be accepted as a new
     * physical key action.</p>
     */
    void release() {

        pressed = false;
    }

    /**
     * Clears the recorded key-press state.
     *
     * <p>This operation allows the guard to return to
     * its initial state independently of a physical
     * keyboard release event.</p>
     */
    void reset() {

        pressed = false;
    }

    /**
     * Determines whether the guarded key is currently
     * recorded as pressed.
     *
     * @return {@code true} if the key press is recorded
     */
    boolean isPressed() {

        return pressed;
    }
}