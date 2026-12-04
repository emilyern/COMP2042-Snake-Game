
package com.comp2042.app;

import java.util.Objects;

public final class SceneNavigator {

    private final Runnable showMenu;

    private final Runnable closeMenu;

    // R14 - Inject navigation operations.
    public SceneNavigator(
            Runnable showMenu,
            Runnable closeMenu) {

        this.showMenu = Objects.requireNonNull(
                showMenu,
                "Show menu operation must not be null"
        );

        this.closeMenu = Objects.requireNonNull(
                closeMenu,
                "Close menu operation must not be null"
        );
    }

    // R14 - Show the destination before closing the source.
    public void showGame(Runnable showGame) {

        Objects.requireNonNull(
                showGame,
                "Show game operation must not be null"
        );

        showGame.run();

        closeMenu.run();
    }

    // R14 - Return to the existing main-menu window.
    public void showMainMenu(Runnable closeGame) {

        Objects.requireNonNull(
                closeGame,
                "Close game operation must not be null"
        );

        showMenu.run();

        closeGame.run();
    }
}
