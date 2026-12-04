package com.comp2042.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PauseKeyGuardTest {

    // Test 1
    @Test
    void shouldAcceptFirstKeyPress() {

        PauseKeyGuard guard =
                new PauseKeyGuard();

        assertFalse(
                guard.isPressed()
        );

        assertTrue(
                guard.press()
        );

        assertTrue(
                guard.isPressed()
        );
    }

    // Test 2
    @Test
    void shouldRejectRepeatedKeyPresses() {

        PauseKeyGuard guard =
                new PauseKeyGuard();

        assertTrue(
                guard.press()
        );

        for (int index = 0;
             index < 20;
             index++) {

            assertFalse(
                    guard.press()
            );
        }

        assertTrue(
                guard.isPressed()
        );
    }

    // Test 3
    @Test
    void shouldAcceptNewPressAfterRelease() {

        PauseKeyGuard guard =
                new PauseKeyGuard();

        assertTrue(
                guard.press()
        );

        assertFalse(
                guard.press()
        );

        guard.release();

        assertFalse(
                guard.isPressed()
        );

        assertTrue(
                guard.press()
        );
    }

    // Test 4
    @Test
    void shouldClearPressedStateAfterReset() {

        PauseKeyGuard guard =
                new PauseKeyGuard();

        guard.press();

        guard.reset();

        assertFalse(
                guard.isPressed()
        );

        assertTrue(
                guard.press()
        );
    }

    // Test 5
    @Test
    void shouldKeepKeyGuardInstancesIndependent() {

        PauseKeyGuard firstGuard =
                new PauseKeyGuard();

        PauseKeyGuard secondGuard =
                new PauseKeyGuard();

        firstGuard.press();

        assertTrue(
                firstGuard.isPressed()
        );

        assertFalse(
                secondGuard.isPressed()
        );

        assertTrue(
                secondGuard.press()
        );

        firstGuard.release();

        assertFalse(
                firstGuard.isPressed()
        );

        assertTrue(
                secondGuard.isPressed()
        );
    }
}