
package com.comp2042.view;

import com.comp2042.util.FxTestSupport;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HudViewTest {

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Test helper
    // =====================================================

    private Label getScoreLabel(HudView hudView) {

        HBox container =
                hudView.getContainer();

        Label scoreLabel =
                (Label) container.lookup("#scoreLabel");

        assertNotNull(scoreLabel);

        return scoreLabel;
    }

    // =====================================================
    // Test 1 - Initial HUD
    // =====================================================

    @Test
    void shouldDisplayInitialScore() throws Exception {

        FxTestSupport.runAndWait(() -> {

            HudView hudView =
                    new HudView(25);

            Label scoreLabel =
                    getScoreLabel(hudView);

            assertEquals(
                    "Score: 25",
                    scoreLabel.getText()
            );

            assertTrue(
                    scoreLabel.isVisible()
            );
        });
    }

    // =====================================================
    // Test 2 - Score updates and reset
    // =====================================================

    @Test
    void shouldUpdateAndResetScore() throws Exception {

        FxTestSupport.runAndWait(() -> {

            HudView hudView =
                    new HudView(0);

            Label scoreLabel =
                    getScoreLabel(hudView);

            assertEquals(
                    "Score: 0",
                    scoreLabel.getText()
            );

            hudView.updateScore(100);

            assertEquals(
                    "Score: 100",
                    scoreLabel.getText()
            );

            hudView.updateScore(250);

            assertEquals(
                    "Score: 250",
                    scoreLabel.getText()
            );

            hudView.updateScore(0);

            assertEquals(
                    "Score: 0",
                    scoreLabel.getText()
            );
        });
    }

    // =====================================================
    // Test 3 - Remove obsolete end-game HUD labels
    // =====================================================

    @Test
    void shouldNotContainObsoleteResultLabels()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HudView hudView =
                    new HudView(0);

            HBox container =
                    hudView.getContainer();

            assertNull(
                    container.lookup("#gameOverLabel")
            );

            assertNull(
                    container.lookup("#gameWonLabel")
            );

            assertEquals(
                    1,
                    container.getChildren().size()
            );

            assertSame(
                    getScoreLabel(hudView),
                    container.getChildren().getFirst()
            );
        });
    }

    // =====================================================
    // Test 4 - HUD layout dimensions
    // =====================================================

    @Test
    void shouldPreserveConfiguredHudHeight()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HudView hudView =
                    new HudView(0);

            HBox container =
                    hudView.getContainer();

            assertEquals(
                    HudLayoutCalculator.HUD_HEIGHT,
                    container.getMinHeight(),
                    0.001
            );

            assertEquals(
                    HudLayoutCalculator.HUD_HEIGHT,
                    container.getPrefHeight(),
                    0.001
            );

            assertEquals(
                    HudLayoutCalculator.HUD_HEIGHT,
                    container.getMaxHeight(),
                    0.001
            );
        });
    }

    // =====================================================
    // Test 5 - Fullscreen font management
    // =====================================================

    @Test
    void shouldApplyFullscreenAndWindowedFonts()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HudView hudView =
                    new HudView(150);

            Label scoreLabel =
                    getScoreLabel(hudView);

            double normalSize =
                    HudLayoutCalculator.scoreFontSize(false);

            double fullscreenSize =
                    HudLayoutCalculator.scoreFontSize(true);

            String normalStyle =
                    "-fx-font-size: "
                            + normalSize
                            + "px;";

            String fullscreenStyle =
                    "-fx-font-size: "
                            + fullscreenSize
                            + "px;";

            assertEquals(
                    normalStyle,
                    scoreLabel.getStyle()
            );

            hudView.applyFonts(true);

            assertEquals(
                    fullscreenStyle,
                    scoreLabel.getStyle()
            );

            hudView.applyFonts(false);

            assertEquals(
                    normalStyle,
                    scoreLabel.getStyle()
            );

            // Resizing the font must not change the score.

            assertEquals(
                    "Score: 150",
                    scoreLabel.getText()
            );
        });
    }
}
