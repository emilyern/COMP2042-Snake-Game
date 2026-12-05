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

public final class PauseOverlay extends StackPane {

    public PauseOverlay(
            Runnable resumeAction,
            Runnable menuAction) {

        this(resumeAction, menuAction, null);
    }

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

    public void setPaused(boolean paused) {

        setVisible(paused);
        setManaged(paused);
    }

    public void detach() {

        setPaused(false);

        if (getParent() instanceof StackPane parent) {

            parent.getChildren().remove(this);
        }
    }
}