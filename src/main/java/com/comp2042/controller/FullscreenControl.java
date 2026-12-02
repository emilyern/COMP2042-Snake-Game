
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

        // Preserve original keyboard behaviour.
        if (keyCode == KeyCode.PLUS) {

            requestFullscreen.accept(true);

            return true;
        }

        if (keyCode == KeyCode.MINUS) {

            requestFullscreen.accept(false);

            return true;
        }

        return false;
    }

    public void onStageChanged(boolean fullscreen) {

        // B19 - Original missing synchronisation
        // intentionally retained for RED testing.
    }
}
