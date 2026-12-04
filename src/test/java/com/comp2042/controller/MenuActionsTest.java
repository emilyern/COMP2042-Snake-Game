package com.comp2042.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MenuActionsTest {

    private final List<String> actions =
            new ArrayList<>();

    private MenuActions menuActions;

    @BeforeEach
    void setUp() {

        menuActions =
                new MenuActions(
                        () -> actions.add("play"),
                        () -> actions.add("instructions"),
                        () -> actions.add("settings")
                );
    }

    // Test 1
    @Test
    void shouldExecutePlayGameAction() {

        menuActions.playGame();

        assertEquals(
                List.of("play"),
                actions
        );
    }

    // Test 2
    @Test
    void shouldExecuteInstructionsAction() {

        menuActions.showInstructions();

        assertEquals(
                List.of("instructions"),
                actions
        );
    }

    // Test 3
    @Test
    void shouldExecuteSettingsAction() {

        menuActions.showSettings();

        assertEquals(
                List.of("settings"),
                actions
        );
    }

    // Test 4
    @Test
    void shouldSupportRepeatedIndependentActions() {

        menuActions.playGame();

        menuActions.showInstructions();

        menuActions.showSettings();

        menuActions.playGame();

        assertEquals(
                List.of(
                        "play",
                        "instructions",
                        "settings",
                        "play"
                ),
                actions
        );
    }

    // Test 5
    @Test
    void shouldRejectNullPlayAction() {

        assertThrows(
                NullPointerException.class,
                () -> new MenuActions(
                        null,
                        () -> {},
                        () -> {}
                )
        );
    }

    // Test 6
    @Test
    void shouldRejectNullInstructionsAction() {

        assertThrows(
                NullPointerException.class,
                () -> new MenuActions(
                        () -> {},
                        null,
                        () -> {}
                )
        );
    }

    // Test 7
    @Test
    void shouldRejectNullSettingsAction() {

        assertThrows(
                NullPointerException.class,
                () -> new MenuActions(
                        () -> {},
                        () -> {},
                        null
                )
        );
    }

    // Test 8
    @Test
    void shouldPreserveOriginalActionException() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Unable to start gameplay"
                );

        MenuActions failingMenu =
                new MenuActions(
                        () -> {
                            throw expected;
                        },
                        () -> {},
                        () -> {}
                );

        IllegalStateException actual =
                assertThrows(
                        IllegalStateException.class,
                        failingMenu::playGame
                );

        assertSame(
                expected,
                actual
        );
    }
}