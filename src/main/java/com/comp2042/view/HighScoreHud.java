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

/**
 * Displays the best score associated with the current
 * gameplay category.
 *
 * <p>F09 - Retrieves the saved high score through
 * {@link LeaderboardService} and compares it with
 * the player's current gameplay score.</p>
 *
 * <p>The saved high score is retained in memory so that
 * ordinary score updates do not repeatedly access
 * persistent storage.</p>
 *
 * <p>When the current score exceeds the previously
 * saved record, a star is displayed to indicate
 * a new personal best for the category.</p>
 *
 * <p>A new best score is not automatically persisted
 * by this HUD. Permanent recording remains the
 * responsibility of the leaderboard submission system.</p>
 *
 * <p>Storage failures are represented by an unavailable
 * score instead of incorrectly assuming that the
 * previous high score was zero.</p>
 *
 * @see LeaderboardService
 * @see LeaderboardCategory
 * @see HudView
 */
public final class HighScoreHud {

    /** Logger used to report high score loading failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(HighScoreHud.class);

    /** Service responsible for accessing saved leaderboard scores. */
    private final LeaderboardService service;

    /** Leaderboard category associated with the current gameplay. */
    private final LeaderboardCategory category;

    /** Label displaying the best score and new-record indicator. */
    private final Label bestScoreLabel =
            new Label("Best: 0");

    /** Tooltip explaining the current high score state. */
    private final Tooltip tooltip =
            new Tooltip();

    /**
     * Cached high score obtained from persistent storage.
     *
     * <p>An empty optional indicates that the saved score
     * has not been loaded successfully or is unavailable.</p>
     */
    private OptionalInt savedHighScore =
            OptionalInt.empty();

    /**
     * Creates a high score HUD for the specified category.
     *
     * <p>Configures the graphical score label and its tooltip.
     * The label is excluded from keyboard focus traversal.</p>
     *
     * <p>The saved high score is loaded separately through
     * {@link #reload(int)}.</p>
     *
     * @param service the service providing leaderboard access
     * @param category the leaderboard category being displayed
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Attaches the high score label to the existing gameplay HUD.
     *
     * <p>Locates the current score label using its graphical
     * identifier and inserts the high score label immediately
     * after it within the same horizontal container.</p>
     *
     * <p>Repeated attachment to the same container has no
     * effect. Attachment to a different container is rejected
     * if the label already has a parent.</p>
     *
     * @param scene the gameplay scene receiving the high score label
     * @throws NullPointerException if the scene is null
     * @throws IllegalStateException if the existing score HUD
     *         cannot be located or the high score label is
     *         attached to a different container
     */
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

    /**
     * Reloads the saved high score and refreshes its presentation.
     *
     * <p>The current score is validated before accessing
     * the leaderboard service.</p>
     *
     * <p>When loading succeeds, the retrieved score is
     * retained as the reference for subsequent record
     * comparisons.</p>
     *
     * <p>If loading fails because of an input/output or
     * security exception, the cached reference is cleared
     * and the failure is logged. Presentation is then
     * updated to indicate that the saved score is unavailable.</p>
     *
     * <p>This operation is intended for initial HUD
     * configuration and gameplay resets rather than
     * every score-change event.</p>
     *
     * @param currentScore the current non-negative gameplay score
     * @throws IllegalArgumentException if the current score is negative
     */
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

    /**
     * Updates high score presentation without accessing storage.
     *
     * <p>If the cached high score is unavailable, a dash
     * is displayed and the tooltip explains the unavailable
     * saved-score state.</p>
     *
     * <p>Otherwise, the displayed best score is the larger
     * of the previously saved score and the current
     * gameplay score.</p>
     *
     * <p>A star is appended only when the current score
     * strictly exceeds the previously saved score.</p>
     *
     * <p>The tooltip identifies the leaderboard category
     * and explains whether the displayed score represents
     * a new record or an existing saved record.</p>
     *
     * <p>This operation does not update the cached saved
     * high score or persist leaderboard information.</p>
     *
     * @param currentScore the current non-negative gameplay score
     * @throws IllegalArgumentException if the current score is negative
     */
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

    /**
     * Validates a gameplay score before presentation.
     *
     * @param score the score to validate
     * @throws IllegalArgumentException if the score is negative
     */
    private void validateScore(int score) {

        if (score < 0) {

            throw new IllegalArgumentException(
                    "Score must not be negative"
            );
        }
    }

    /**
     * Returns the graphical label displaying the high score.
     *
     * @return the existing high score label
     */
    public Label getLabel() {

        return bestScoreLabel;
    }
}