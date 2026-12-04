
package com.comp2042.app;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SceneNavigatorTest {

    private final List<String> actions =
            new ArrayList<>();

    private final SceneNavigator navigator =
            new SceneNavigator(
                    () -> actions.add("show menu"),
                    () -> actions.add("close menu")
            );

    @Test
    void shouldShowGameBeforeClosingMenu() {

        navigator.showGame(
                () -> actions.add("show game")
        );

        assertEquals(
                List.of(
                        "show game",
                        "close menu"
                ),
                actions
        );
    }

    @Test
    void shouldShowMenuBeforeClosingGame() {

        navigator.showMainMenu(
                () -> actions.add("close game")
        );

        assertEquals(
                List.of(
                        "show menu",
                        "close game"
                ),
                actions
        );
    }

    @Test
    void shouldKeepMenuOpenWhenShowingGameFails() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Unable to show game"
                );

        IllegalStateException actual =
                assertThrows(
                        IllegalStateException.class,
                        () -> navigator.showGame(() -> {

                            actions.add("show game");

                            throw expected;
                        })
                );

        assertSame(expected, actual);

        assertEquals(
                List.of("show game"),
                actions
        );

        assertFalse(
                actions.contains("close menu")
        );
    }

    @Test
    void shouldNotCloseGameWhenShowingMenuFails() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Unable to show menu"
                );

        SceneNavigator failingNavigator =
                new SceneNavigator(
                        () -> {

                            actions.add("show menu");

                            throw expected;
                        },
                        () -> actions.add("close menu")
                );

        IllegalStateException actual =
                assertThrows(
                        IllegalStateException.class,
                        () -> failingNavigator.showMainMenu(
                                () -> actions.add("close game")
                        )
                );

        assertSame(expected, actual);

        assertEquals(
                List.of("show menu"),
                actions
        );

        assertFalse(
                actions.contains("close game")
        );
    }

    @Test
    void shouldPropagateFailureWhenClosingMenu() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Unable to close menu"
                );

        SceneNavigator failingNavigator =
                new SceneNavigator(
                        () -> actions.add("show menu"),
                        () -> {

                            actions.add("close menu");

                            throw expected;
                        }
                );

        IllegalStateException actual =
                assertThrows(
                        IllegalStateException.class,
                        () -> failingNavigator.showGame(
                                () -> actions.add("show game")
                        )
                );

        assertSame(expected, actual);

        assertEquals(
                List.of(
                        "show game",
                        "close menu"
                ),
                actions
        );
    }

    @Test
    void shouldPropagateFailureWhenClosingGame() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Unable to close game"
                );

        IllegalStateException actual =
                assertThrows(
                        IllegalStateException.class,
                        () -> navigator.showMainMenu(() -> {

                            actions.add("close game");

                            throw expected;
                        })
                );

        assertSame(expected, actual);

        assertEquals(
                List.of(
                        "show menu",
                        "close game"
                ),
                actions
        );
    }

    @Test
    void shouldRejectNullConstructorArguments() {

        assertThrows(
                NullPointerException.class,
                () -> new SceneNavigator(
                        null,
                        () -> {}
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new SceneNavigator(
                        () -> {},
                        null
                )
        );
    }

    @Test
    void shouldRejectNullNavigationOperations() {

        assertThrows(
                NullPointerException.class,
                () -> navigator.showGame(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> navigator.showMainMenu(null)
        );

        assertTrue(actions.isEmpty());
    }

    @Test
    void shouldSupportRepeatedNavigation() {

        navigator.showGame(
                () -> actions.add("show first game")
        );

        navigator.showMainMenu(
                () -> actions.add("close first game")
        );

        navigator.showGame(
                () -> actions.add("show second game")
        );

        navigator.showMainMenu(
                () -> actions.add("close second game")
        );

        assertEquals(
                List.of(
                        "show first game",
                        "close menu",
                        "show menu",
                        "close first game",
                        "show second game",
                        "close menu",
                        "show menu",
                        "close second game"
                ),
                actions
        );
    }

    @Test
    void shouldKeepNavigatorInstancesIndependent() {

        List<String> secondActions =
                new ArrayList<>();

        SceneNavigator secondNavigator =
                new SceneNavigator(
                        () -> secondActions.add("show second menu"),
                        () -> secondActions.add("close second menu")
                );

        navigator.showGame(
                () -> actions.add("show first game")
        );

        assertTrue(secondActions.isEmpty());

        secondNavigator.showGame(
                () -> secondActions.add("show second game")
        );

        assertEquals(
                List.of(
                        "show game".replace(
                                "game",
                                "first game"
                        ),
                        "close menu"
                ),
                actions
        );

        assertEquals(
                List.of(
                        "show second game",
                        "close second menu"
                ),
                secondActions
        );
    }
}
