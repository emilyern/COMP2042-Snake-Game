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
 * Adventure Mode displays level progress.
 * Endless Mode displays difficulty and survival goals.
 */
public final class ObjectiveGuideView extends VBox {

    private final Game game;

    private final Label modeLabel;

    private final Label objectiveLabel;

    private final Label progressLabel;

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
     * Returns true if the displayed information changed.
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

    private String formatDifficulty(
            Difficulty difficulty) {

        String name = difficulty.name()
                .toLowerCase(Locale.ROOT);

        return Character.toUpperCase(
                name.charAt(0)
        ) + name.substring(1);
    }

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