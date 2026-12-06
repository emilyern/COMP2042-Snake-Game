package com.comp2042.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * Displays an in-game overlay while gameplay is paused.
 *
 * <p>F01 - Provides graphical actions for resuming gameplay
 * and returning to the main menu.</p>
 *
 * <p>F11 - Supports an optional Save Game button when
 * saved-game functionality is available.</p>
 *
 * <p>Gameplay operations are supplied through callbacks.
 * The overlay is responsible for presentation rather than
 * controlling animation or gameplay lifecycle transitions.</p>
 *
 * <p>The overlay is attached to the existing gameplay
 * board container without replacing the gameplay scene.</p>
 *
 * @see PauseSaveButton
 * @see com.comp2042.controller.GameController
 * @see GameplayBoardPane
 */
public final class PauseOverlay extends StackPane {

    /**
     * Creates a pause overlay without a Save Game button.
     *
     * @param resumeAction the operation resuming gameplay
     * @param menuAction the operation returning to the main menu
     * @throws NullPointerException if either action is null
     */
    public PauseOverlay(
            Runnable resumeAction,
            Runnable menuAction) {

        this(resumeAction, menuAction, null);
    }

    /**
     * Creates a pause overlay with optional saved-game functionality.
     *
     * <p>Constructs the pause heading, resume button,
     * main menu button and keyboard instructions.</p>
     *
     * <p>When supplied, the Save Game button is inserted
     * between the resume and main menu buttons.</p>
     *
     * <p>The overlay is initially hidden and excluded
     * from managed layout calculations.</p>
     *
     * @param resumeAction the operation resuming gameplay
     * @param menuAction the operation returning to the main menu
     * @param saveButton the optional Save Game button,
     *                   or null when saving is unavailable
     * @throws NullPointerException if either required action is null
     */
    public PauseOverlay(Runnable resumeAction, Runnable menuAction, Button saveButton) {
        Objects.requireNonNull(resumeAction);
        Objects.requireNonNull(menuAction);

        getStyleClass().add("pause-overlay");

        setAlignment(Pos.CENTER);
        setPickOnBounds(true);

        Label pauseIcon = new Label("II");

        pauseIcon.getStyleClass().add(
                "pause-icon"
        );

        Label title = new Label("PAUSED");

        title.getStyleClass().add(
                "pause-title"
        );

        Button resumeButton =
                new Button("Resume Game");

        resumeButton.getStyleClass().add(
                "pause-resume-button"
        );

        resumeButton.setMaxWidth(
                Double.MAX_VALUE
        );

        resumeButton.setFocusTraversable(false);

        resumeButton.setOnAction(
                event -> resumeAction.run()
        );

        Button menuButton =
                new Button("Main Menu");

        menuButton.getStyleClass().add(
                "pause-menu-button"
        );

        menuButton.setMaxWidth(
                Double.MAX_VALUE
        );

        menuButton.setFocusTraversable(false);

        menuButton.setOnAction(
                event -> menuAction.run()
        );

        Label instructions =
                new Label("Press P to resume");

        instructions.getStyleClass().add(
                "pause-instructions"
        );

        VBox pauseCard = new VBox(
                12,
                pauseIcon,
                title,
                resumeButton,
                menuButton,
                instructions
        );

        if (saveButton != null) {
            saveButton.getStyleClass().add("pause-menu-button");
            saveButton.setFocusTraversable(false);
            pauseCard.getChildren().add(3, saveButton);
        }

        pauseCard.setAlignment(Pos.CENTER);

        pauseCard.getStyleClass().add(
                "pause-card"
        );

        pauseCard.setMaxWidth(240);

        pauseCard.setMaxHeight(
                Region.USE_PREF_SIZE
        );

        getChildren().add(pauseCard);

        setPaused(false);
    }

    // F01 - Attach the overlay to the game board.

    /**
     * Attaches this overlay to an existing gameplay scene.
     *
     * <p>The scene must contain a BorderPane root with
     * a StackPane in its centre section.</p>
     *
     * <p>An already attached overlay cannot be attached again.</p>
     *
     * @param scene the gameplay scene receiving the overlay
     * @throws NullPointerException if the scene is null
     * @throws IllegalStateException if the required board layout
     *         is unavailable or the overlay already has a parent
     */
    public void attachTo(Scene scene) {

        Objects.requireNonNull(scene);

        if (!(scene.getRoot() instanceof BorderPane root)
                || !(root.getCenter()
                instanceof StackPane boardPane)) {

            throw new IllegalStateException(
                    "Pause overlay requires the existing game board layout"
            );
        }

        if (getParent() != null) {

            throw new IllegalStateException(
                    "Pause overlay is already attached"
            );
        }

        boardPane.getChildren().add(this);
    }

    /**
     * Synchronises overlay visibility with the gameplay pause state.
     *
     * <p>The overlay participates in managed layout only
     * while it is visible.</p>
     *
     * <p>This operation changes presentation only.
     * It does not pause or resume gameplay itself.</p>
     *
     * @param paused whether the pause overlay should be displayed
     */
    public void setPaused(boolean paused) {

        setVisible(paused);
        setManaged(paused);
    }

    /**
     * Hides and removes the overlay from its board container.
     *
     * <p>Removal occurs when the overlay belongs to
     * a StackPane parent. Calling this method on an
     * unattached overlay simply leaves it hidden.</p>
     */
    public void detach() {

        setPaused(false);

        if (getParent() instanceof StackPane parent) {

            parent.getChildren().remove(this);
        }
    }
}