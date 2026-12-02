
package com.comp2042.controller;

import javafx.scene.input.KeyCode;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class FullscreenControl {

    private final BooleanSupplier actualFullscreen;
    private final Consumer<Boolean> requestFullscreen;
    private final Consumer<Boolean> applyLayout;

    public FullscreenControl(
            BooleanSupplier actualFullscreen,
            Consumer<Boolean> requestFullscreen,
            Consumer<Boolean> applyLayout) {

        this.actualFullscreen = actualFullscreen;
        this.requestFullscreen = requestFullscreen;
        this.applyLayout = applyLayout;
    }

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

    private void requestMode(boolean fullscreen) {

        // B19 - Avoid redundant display-mode requests.
        if (actualFullscreen.getAsBoolean()
                != fullscreen) {

            requestFullscreen.accept(fullscreen);
        }
    }

    public void onStageChanged(boolean fullscreen) {

        // B19 - Synchronise layout with actual stage state.
        applyLayout.accept(fullscreen);
    }
}
