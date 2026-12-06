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

/**
 * Displays the current Adventure level and objective progress.
 *
 * <p>F07 - Presents the level number, collected coin count,
 * required coin target and graphical completion progress.</p>
 *
 * <p>All objective information is obtained directly from
 * the game model, avoiding duplicated progression calculations
 * within the presentation layer.</p>
 *
 * <p>The HUD is attached to the existing gameplay score
 * container without replacing the original score display.</p>
 *
 * <p>This class is responsible only for presenting Adventure
 * progress. It does not modify scores, determine victory
 * or unlock subsequent levels.</p>
 *
 * @see Game
 * @see LevelConfig
 * @see HudView
 * @see GameView
 */
public final class AdventureHud extends VBox {

    /** Game model supplying the current Adventure objective. */
    private final Game game;

    /** Label displaying the configured Adventure level number. */
    private final Label levelLabel;

    /** Label displaying collected coins and the objective target. */
    private final Label objectiveLabel;

    /** Progress bar representing objective completion. */
    private final ProgressBar objectiveProgress;

    /**
     * Creates an Adventure HUD for the supplied game.
     *
     * <p>The game must contain an Adventure level configuration.
     * The configured level number is displayed together with
     * the current coin collection objective.</p>
     *
     * <p>The graphical components use shared CSS style classes
     * to separate their appearance from gameplay logic.</p>
     *
     * <p>The initial objective information is populated
     * through {@link #update()}.</p>
     *
     * @param game the game supplying Adventure level information
     * @throws NullPointerException if the game is null
     * @throws java.util.NoSuchElementException if the game
     *         does not contain a level configuration
     */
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

    /**
     * Refreshes the displayed Adventure objective progress.
     *
     * <p>Updates the objective label using the current
     * collected coin count and effective objective target.</p>
     *
     * <p>The progress bar value is obtained directly from
     * {@link Game#getObjectiveProgress()}, ensuring that
     * graphical progress follows the existing game model.</p>
     *
     * <p>This operation does not modify the underlying
     * gameplay state.</p>
     */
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

    /**
     * Attaches this Adventure HUD to an existing gameplay scene.
     *
     * <p>The scene must use a {@link BorderPane} root
     * containing an {@link HBox} in its top section.</p>
     *
     * <p>The Adventure HUD is inserted as the first child
     * of the existing gameplay HUD container.</p>
     *
     * <p>An already attached HUD cannot be attached again.</p>
     *
     * @param scene the gameplay scene receiving the Adventure HUD
     * @throws NullPointerException if the scene is null
     * @throws IllegalStateException if the required gameplay
     *         HUD structure is unavailable or this HUD
     *         already has a parent
     */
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