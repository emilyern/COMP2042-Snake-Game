package com.comp2042.app;

import java.util.Objects;

/**
 * R14 - Coordinates navigation between the main menu
 * and gameplay windows.
 *
 * <p>Navigation operations are injected as runnable
 * callbacks, allowing transition behaviour to be tested
 * independently of JavaFX stages.</p>
 *
 * <p>The destination window is shown before the source
 * window is closed. If showing the destination throws
 * an exception, the source-closing operation is not invoked.</p>
 *
 * @see ViewManager
 */
public final class SceneNavigator {

    /** Operation displaying the existing main-menu window. */
    private final Runnable showMenu;

    /** Operation closing the main-menu window. */
    private final Runnable closeMenu;

    /**
     * Creates a navigator with injected menu operations.
     *
     * @param showMenu the operation displaying the main menu
     * @param closeMenu the operation closing the main menu
     * @throws NullPointerException if either operation is null
     */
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

    /**
     * Navigates from the main menu to gameplay.
     *
     * <p>Runs the destination operation before closing
     * the main-menu window.</p>
     *
     * @param showGame the operation displaying gameplay
     * @throws NullPointerException if the operation is null
     */
    // R14 - Show the destination before closing the source.
    public void showGame(Runnable showGame) {

        Objects.requireNonNull(
                showGame,
                "Show game operation must not be null"
        );

        showGame.run();

        closeMenu.run();
    }

    /**
     * Returns from gameplay to the existing main-menu window.
     *
     * <p>Displays the main menu before invoking the
     * supplied gameplay-closing operation.</p>
     *
     * @param closeGame the operation closing the gameplay window
     * @throws NullPointerException if the operation is null
     */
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