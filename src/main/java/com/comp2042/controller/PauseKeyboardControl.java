package com.comp2042.controller;

import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Manages pause-related keyboard events for a gameplay scene.
 *
 * <p>F01 - Uses {@link PauseKeyGuard} to prevent repeated
 * operating-system keyboard events from triggering multiple
 * pause or resume actions during one physical key press.</p>
 *
 * <p>Pause-related events are intercepted through JavaFX
 * event filters and consumed to prevent duplicate processing
 * by other keyboard handlers.</p>
 *
 * <p>The pressed-key state is reset when the stage loses
 * focus, preventing a missed key-release event from leaving
 * the pause key permanently marked as pressed.</p>
 *
 * <p>Implements {@link AutoCloseable} to provide explicit
 * cleanup of registered event filters and focus listeners
 * when the gameplay session is disposed.</p>
 *
 * @see PauseKeyGuard
 * @see PauseActions
 * @see InputHandler
 */
final class PauseKeyboardControl implements AutoCloseable {

    /** Scene on which pause-related event filters are registered. */
    private final Scene scene;

    /** Stage monitored for changes in keyboard focus. */
    private final Stage stage;

    /** Operation invoked for an accepted pause-key press. */
    private final Runnable togglePause;

    /** Guard preventing repeated actions during one key press. */
    private final PauseKeyGuard keyGuard =
            new PauseKeyGuard();

    /** Event filter handling keyboard press events. */
    private final EventHandler<KeyEvent>
            pressedHandler = this::handlePressed;

    /** Event filter handling keyboard release events. */
    private final EventHandler<KeyEvent>
            releasedHandler = this::handleReleased;

    // Avoid a permanently pressed key if the user
    // releases P while the game window is unfocused.

    /**
     * Resets the pause-key guard whenever the gameplay
     * stage loses keyboard focus.
     */
    private final ChangeListener<Boolean>
            focusListener =
            (observable, oldValue, focused) -> {

                if (!focused) {

                    keyGuard.reset();
                }
            };

    /**
     * Creates and registers pause-related keyboard controls.
     *
     * <p>Registers separate event filters for key presses
     * and releases. A stage-focus listener is also registered
     * to handle situations where a release event is missed.</p>
     *
     * <p>The caller should invoke {@link #close()} when
     * these controls are no longer required.</p>
     *
     * @param scene the gameplay scene receiving keyboard events
     * @param stage the gameplay stage whose focus is monitored
     * @param togglePause the operation toggling pause and resume
     * @throws NullPointerException if any argument is null
     */
    PauseKeyboardControl(
            Scene scene,
            Stage stage,
            Runnable togglePause) {

        this.scene =
                Objects.requireNonNull(scene);

        this.stage =
                Objects.requireNonNull(stage);

        this.togglePause =
                Objects.requireNonNull(togglePause);

        scene.addEventFilter(
                KeyEvent.KEY_PRESSED,
                pressedHandler
        );

        scene.addEventFilter(
                KeyEvent.KEY_RELEASED,
                releasedHandler
        );

        stage.focusedProperty().addListener(
                focusListener
        );
    }

    /**
     * Processes a keyboard press event.
     *
     * <p>Non-pause keys are ignored and remain available
     * to the ordinary gameplay keyboard handler.</p>
     *
     * <p>Presses of the P key are consumed. The pause action
     * is executed only when the key guard accepts the press
     * as a new physical key action.</p>
     *
     * @param event the keyboard press event
     */
    private void handlePressed(KeyEvent event) {

        if (event.getCode() != KeyCode.P) {

            return;
        }

        // Prevent the normal keyboard handler from
        // processing the same pause request again.
        event.consume();

        if (keyGuard.press()) {

            togglePause.run();
        }
    }

    /**
     * Processes a keyboard release event.
     *
     * <p>Releasing the P key clears the pressed state
     * of the key guard, allowing the next physical
     * key press to trigger another pause action.</p>
     *
     * <p>Only pause-key release events are consumed.
     * Other keyboard events remain unaffected.</p>
     *
     * @param event the keyboard release event
     */
    private void handleReleased(KeyEvent event) {

        if (event.getCode() != KeyCode.P) {

            return;
        }

        keyGuard.release();

        event.consume();
    }

    // F01 - Remove all pause-related input handlers
    // when the gameplay session is disposed.

    /**
     * Removes the registered keyboard filters and focus listener.
     *
     * <p>The pause-key guard is also reset. Removing these
     * registrations prevents the controls from continuing
     * to process pause-related events after disposal.</p>
     */
    @Override
    public void close() {

        scene.removeEventFilter(
                KeyEvent.KEY_PRESSED,
                pressedHandler
        );

        scene.removeEventFilter(
                KeyEvent.KEY_RELEASED,
                releasedHandler
        );

        stage.focusedProperty().removeListener(
                focusListener
        );

        keyGuard.reset();
    }
}