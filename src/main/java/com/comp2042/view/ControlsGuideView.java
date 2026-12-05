package com.comp2042.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * F14 - Displays a compact keyboard reference
 * beside the gameplay board.
 */
public final class ControlsGuideView extends VBox {

    public static final double MIN_WIDTH = 120.0;

    public static final double MAX_WIDTH = 160.0;

    public ControlsGuideView() {

        setId("gameplay-controls-guide");

        getStyleClass().add("gameplay-guide");

        setStyle("-fx-background-radius: 8px;");

        setAlignment(Pos.TOP_LEFT);

        setPadding(new Insets(10));

        setSpacing(10);

        setMinWidth(0);

        setPrefWidth(MAX_WIDTH);

        setMaxWidth(MAX_WIDTH);

        // The guide must not intercept gameplay input.

        setMouseTransparent(true);

        setFocusTraversable(false);

        Label heading = new Label("CONTROLS");

        heading.getStyleClass().add(
                "gameplay-guide-title"
        );

        heading.setFont(
                Font.font(
                        "Arial",
                        FontWeight.BOLD,
                        13
                )
        );

        heading.setWrapText(true);

        heading.setMinWidth(0);

        getChildren().addAll(

                heading,

                createControl(
                        "Arrow Keys",
                        "Move the snake"
                ),

                createControl(
                        "W A S D",
                        "Move the snake"
                ),

                createControl(
                        "P",
                        "Pause / Resume"
                ),

                createControl(
                        "TAB",
                        "Restart game"
                ),

                createControl(
                        "F11",
                        "Toggle fullscreen"
                ),

                createControl(
                        "ESC",
                        "Exit fullscreen / Main menu"
                )
        );
    }

    /**
     * Creates a compact keyboard instruction.
     */
    private VBox createControl(
            String key,
            String description) {

        Label keyLabel = new Label(key);

        keyLabel.getStyleClass().add(
                "gameplay-guide-title"
        );

        keyLabel.setFont(
                Font.font(
                        "Arial",
                        FontWeight.BOLD,
                        12
                )
        );

        keyLabel.setWrapText(true);

        keyLabel.setMinWidth(0);

        Label descriptionLabel =
                new Label(description);

        descriptionLabel.getStyleClass().add(
                "gameplay-guide-description"
        );

        descriptionLabel.setFont(
                Font.font("Arial", 11)
        );

        descriptionLabel.setWrapText(true);

        descriptionLabel.setMinWidth(0);

        VBox entry = new VBox(
                2,
                keyLabel,
                descriptionLabel
        );

        entry.setAlignment(Pos.TOP_LEFT);

        entry.setMinWidth(0);

        return entry;
    }
}