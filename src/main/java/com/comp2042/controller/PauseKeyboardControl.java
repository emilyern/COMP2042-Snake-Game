package com.comp2042.controller;

import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.util.Objects;

final class PauseKeyboardControl implements AutoCloseable {

    private final Scene scene;

    private final Stage stage;

    private final Runnable togglePause;

    private final PauseKeyGuard keyGuard =
            new PauseKeyGuard();

    private final EventHandler<KeyEvent>
            pressedHandler = this::handlePressed;

    private final EventHandler<KeyEvent>
            releasedHandler = this::handleReleased;

    // Avoid a permanently pressed key if the user
    // releases P while the game window is unfocused.
    private final ChangeListener<Boolean>
            focusListener =
            (observable, oldValue, focused) -> {

                if (!focused) {

                    keyGuard.reset();
                }
            };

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

    private void handleReleased(KeyEvent event) {

        if (event.getCode() != KeyCode.P) {

            return;
        }

        keyGuard.release();

        event.consume();
    }

    // F01 - Remove all pause-related input handlers
    // when the gameplay session is disposed.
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