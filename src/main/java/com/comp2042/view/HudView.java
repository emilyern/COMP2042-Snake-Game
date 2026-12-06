package com.comp2042.view;

import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Presents the current gameplay score in the main
 * heads-up display.
 *
 * <p>R12 - Separates score presentation from gameplay
 * board rendering.</p>
 *
 * <p>F04 - Game-over and victory messages are handled
 * by dedicated outcome overlays rather than by
 * this score display.</p>
 *
 * <p>Stylesheets are obtained through centralised resource
 * definitions, while layout dimensions and font sizes
 * are supplied by {@link HudLayoutCalculator}.</p>
 *
 * <p>This class displays score values supplied by
 * its caller and does not modify the gameplay score.</p>
 *
 * @see GameView
 * @see HudLayoutCalculator
 * @see GameEndOverlay
 */
public final class HudView {

    /** Label displaying the current gameplay score. */
    private final Label scoreLabel;

    /** Horizontal container holding the score display. */
    private final HBox container;

    /**
     * Creates the main gameplay HUD using an initial score.
     *
     * <p>Loads the shared gameplay and HUD stylesheets,
     * creates the score label and places it within a
     * fixed-height horizontal container.</p>
     *
     * <p>The initial font configuration corresponds
     * to windowed gameplay.</p>
     *
     * @param initialScore the score displayed initially
     */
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

    /**
     * Returns the graphical container representing this HUD.
     *
     * <p>The returned container can be inserted into
     * the gameplay scene's layout.</p>
     *
     * @return the existing HUD container
     */
    public HBox getContainer() {

        return container;
    }

    /**
     * Updates the displayed gameplay score.
     *
     * <p>This operation changes only the label text.
     * The supplied score value is not stored or modified
     * by the gameplay model through this method.</p>
     *
     * @param score the current gameplay score to display
     */
    public void updateScore(int score) {

        scoreLabel.setText(
                "Score: " + score
        );
    }

    // R15 - Retain dynamic fullscreen font sizing.

    /**
     * Applies the score font size for the requested display mode.
     *
     * <p>The font size is obtained from
     * {@link HudLayoutCalculator#scoreFontSize(boolean)}
     * and applied using an inline JavaFX CSS declaration.</p>
     *
     * <p>The current layout calculator returns the same
     * font size for both display modes.</p>
     *
     * @param fullscreen whether fullscreen mode is active
     */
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