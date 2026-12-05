
package com.comp2042.view;

import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.util.GameLogger;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.logging.Logger;

// F09 - Display the best score for the current game category.
public final class HighScoreHud {

    private static final Logger LOGGER =
            GameLogger.getLogger(HighScoreHud.class);

    private final LeaderboardService service;

    private final LeaderboardCategory category;

    private final Label bestScoreLabel =
            new Label("Best: 0");

    private final Tooltip tooltip =
            new Tooltip();

    private OptionalInt savedHighScore =
            OptionalInt.empty();

    public HighScoreHud(
            LeaderboardService service,
            LeaderboardCategory category) {

        this.service =
                Objects.requireNonNull(service);

        this.category =
                Objects.requireNonNull(category);

        bestScoreLabel.setId("highScoreLabel");

        bestScoreLabel.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #287343;"
        );

        bestScoreLabel.setFocusTraversable(false);

        bestScoreLabel.setMinWidth(0);

        bestScoreLabel.setTooltip(tooltip);
    }

    // =====================================================
    // Attach to the existing gameplay HUD
    // =====================================================

    public void attachTo(Scene scene) {

        Objects.requireNonNull(scene);

        Node scoreLabel =
                scene.getRoot().lookup("#scoreLabel");

        if (scoreLabel == null
                || !(scoreLabel.getParent() instanceof HBox hud)) {

            throw new IllegalStateException(
                    "Unable to locate the gameplay score HUD"
            );
        }

        if (bestScoreLabel.getParent() == hud) {

            return;
        }

        if (bestScoreLabel.getParent() != null) {

            throw new IllegalStateException(
                    "High score HUD is already attached"
            );
        }

        int scoreIndex =
                hud.getChildren().indexOf(scoreLabel);

        hud.getChildren().add(
                scoreIndex + 1,
                bestScoreLabel
        );
    }

    // =====================================================
    // Load saved high score
    // =====================================================

    public void reload(int currentScore) {

        validateScore(currentScore);

        try {

            savedHighScore = OptionalInt.of(
                    service.getHighScore(category)
            );

        } catch (IOException
                 | SecurityException exception) {

            savedHighScore =
                    OptionalInt.empty();

            GameLogger.warning(
                    LOGGER,
                    "Unable to load saved high score",
                    exception
            );
        }

        update(currentScore);
    }

    // =====================================================
    // Update presentation without file access
    // =====================================================

    public void update(int currentScore) {

        validateScore(currentScore);

        if (savedHighScore.isEmpty()) {

            bestScoreLabel.setText("Best: —");

            tooltip.setText(
                    category.getDisplayName()
                            + "\nSaved high score unavailable."
            );

            return;
        }

        int previousBest =
                savedHighScore.getAsInt();

        int displayedBest =
                Math.max(previousBest, currentScore);

        boolean newRecord =
                currentScore > previousBest;

        bestScoreLabel.setText(
                "Best: "
                        + displayedBest
                        + (newRecord ? " ★" : "")
        );

        if (newRecord) {

            tooltip.setText(
                    category.getDisplayName()
                            + "\nNew best score!"
                            + "\nSave your result after gameplay "
                            + "to record it permanently."
            );

        } else {

            tooltip.setText(
                    category.getDisplayName()
                            + "\nSaved high score: "
                            + previousBest
            );
        }
    }

    private void validateScore(int score) {

        if (score < 0) {

            throw new IllegalArgumentException(
                    "Score must not be negative"
            );
        }
    }

    public Label getLabel() {

        return bestScoreLabel;
    }
}
