
package com.comp2042.controller;

import javafx.scene.input.KeyCode;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FullscreenControlTest {

    private boolean stageFullscreen = false;

    private final List<Boolean> requests =
            new ArrayList<>();

    private final List<Boolean> layoutUpdates =
            new ArrayList<>();

    private final FullscreenControl control =
            new FullscreenControl(
                    () -> stageFullscreen,
                    requests::add,
                    layoutUpdates::add
            );

    // Simulate an actual JavaFX stage property change.
    private void changeStageState(boolean fullscreen) {

        stageFullscreen = fullscreen;

        control.onStageChanged(fullscreen);
    }

    // B19 - Existing keyboard controls

    @Test
    void shouldEnterFullscreenUsingPlus() {

        assertTrue(
                control.handleKey(KeyCode.PLUS, false)
        );

        assertEquals(
                List.of(true),
                requests
        );
    }

    @Test
    void shouldExitFullscreenUsingMinus() {

        stageFullscreen = true;

        assertTrue(
                control.handleKey(KeyCode.MINUS, false)
        );

        assertEquals(
                List.of(false),
                requests
        );
    }

    // B19 - Alternative keyboard controls

    @Test
    void shouldEnterFullscreenUsingShiftEquals() {

        assertTrue(
                control.handleKey(KeyCode.EQUALS, true)
        );

        assertEquals(
                List.of(true),
                requests
        );
    }

    @Test
    void shouldIgnoreEqualsWithoutShift() {

        assertFalse(
                control.handleKey(KeyCode.EQUALS, false)
        );

        assertTrue(requests.isEmpty());
    }

    @Test
    void shouldEnterFullscreenUsingNumpadAdd() {

        assertTrue(
                control.handleKey(KeyCode.ADD, false)
        );

        assertEquals(
                List.of(true),
                requests
        );
    }

    @Test
    void shouldExitFullscreenUsingNumpadSubtract() {

        stageFullscreen = true;

        assertTrue(
                control.handleKey(KeyCode.SUBTRACT, false)
        );

        assertEquals(
                List.of(false),
                requests
        );
    }

    // B19 - F11 toggle

    @Test
    void shouldEnterFullscreenUsingF11() {

        stageFullscreen = false;

        assertTrue(
                control.handleKey(KeyCode.F11, false)
        );

        assertEquals(
                List.of(true),
                requests
        );
    }

    @Test
    void shouldExitFullscreenUsingF11() {

        stageFullscreen = true;

        assertTrue(
                control.handleKey(KeyCode.F11, false)
        );

        assertEquals(
                List.of(false),
                requests
        );
    }

    // B19 - Unrelated keyboard inputs

    @Test
    void shouldIgnoreUnrelatedKeyboardInputs() {

        KeyCode[] unrelatedKeys = {
                KeyCode.UP,
                KeyCode.DOWN,
                KeyCode.LEFT,
                KeyCode.RIGHT,
                KeyCode.P,
                KeyCode.TAB,
                KeyCode.ESCAPE,
                KeyCode.A
        };

        for (KeyCode key : unrelatedKeys) {

            assertFalse(
                    control.handleKey(key, false)
            );
        }

        assertTrue(requests.isEmpty());

        assertTrue(layoutUpdates.isEmpty());
    }

    // B19 - Repeated display-mode requests

    @Test
    void shouldNotRequestFullscreenWhenAlreadyFullscreen() {

        stageFullscreen = true;

        assertTrue(
                control.handleKey(KeyCode.PLUS, false)
        );

        assertTrue(requests.isEmpty());
    }

    @Test
    void shouldNotRequestWindowedModeWhenAlreadyWindowed() {

        stageFullscreen = false;

        assertTrue(
                control.handleKey(KeyCode.MINUS, false)
        );

        assertTrue(requests.isEmpty());
    }

    // B19 - Actual stage-state synchronisation

    @Test
    void shouldUpdateLayoutWhenStageEntersFullscreen() {

        changeStageState(true);

        assertEquals(
                List.of(true),
                layoutUpdates
        );

        assertTrue(requests.isEmpty());
    }

    @Test
    void shouldRestoreLayoutAfterNativeFullscreenExit() {

        stageFullscreen = true;

        changeStageState(false);

        assertEquals(
                List.of(false),
                layoutUpdates
        );

        assertTrue(requests.isEmpty());
    }

    @Test
    void shouldSynchroniseRepeatedStageTransitions() {

        changeStageState(true);

        changeStageState(false);

        changeStageState(true);

        changeStageState(false);

        assertEquals(
                List.of(true, false, true, false),
                layoutUpdates
        );

        assertTrue(requests.isEmpty());
    }

    @Test
    void shouldWaitForActualStageChangeBeforeUpdatingLayout() {

        assertTrue(
                control.handleKey(KeyCode.PLUS, false)
        );

        assertEquals(
                List.of(true),
                requests
        );

        assertTrue(layoutUpdates.isEmpty());
    }
}
