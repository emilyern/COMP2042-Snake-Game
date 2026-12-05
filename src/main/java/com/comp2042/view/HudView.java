
package com.comp2042.view;

import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public final class HudView {

    private final Label scoreLabel;

    private final HBox container;

    public HudView(int initialScore) {

        // R15 - Centralised stylesheet definitions.

        String css = ResourceLoader.requireUrl(
                GameResources.STYLESHEET
        ).toExternalForm();

        String hudCss = ResourceLoader.requireUrl(
                GameResources.HUD_STYLESHEET
        ).toExternalForm();

        // F04 - End-of-game messages are now handled
        // by dedicated in-game overlays.

        scoreLabel = new Label(
                "Score: " + initialScore
        );

        scoreLabel.setId(
                "scoreLabel"
        );

        scoreLabel.getStylesheets().addAll(
                css,
                hudCss
        );

        scoreLabel.setVisible(true);

        // The HUD is responsible only for displaying
        // the current gameplay score.

        container = new HBox(
                15,
                scoreLabel
        );

        container.setAlignment(
                Pos.CENTER_LEFT
        );

        container.setMinHeight(
                HudLayoutCalculator.HUD_HEIGHT
        );

        container.setPrefHeight(
                HudLayoutCalculator.HUD_HEIGHT
        );

        container.setMaxHeight(
                HudLayoutCalculator.HUD_HEIGHT
        );

        applyFonts(false);
    }

    public HBox getContainer() {

        return container;
    }

    public void updateScore(int score) {

        scoreLabel.setText(
                "Score: " + score
        );
    }

    // R15 - Retain dynamic fullscreen font sizing.

    public void applyFonts(boolean fullscreen) {

        double scoreSize =
                HudLayoutCalculator.scoreFontSize(
                        fullscreen
                );

        scoreLabel.setStyle(
                "-fx-font-size: "
                        + scoreSize
                        + "px;"
        );
    }
}
