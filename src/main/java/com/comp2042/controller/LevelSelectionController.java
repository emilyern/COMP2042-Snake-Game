package com.comp2042.controller;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelProgression;
import com.comp2042.model.level.LevelRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;

import java.util.Objects;
import java.util.function.IntConsumer;

/**
 * Manages the Adventure level selection screen.
 *
 * <p>Level selection buttons are generated from the
 * configurations provided by {@link LevelRepository}.
 * Their availability and appearance reflect the player's
 * current {@link LevelProgression}.</p>
 *
 * <p>Locked levels are disabled in the graphical interface
 * and rejected by the selection operation. This prevents
 * selection of locked levels even when the operation is
 * invoked independently of the graphical buttons.</p>
 *
 * <p>Level selection and back navigation are delegated
 * to injected callbacks. This controller does not directly
 * modify level progression or construct gameplay sessions.</p>
 *
 * @see LevelConfig
 * @see LevelProgression
 * @see LevelRepository
 * @see MainMenuController
 */
public final class LevelSelectionController {

    /** FXML grid containing the generated level buttons. */
    @FXML
    private GridPane levelGrid;

    /** Current Adventure level completion and unlocking state. */
    private LevelProgression progression;

    /** Callback receiving an accepted Adventure level number. */
    private IntConsumer levelSelectionAction;

    /** Operation returning to the preceding menu. */
    private Runnable backAction;

    /**
     * Configures the controller and renders the available levels.
     *
     * <p>Requires the FXML level grid to have been injected
     * before rendering. Existing level buttons are replaced
     * with buttons representing the current progression.</p>
     *
     * @param progression the player's current Adventure progression
     * @param levelSelectionAction the callback receiving
     *                             an accepted level number
     * @param backAction the operation returning to the preceding menu
     * @throws NullPointerException if a required argument is null
     *         or the level grid has not been injected
     */
    public void configure(
            LevelProgression progression,
            IntConsumer levelSelectionAction,
            Runnable backAction) {

        configureActions(
                progression,
                levelSelectionAction,
                backAction
        );

        renderLevels();
    }

    // Independent configuration for unit testing.

    /**
     * Configures the selection and navigation operations
     * without rendering graphical components.
     *
     * <p>This package-private method allows selection rules
     * and navigation behaviour to be tested independently
     * of the FXML interface.</p>
     *
     * @param progression the current Adventure progression
     * @param levelSelectionAction the callback receiving
     *                             an accepted level number
     * @param backAction the operation returning to the preceding menu
     * @throws NullPointerException if any argument is null
     */
    void configureActions(
            LevelProgression progression,
            IntConsumer levelSelectionAction,
            Runnable backAction) {

        Objects.requireNonNull(progression);
        Objects.requireNonNull(levelSelectionAction);
        Objects.requireNonNull(backAction);

        this.progression = progression;
        this.levelSelectionAction = levelSelectionAction;
        this.backAction = backAction;
    }

    /**
     * Attempts to select an Adventure level.
     *
     * <p>The current progression is checked before invoking
     * the selection callback. Previously completed and
     * currently unlocked levels may be selected.</p>
     *
     * <p>Locked levels return false without invoking
     * the configured selection action.</p>
     *
     * @param levelNumber the requested Adventure level number
     * @return {@code true} if the requested level is unlocked
     *         and its selection callback is invoked;
     *         otherwise {@code false}
     * @throws IllegalStateException if the controller
     *         has not been configured
     * @throws IllegalArgumentException if the level number
     *         is outside the supported level range
     */
    boolean selectLevel(int levelNumber) {

        ensureConfigured();

        if (!progression.isUnlocked(levelNumber)) {
            return false;
        }

        levelSelectionAction.accept(levelNumber);

        return true;
    }

    /**
     * Executes the configured back-navigation action.
     *
     * @throws IllegalStateException if the controller
     *         has not been configured
     */
    @FXML
    public void handleBack() {

        ensureConfigured();

        backAction.run();
    }

    /**
     * Verifies that the controller has been configured.
     *
     * @throws IllegalStateException if no progression
     *         model has been assigned
     */
    private void ensureConfigured() {

        if (progression == null) {
            throw new IllegalStateException(
                    "Level selection controller is not configured"
            );
        }
    }

    /**
     * Rebuilds the graphical level selection grid.
     *
     * <p>Existing grid children are removed before
     * creating one button for each configured Adventure level.</p>
     *
     * <p>Buttons are arranged in three columns using
     * the zero-based index derived from each level number.</p>
     */
    private void renderLevels() {

        levelGrid.getChildren().clear();

        for (LevelConfig level
                : LevelRepository.getLevels()) {

            int index = level.levelNumber() - 1;

            Button button = createLevelButton(level);

            levelGrid.add(
                    button,
                    index % 3,
                    index / 3
            );
        }
    }

    /**
     * Creates a level selection button for the specified level.
     *
     * <p>The button displays the level number, name,
     * coin objective and current progression status.</p>
     *
     * <p>Completed, unlocked and locked levels receive
     * different CSS style classes. Locked level buttons
     * are disabled to prevent ordinary player interaction.</p>
     *
     * <p>The button action delegates to
     * {@link #selectLevel(int)}, ensuring that the
     * progression state is checked again upon selection.</p>
     *
     * @param level the configuration of the Adventure level
     * @return the configured JavaFX level selection button
     */
    private Button createLevelButton(LevelConfig level) {

        int number = level.levelNumber();

        boolean unlocked =
                progression.isUnlocked(number);

        boolean completed =
                progression.isCompleted(number);

        String status =
                completed
                        ? "Completed"
                        : unlocked ? "Unlocked" : "Locked";

        String text = """
                LEVEL %d
                %s
                %d coins
                %s
                """.formatted(
                number,
                level.name(),
                level.coinTarget(),
                status
        ).strip();

        Button button = new Button(text);

        button.setId("levelButton" + number);

        button.setPrefSize(150, 132);

        button.setDisable(!unlocked);

        button.setWrapText(true);

        button.getStyleClass().add("level-card");

        button.getStyleClass().add(
                completed
                        ? "level-completed"
                        : unlocked
                        ? "level-unlocked"
                        : "level-locked"
        );

        button.setOnAction(
                event -> selectLevel(number)
        );

        return button;
    }
}