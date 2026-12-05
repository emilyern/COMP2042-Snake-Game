package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.level.LevelConfig;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Objects;

public final class AdventureHud extends VBox {

    private final Game game;

    private final Label levelLabel;

    private final Label objectiveLabel;

    private final ProgressBar objectiveProgress;

    public AdventureHud(Game game) {

        this.game = Objects.requireNonNull(game);

        LevelConfig level =
                game.getConfig()
                        .getLevelConfig()
                        .orElseThrow();

        levelLabel = new Label(
                "LEVEL " + level.levelNumber()
        );

        levelLabel.getStyleClass().add(
                "adventure-level-label"
        );

        objectiveLabel = new Label();

        objectiveLabel.getStyleClass().add(
                "adventure-objective-label"
        );

        objectiveProgress = new ProgressBar(0);

        objectiveProgress.setPrefWidth(110);

        objectiveProgress.setMaxWidth(110);

        objectiveProgress.getStyleClass().add(
                "adventure-objective-progress"
        );

        setAlignment(Pos.CENTER_LEFT);

        setSpacing(2);

        setMinWidth(110);

        setPrefWidth(110);

        getStyleClass().add("adventure-hud");

        getChildren().addAll(
                levelLabel,
                objectiveLabel,
                objectiveProgress
        );

        update();
    }

    public void update() {

        objectiveLabel.setText(
                "Coins: "
                        + game.getCollectedCoinCount()
                        + " / "
                        + game.getObjectiveTarget()
        );

        objectiveProgress.setProgress(
                game.getObjectiveProgress()
        );
    }

    public void attachTo(Scene scene) {

        Objects.requireNonNull(scene);

        if (!(scene.getRoot() instanceof BorderPane root)
                || !(root.getTop() instanceof HBox hud)) {

            throw new IllegalStateException(
                    "Adventure HUD requires the existing game HUD"
            );
        }

        if (getParent() != null) {

            throw new IllegalStateException(
                    "Adventure HUD is already attached"
            );
        }

        hud.getChildren().add(0, this);
    }
}