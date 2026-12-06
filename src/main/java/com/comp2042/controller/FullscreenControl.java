package com.comp2042.controller;

import javafx.scene.input.KeyCode;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Coordinates fullscreen keyboard commands and layout updates.
 *
 * <p>This class separates fullscreen input handling from
 * the concrete JavaFX stage and gameplay rendering classes.</p>
 *
 * <p>Fullscreen requests are issued only when the requested
 * mode differs from the actual stage state. Layout changes
 * are applied when the stage reports its fullscreen state,
 * rather than assuming every fullscreen request succeeds.</p>
 *
 * <p>This distinction supports consistent gameplay rendering
 * when entering or leaving fullscreen mode.</p>
 *
 * @see InputHandler
 */
public class FullscreenControl {

    /** Supplies the actual fullscreen state of the stage. */
    private final BooleanSupplier actualFullscreen;

    /** Requests a change to the stage's fullscreen state. */
    private final Consumer<Boolean> requestFullscreen;

    /** Applies the layout corresponding to the actual stage state. */
    private final Consumer<Boolean> applyLayout;

    /**
     * Creates a fullscreen controller using injected
     * stage and layout operations.
     *
     * <p>The supplied callbacks allow fullscreen command
     * handling to be tested without directly creating
     * or modifying a JavaFX stage.</p>
     *
     * @param actualFullscreen the supplier of actual fullscreen state
     * @param requestFullscreen the operation requesting a fullscreen change
     * @param applyLayout the operation applying the corresponding layout
     */
    public FullscreenControl(
            BooleanSupplier actualFullscreen,
            Consumer<Boolean> requestFullscreen,
            Consumer<Boolean> applyLayout) {

        this.actualFullscreen = actualFullscreen;
        this.requestFullscreen = requestFullscreen;
        this.applyLayout = applyLayout;
    }

    /**
     * Processes a fullscreen-related keyboard command.
     *
     * <p>The plus key, numeric keypad add key and Shift
     * combined with the equals key request fullscreen mode.</p>
     *
     * <p>The minus and numeric keypad subtract keys
     * request windowed mode. F11 toggles the actual
     * fullscreen state.</p>
     *
     * <p>Recognised fullscreen commands return true even
     * when the requested state is already active and no
     * additional stage request is necessary.</p>
     *
     * @param keyCode the JavaFX keyboard code
     * @param shiftDown whether the Shift modifier is pressed
     * @return {@code true} if the key represents a recognised
     *         fullscreen command; otherwise {@code false}
     */
    public boolean handleKey(
            KeyCode keyCode,
            boolean shiftDown) {

        if (keyCode == KeyCode.PLUS
                || keyCode == KeyCode.ADD
                || (keyCode == KeyCode.EQUALS
                && shiftDown)) {

            requestMode(true);

            return true;
        }

        if (keyCode == KeyCode.MINUS
                || keyCode == KeyCode.SUBTRACT) {

            requestMode(false);

            return true;
        }

        if (keyCode == KeyCode.F11) {

            requestMode(
                    !actualFullscreen.getAsBoolean()
            );

            return true;
        }

        return false;
    }

    /**
     * Requests the specified display mode when necessary.
     *
     * <p>Redundant fullscreen requests are avoided by
     * comparing the requested state with the actual
     * stage state before invoking the supplied callback.</p>
     *
     * @param fullscreen whether fullscreen mode is requested
     */
    private void requestMode(boolean fullscreen) {

        // B19 - Avoid redundant display-mode requests.
        if (actualFullscreen.getAsBoolean()
                != fullscreen) {

            requestFullscreen.accept(fullscreen);
        }
    }

    /**
     * Applies the layout corresponding to a reported
     * change in the stage's fullscreen state.
     *
     * <p>This method synchronises gameplay presentation
     * with the actual stage state, including fullscreen
     * changes initiated outside the keyboard handler.</p>
     *
     * @param fullscreen the actual fullscreen state of the stage
     */
    public void onStageChanged(boolean fullscreen) {

        // B19 - Synchronise layout with actual stage state.
        applyLayout.accept(fullscreen);
    }
}