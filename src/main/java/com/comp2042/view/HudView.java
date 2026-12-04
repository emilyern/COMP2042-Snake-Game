package com.comp2042.view;

import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

public final class HudView {

    private final Label scoreLabel;

    private final Label gameOverLabel;

    private final Label gameWonLabel;

    private final HBox container;

    public HudView(int initialScore) {

        // R15 - Centralised stylesheet definitions.
        String css = ResourceLoader.requireUrl(
                GameResources.STYLESHEET
        ).toExternalForm();

        String hudCss = ResourceLoader.requireUrl(
                GameResources.HUD_STYLESHEET
        ).toExternalForm();

        gameOverLabel =
                new Label("GAME OVER");

        gameOverLabel.setId(
                "gameOverLabel"
        );

        gameOverLabel.getStylesheets().add(css);

        gameOverLabel.setVisible(false);

        gameWonLabel =
                new Label("YOU WON!");

        gameWonLabel.setId(
                "gameWonLabel"
        );

        gameWonLabel.getStylesheets().add(css);

        gameWonLabel.setVisible(false);

        scoreLabel =
                new Label(
                        "Score: " + initialScore
                );

        scoreLabel.setId(
                "scoreLabel"
        );

        // R15 - Static font styling is defined in CSS.
        scoreLabel.getStylesheets().addAll(
                css,
                hudCss
        );

        scoreLabel.setVisible(true);

        StackPane statusPane = new StackPane(
                gameOverLabel,
                gameWonLabel
        );

        statusPane.setAlignment(
                Pos.CENTER_RIGHT
        );

        HBox.setHgrow(
                statusPane,
                Priority.ALWAYS
        );

        container = new HBox(
                15,
                scoreLabel,
                statusPane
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

    public void showGameOver(boolean visible) {

        gameOverLabel.setVisible(visible);
    }

    public void showGameWon(boolean visible) {

        gameWonLabel.setVisible(visible);
    }

    // R15 - Retain dynamic fullscreen font sizing.
    public void applyFonts(boolean fullscreen) {

        double scoreSize =
                HudLayoutCalculator.scoreFontSize(
                        fullscreen
                );

        double statusSize =
                HudLayoutCalculator.statusFontSize(
                        fullscreen
                );

        scoreLabel.setStyle(
                "-fx-font-size: "
                        + scoreSize
                        + "px;"
        );

        gameOverLabel.setStyle(
                "-fx-font-size: "
                        + statusSize
                        + "px;"
        );

        gameWonLabel.setStyle(
                "-fx-font-size: "
                        + statusSize
                        + "px;"
        );
    }
}