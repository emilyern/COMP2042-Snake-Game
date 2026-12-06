package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import com.comp2042.model.Difficulty;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Locale;
import java.util.Objects;

/**
 * F14 - Displays the current gameplay objective.
 *
 * <p>Adventure Mode displays level progress.
 * Endless Mode displays difficulty and survival goals.</p>
 *
 * <p>Displayed information is derived directly from
 * the current game model, including the selected mode,
 * objective target and collected coin count.</p>
 *
 * <p>Adventure objectives show the number of remaining
 * coins or indicate when the objective is complete.
 * Endless objectives display the selected difficulty
 * and total number of collected coins.</p>
 *
 * <p>Labels are updated only when their displayed text
 * changes, reducing unnecessary graphical updates.</p>
 *
 * <p>This class observes gameplay information without
 * modifying scores, objectives or completion rules.</p>
 *
 * @see Game
 * @see GameMode
 * @see Difficulty
 * @see GameplayBoardPane
 */
public final class ObjectiveGuideView extends VBox {

    /** Game model supplying the current objective information. */
    private final Game game;

    /** Label identifying the current mode or Adventure level. */
    private final Label modeLabel;

    /** Label describing the current gameplay objective. */
    private final Label objectiveLabel;

    /** Label displaying remaining or collected coin information. */
    private final Label progressLabel;

    /**
     * Creates an objective guide for the supplied game.
     *
     * <p>Configures the informational container, creates
     * its heading and labels, and displays the initial
     * gameplay objective.</p>
     *
     * <p>The guide does not accept mouse interaction
     * or participate in focus traversal.</p>
     *
     * @param game the game model supplying objective information
     * @throws NullPointerException if the game is null
     */
    public ObjectiveGuideView(Game game) {

        this.game = Objects.requireNonNull(
                game,
                "Game must not be null"
        );

        setId("gameplay-objective-guide");

        setAlignment(Pos.TOP_LEFT);

        setSpacing(5);

        setMinWidth(0);

        setMaxWidth(Double.MAX_VALUE);

        setMouseTransparent(true);

        setFocusTraversable(false);

        Separator separator = new Separator();

        separator.setStyle(
                "-fx-background-color: transparent;"
        );

        Label heading = new Label("OBJECTIVE");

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

        modeLabel = createLabel(
                "objective-mode",
                true
        );

        objectiveLabel = createLabel(
                "objective-description",
                false
        );

        progressLabel = createLabel(
                "objective-progress",
                false
        );

        getChildren().addAll(
                separator,
                heading,
                modeLabel,
                objectiveLabel,
                progressLabel
        );

        refresh();
    }

    /**
     * Updates the objective using the current game state.
     *
     * <p>For Adventure Mode, the current level number
     * is displayed when a level configuration exists.
     * Otherwise, a general Adventure Mode label is used.</p>
     *
     * <p>The objective and remaining coin count are obtained
     * from the game model. The remaining count is bounded
     * at zero to prevent negative progress information.</p>
     *
     * <p>For Endless Mode, the selected difficulty,
     * survival objective and collected coin count
     * are displayed.</p>
     *
     * <p>All three labels are checked for changes.
     * The return value allows the owning board container
     * to request a new layout only when necessary.</p>
     *
     * @return {@code true} if at least one displayed label
     *         changes; otherwise {@code false}
     */
    public boolean refresh() {

        String mode;

        String objective;

        String progress;

        if (game.getGameMode()
                == GameMode.ADVENTURE) {

            mode = game.getConfig()
                    .getLevelConfig()
                    .map(level ->
                            "Level "
                                    + level.levelNumber()
                    )
                    .orElse("Adventure Mode");

            int target =
                    game.getObjectiveTarget();

            int collected =
                    game.getCollectedCoinCount();

            int remaining =
                    Math.max(
                            0,
                            target - collected
                    );

            objective =
                    "Collect "
                            + target
                            + " coins.";

            progress =
                    remaining == 0

                            ? "Objective complete!"

                            : "Remaining: " + remaining;

        } else {

            Difficulty difficulty =
                    game.getConfig()
                            .getDifficultyProfile();

            mode = "Endless — "
                    + formatDifficulty(difficulty);

            objective =
                    "Survive and achieve "
                            + "the highest score.";

            progress =
                    "Coins: "
                            + game.getCollectedCoinCount();
        }

        boolean changed = false;

        changed |= updateText(
                modeLabel,
                mode
        );

        changed |= updateText(
                objectiveLabel,
                objective
        );

        changed |= updateText(
                progressLabel,
                progress
        );

        return changed;
    }

    /**
     * Avoid unnecessary JavaFX layout updates
     * when objective text has not changed.
     *
     * <p>Compares the current label text with the requested
     * text before assigning a replacement value.</p>
     *
     * <p>Identical text leaves the label unchanged.</p>
     *
     * @param label the graphical label to update
     * @param text the requested label text
     * @return {@code true} if the label text changes;
     *         otherwise {@code false}
     */
    private boolean updateText(
            Label label,
            String text) {

        if (Objects.equals(
                label.getText(),
                text
        )) {

            return false;
        }

        label.setText(text);

        return true;
    }

    /**
     * Converts a difficulty constant into a readable name.
     *
     * <p>The enum name is converted to lowercase using
     * {@link Locale#ROOT}, after which its first character
     * is capitalised.</p>
     *
     * @param difficulty the selected difficulty profile
     * @return the formatted difficulty name
     * @throws NullPointerException if the difficulty is null
     */
    private String formatDifficulty(
            Difficulty difficulty) {

        String name = difficulty.name()
                .toLowerCase(Locale.ROOT);

        return Character.toUpperCase(
                name.charAt(0)
        ) + name.substring(1);
    }

    /**
     * Creates a styled label for gameplay objective information.
     *
     * <p>Bold labels use the shared title style and a
     * larger font. Other labels use the description style.</p>
     *
     * <p>Text wrapping and flexible width allow the
     * label to fit within the responsive sidebar.</p>
     *
     * @param id the graphical component identifier
     * @param bold whether the label uses bold title styling
     * @return the configured JavaFX label
     */
    private Label createLabel(
            String id,
            boolean bold) {

        Label label = new Label();

        label.setId(id);

        label.getStyleClass().add(

                bold

                        ? "gameplay-guide-title"

                        : "gameplay-guide-description"
        );

        label.setFont(

                bold

                        ? Font.font(
                        "Arial",
                        FontWeight.BOLD,
                        12
                )

                        : Font.font(
                        "Arial",
                        11
                )
        );

        label.setWrapText(true);

        label.setMinWidth(0);

        label.setMaxWidth(Double.MAX_VALUE);

        return label;
    }
}