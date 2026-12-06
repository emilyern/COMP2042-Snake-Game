package com.comp2042.view;

import com.comp2042.model.GameMode;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SaveGameService;
import com.comp2042.util.ResourceLoader;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F11 - Displays saved Adventure and Endless gameplay.
 *
 * <p>Provides independent save slots for both game modes,
 * displaying saved scores, collected coins, configuration
 * and save timestamps.</p>
 *
 * <p>Gameplay restoration is delegated to an injected
 * loading action, while persistent storage operations
 * are delegated to {@link SaveGameService}.</p>
 *
 * <p>Saved games are revalidated before and after load
 * confirmation to prevent restoration of outdated data.</p>
 *
 * <p>Graphical operations are intended to execute on
 * the JavaFX Application Thread.</p>
 *
 * @see SavedGame
 * @see SaveGameService
 * @see GameMode
 */
public final class SavedGameView {

    /** Logger for saved-game operation failures. */
    private static final Logger LOGGER =
            Logger.getLogger(SavedGameView.class.getName());

    /** Initial scene width in pixels. */
    private static final double WIDTH = 760.0;

    /** Initial scene height in pixels. */
    private static final double HEIGHT = 700.0;

    /** Classpath location of the saved-game stylesheet. */
    private static final String STYLESHEET =
            "/css/saved-games.css";

    /** Formats save timestamps using the local system time zone. */
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy, HH:mm",
                    Locale.ENGLISH
            ).withZone(ZoneId.systemDefault());

    /**
     * Defines an operation that restores saved gameplay.
     *
     * <p>The action must restore gameplay before returning.</p>
     */
    @FunctionalInterface
    public interface LoadAction {

        /**
         * Restores the selected saved game.
         *
         * @param savedGame the saved gameplay to restore
         * @throws IOException if restoration fails
         */
        void load(SavedGame savedGame) throws IOException;
    }

    /** Service responsible for saved-game persistence. */
    private final SaveGameService service;

    /** Operation restoring selected gameplay. */
    private final LoadAction loadAction;

    /** Operation returning to the main menu. */
    private final Runnable backAction;

    /** Callback authorising saved-game deletion. */
    private final Predicate<GameMode> deleteConfirmation;

    /** Callback authorising saved-game restoration. */
    private final Predicate<SavedGame> loadConfirmation;

    /** Graphical save slots indexed by gameplay mode. */
    private final Map<GameMode, SaveSlot> slots =
            new EnumMap<>(GameMode.class);

    /** Label displaying operation feedback. */
    private final Label statusLabel = new Label();

    /** Cached saved-game scene. */
    private Scene scene;

    /** Prevents overlapping saved-game operations. */
    private boolean busy;

    /**
     * Creates a saved-game view using default confirmation dialogs.
     *
     * @param service the saved-game persistence service
     * @param loadAction the gameplay restoration operation
     * @param backAction the main-menu navigation operation
     * @throws NullPointerException if any argument is null
     */
    public SavedGameView(
            SaveGameService service,
            LoadAction loadAction,
            Runnable backAction) {

        this(
                service,
                loadAction,
                backAction,
                null,
                null
        );
    }

    /**
     * Creates a saved-game view with custom deletion confirmation.
     *
     * @param service the saved-game persistence service
     * @param loadAction the gameplay restoration operation
     * @param backAction the main-menu navigation operation
     * @param deleteConfirmation the deletion confirmation callback,
     *                           or null for the default dialog
     * @throws NullPointerException if a required argument is null
     */
    public SavedGameView(
            SaveGameService service,
            LoadAction loadAction,
            Runnable backAction,
            Predicate<GameMode> deleteConfirmation) {

        this(service, loadAction, backAction, deleteConfirmation, null);
    }

    /**
     * Creates a saved-game view with configurable confirmation actions.
     *
     * <p>Injected confirmation callbacks allow behaviour to be
     * tested without displaying modal confirmation dialogs.</p>
     *
     * @param service the saved-game persistence service
     * @param loadAction the gameplay restoration operation
     * @param backAction the main-menu navigation operation
     * @param deleteConfirmation the deletion confirmation callback,
     *                           or null for the default dialog
     * @param loadConfirmation the loading confirmation callback,
     *                         or null for the default dialog
     * @throws NullPointerException if the service, loading action
     *         or navigation action is null
     */
    public SavedGameView(
            SaveGameService service,
            LoadAction loadAction,
            Runnable backAction,
            Predicate<GameMode> deleteConfirmation,
            Predicate<SavedGame> loadConfirmation) {

        this.service = Objects.requireNonNull(service);

        this.loadAction = Objects.requireNonNull(loadAction);

        this.backAction = Objects.requireNonNull(backAction);

        this.deleteConfirmation =
                deleteConfirmation == null
                        ? this::confirmDeletion
                        : deleteConfirmation;

        this.loadConfirmation =
                loadConfirmation == null
                        ? this::confirmLoad
                        : loadConfirmation;
    }

    // =====================================================
    // Scene construction
    // =====================================================

    /**
     * Creates and initialises the saved-game selection scene.
     *
     * <p>Subsequent calls return the existing scene.
     * Available saved games are loaded after the initial
     * graphical layout has been constructed.</p>
     *
     * @return the existing or newly created scene
     */
    public Scene createScene() {

        if (scene != null) {
            return scene;
        }

        BorderPane root = new BorderPane();

        root.setId("saved-games-root");
        root.getStyleClass().add("saved-games-root");

        root.setPadding(new Insets(24, 36, 24, 36));

        root.setTop(createHeader());
        root.setCenter(createContent());
        root.setBottom(createFooter());

        BorderPane.setMargin(
                root.getTop(),
                new Insets(0, 0, 18, 0)
        );

        BorderPane.setMargin(
                root.getBottom(),
                new Insets(14, 0, 0, 0)
        );

        scene = new Scene(root, WIDTH, HEIGHT);

        scene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        STYLESHEET
                ).toExternalForm()
        );

        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {

                event.consume();

                if (!busy) {
                    backAction.run();
                }
            }
        });

        refresh();

        return scene;
    }

    // =====================================================
    // Header
    // =====================================================

    /**
     * Creates the saved-game screen heading and subtitle.
     *
     * @return the graphical header container
     */
    private VBox createHeader() {

        Label title = new Label("CONTINUE GAME");

        title.getStyleClass().add("saved-games-title");

        Label subtitle =
                new Label("Resume your saved gameplay");

        subtitle.getStyleClass().add(
                "saved-games-subtitle"
        );

        VBox header = new VBox(6, title, subtitle);

        header.setAlignment(Pos.CENTER);

        return header;
    }

    // =====================================================
    // Save slots
    // =====================================================

    /**
     * Creates independent Adventure and Endless save slots.
     *
     * @return the container holding both save slots
     */
    private VBox createContent() {

        SaveSlot adventure =
                new SaveSlot(GameMode.ADVENTURE);

        SaveSlot endless =
                new SaveSlot(GameMode.ENDLESS);

        slots.put(GameMode.ADVENTURE, adventure);
        slots.put(GameMode.ENDLESS, endless);

        VBox content = new VBox(
                16,
                adventure.container,
                endless.container
        );

        content.setAlignment(Pos.CENTER);

        VBox.setVgrow(
                adventure.container,
                Priority.ALWAYS
        );

        VBox.setVgrow(
                endless.container,
                Priority.ALWAYS
        );

        return content;
    }

    // =====================================================
    // Footer
    // =====================================================

    /**
     * Creates the feedback and navigation controls.
     *
     * <p>Refresh and navigation actions are ignored while
     * another saved-game operation is in progress.</p>
     *
     * @return the graphical footer container
     */
    private VBox createFooter() {

        statusLabel.setId("saved-games-status");
        statusLabel.setWrapText(true);
        statusLabel.setAlignment(Pos.CENTER);
        statusLabel.setMaxWidth(Double.MAX_VALUE);

        Button refreshButton = new Button("Refresh");

        refreshButton.setId("saved-games-refresh-button");

        refreshButton.getStyleClass().add(
                "save-secondary-button"
        );

        refreshButton.setOnAction(event -> {

            if (!busy) {
                refresh();
            }
        });

        Button backButton =
                new Button("← Back to Main Menu");

        backButton.setId("saved-games-back-button");

        backButton.getStyleClass().add(
                "save-secondary-button"
        );

        backButton.setMaxWidth(Double.MAX_VALUE);

        backButton.setOnAction(event -> {

            if (!busy) {
                backAction.run();
            }
        });

        HBox navigation = new HBox(
                12,
                refreshButton,
                backButton
        );

        HBox.setHgrow(backButton, Priority.ALWAYS);

        navigation.setAlignment(Pos.CENTER);

        VBox footer = new VBox(
                8,
                statusLabel,
                navigation
        );

        footer.setAlignment(Pos.CENTER);

        return footer;
    }

    // =====================================================
    // Refresh available saves
    // =====================================================

    /**
     * Reloads the saved gameplay associated with each game mode.
     *
     * <p>Distinguishes empty slots, unreadable saves and
     * inaccessible storage. Unreadable saves can be deleted,
     * while inaccessible slots disable both loading and deletion.</p>
     *
     * <p>This operation does not modify persistent saved games.</p>
     */
    public void refresh() {

        if (scene == null) {

            createScene();

            return;
        }

        if (busy) {
            return;
        }

        int validSaves = 0;

        boolean readFailure = false;

        for (SaveSlot slot : slots.values()) {

            try {

                if (!service.hasSave(slot.mode)) {

                    slot.showEmpty();

                    continue;
                }

            } catch (IOException
                     | SecurityException exception) {

                slot.showUnavailable();

                readFailure = true;

                logFailure(
                        "Unable to access save slot",
                        exception
                );

                continue;
            }

            try {

                Optional<SavedGame> savedGame =
                        service.load(slot.mode);

                if (savedGame.isPresent()) {

                    slot.showSavedGame(
                            savedGame.orElseThrow()
                    );

                    validSaves++;

                } else {

                    slot.showEmpty();
                }

            } catch (IOException
                     | SecurityException exception) {

                slot.showUnreadable();

                readFailure = true;

                logFailure(
                        "Unable to read saved game",
                        exception
                );
            }
        }

        if (readFailure) {

            setStatus(
                    "One or more save slots could not be read.",
                    true
            );

        } else if (validSaves == 0) {

            setStatus(
                    "No saved games are currently available.",
                    false
            );

        } else {

            setStatus(
                    validSaves + " of 2 save slots available.",
                    false
            );
        }
    }

    // =====================================================
    // Load selected game
    // =====================================================

    /**
     * Attempts to restore the gameplay displayed by a save slot.
     *
     * <p>The saved file is checked before and after load
     * confirmation to prevent restoration of an outdated
     * snapshot. Restoration is delegated to the injected
     * loading action.</p>
     *
     * <p>Failed or outdated loading attempts refresh the
     * saved-game display. The busy flag is cleared even
     * when restoration fails.</p>
     *
     * @param slot the selected graphical save slot
     */
    private void loadGame(SaveSlot slot) {

        if (busy || slot.savedGame == null) {
            return;
        }

        boolean refreshRequired = false;

        String errorMessage = null;

        busy = true;

        try {

            // Read the file again to prevent loading
            // an outdated snapshot after a file change.

            Optional<SavedGame> current =
                    service.load(slot.mode);

            if (current.isEmpty()) {

                refreshRequired = true;

                errorMessage =
                        "The selected saved game no longer exists.";

            } else if (!current.get().equals(slot.savedGame)) {

                refreshRequired = true;

                errorMessage =
                        "The saved game has changed. "
                                + "Please review it before loading.";

            } else {

                // Restoration is delegated to the
                // gameplay loading implementation.

                if (loadConfirmation.test(current.get())) {

                    // A modal confirmation can outlive the file on disk.

                    Optional<SavedGame> confirmed =
                            service.load(slot.mode);

                    if (confirmed.isEmpty()
                            || !confirmed.get().equals(current.get())) {

                        refreshRequired = true;

                        errorMessage =
                                "The saved game changed. Please review it before loading.";

                    } else {

                        loadAction.load(confirmed.get());
                    }
                }
            }

        } catch (IOException
                 | SecurityException
                 | IllegalArgumentException
                 | IllegalStateException exception) {

            refreshRequired = true;

            errorMessage =
                    "Unable to load the saved game. "
                            + "Your save has not been deleted.";

            logFailure(
                    "Saved game loading failed",
                    exception
            );

        } finally {

            busy = false;
        }

        if (refreshRequired) {

            refresh();
        }

        if (errorMessage != null) {

            setStatus(errorMessage, true);
        }
    }

    // =====================================================
    // Delete selected save
    // =====================================================

    /**
     * Deletes the save associated with the selected game mode.
     *
     * <p>Deletion requires confirmation. Confirmed or failed
     * deletion attempts refresh the available saved-game
     * information and display appropriate feedback.</p>
     *
     * @param slot the selected graphical save slot
     */
    private void deleteGame(SaveSlot slot) {

        if (busy || slot.deleteButton.isDisabled()) {
            return;
        }

        boolean deleted = false;

        boolean confirmed = false;

        boolean failed = false;

        busy = true;

        try {

            confirmed =
                    deleteConfirmation.test(slot.mode);

            if (confirmed) {

                deleted =
                        service.delete(slot.mode);
            }

        } catch (IOException
                 | SecurityException exception) {

            failed = true;

            logFailure(
                    "Unable to delete saved game",
                    exception
            );

        } finally {

            busy = false;
        }

        if (!confirmed && !failed) {
            return;
        }

        refresh();

        if (failed) {

            setStatus(
                    "Unable to delete the saved game.",
                    true
            );

        } else if (deleted) {

            setStatus(
                    modeName(slot.mode)
                            + " saved game deleted.",
                    false
            );

        } else {

            setStatus(
                    "The saved game no longer exists.",
                    false
            );
        }
    }

    // =====================================================
    // Delete confirmation dialog
    // =====================================================

    /**
     * Requests confirmation before restoring saved gameplay.
     *
     * <p>Explains that restored gameplay opens in the paused
     * state and that loading does not immediately delete
     * the saved file.</p>
     *
     * @param saved the saved gameplay selected for restoration
     * @return {@code true} if loading is explicitly confirmed
     */
    private boolean confirmLoad(SavedGame saved) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        if (scene.getWindow() != null) {

            alert.initOwner(scene.getWindow());

            alert.initModality(Modality.WINDOW_MODAL);
        }

        alert.setTitle("Load Saved Game");

        alert.setHeaderText(
                "Continue " + modeName(saved.mode()) + " gameplay?"
        );

        alert.setContentText(
                "The game will open paused. Your saved file will remain available until completion or deletion."
        );

        alert.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.CANCEL
        );

        return alert.showAndWait()
                .filter(ButtonType.YES::equals)
                .isPresent();
    }

    /**
     * Requests confirmation before permanently deleting a save.
     *
     * <p>Explains that deletion does not affect completed
     * Adventure levels, leaderboard records or audio settings.</p>
     *
     * @param mode the game mode whose save is selected
     * @return {@code true} if deletion is explicitly confirmed
     */
    private boolean confirmDeletion(GameMode mode) {

        Alert alert =
                new Alert(Alert.AlertType.CONFIRMATION);

        if (scene.getWindow() != null) {

            alert.initOwner(scene.getWindow());

            alert.initModality(Modality.WINDOW_MODAL);
        }

        alert.setTitle("Delete Saved Game");

        alert.setHeaderText(
                "Delete " + modeName(mode) + " save?"
        );

        alert.setContentText(
                "The unfinished gameplay will be permanently "
                        + "deleted. Completed Adventure levels, "
                        + "leaderboard records and audio settings "
                        + "will not be affected."
        );

        alert.getDialogPane().setPrefWidth(440);

        alert.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.CANCEL
        );

        return alert.showAndWait()
                .filter(ButtonType.YES::equals)
                .isPresent();
    }

    // =====================================================
    // Presentation helpers
    // =====================================================

    /**
     * Converts a game mode into its user-facing name.
     *
     * @param mode the gameplay mode
     * @return the formatted mode name
     * @throws NullPointerException if the mode is null
     */
    private static String modeName(GameMode mode) {

        return switch (mode) {

            case ADVENTURE -> "Adventure";

            case ENDLESS -> "Endless";
        };
    }

    /**
     * Updates the status message and its graphical styling.
     *
     * @param message the feedback message
     * @param error whether error styling is required
     */
    private void setStatus(
            String message,
            boolean error) {

        statusLabel.setText(message);

        statusLabel.getStyleClass().removeAll(
                "saved-games-status",
                "saved-games-error"
        );

        statusLabel.getStyleClass().add(
                error
                        ? "saved-games-error"
                        : "saved-games-status"
        );
    }

    /**
     * Records a saved-game operation failure.
     *
     * @param message the descriptive error message
     * @param exception the associated exception
     */
    private static void logFailure(
            String message,
            Exception exception) {

        LOGGER.log(
                Level.WARNING,
                message,
                exception
        );
    }

    // =====================================================
    // Individual save slot
    // =====================================================

    /**
     * Represents an individual graphical saved-game slot.
     *
     * <p>Displays saved gameplay information and provides
     * loading and deletion actions. Adventure slots include
     * objective progress, while Endless slots hide
     * objective-specific components.</p>
     *
     * <p>Persistent operations are delegated to the enclosing
     * {@link SavedGameView}.</p>
     */
    private final class SaveSlot {

        /** Gameplay mode represented by this slot. */
        private final GameMode mode;

        /** Main graphical container. */
        private final VBox container;

        /** Label displaying configuration or availability information. */
        private final Label detailLabel = new Label();

        /** Label displaying the saved score. */
        private final Label scoreLabel = new Label();

        /** Label displaying collected coins. */
        private final Label coinsLabel = new Label();

        /** Label displaying objective completion percentage. */
        private final Label progressLabel = new Label();

        /** Label displaying the save timestamp or availability message. */
        private final Label savedAtLabel = new Label();

        /** Progress bar displaying Adventure objective completion. */
        private final ProgressBar progressBar =
                new ProgressBar(0.0);

        /** Button requesting saved-game restoration. */
        private final Button loadButton =
                new Button("Load Game");

        /** Button requesting saved-game deletion. */
        private final Button deleteButton =
                new Button("Delete");

        /** Currently displayed save, or null when unavailable. */
        private SavedGame savedGame;

        /**
         * Creates a graphical save slot for the selected mode.
         *
         * <p>Initialises reusable graphical components and
         * registers the loading and deletion callbacks.</p>
         *
         * @param mode the gameplay mode represented by this slot
         * @throws NullPointerException if the mode is null
         */
        private SaveSlot(GameMode mode) {

            this.mode = mode;

            String prefix =
                    mode.name().toLowerCase(Locale.ROOT);

            Label title = new Label(
                    modeName(mode).toUpperCase(Locale.ROOT)
                            + " MODE"
            );

            title.getStyleClass().add("save-slot-title");

            detailLabel.setId(prefix + "-save-detail");

            detailLabel.getStyleClass().add(
                    "save-slot-detail"
            );

            detailLabel.setWrapText(true);

            scoreLabel.setId(prefix + "-save-score");

            coinsLabel.setId(prefix + "-save-coins");

            progressLabel.setId(prefix + "-save-progress");

            savedAtLabel.setId(prefix + "-save-date");

            savedAtLabel.getStyleClass().add(
                    "save-slot-date"
            );

            progressBar.setId(
                    prefix + "-save-progress-bar"
            );

            progressBar.setMaxWidth(Double.MAX_VALUE);

            VBox scoreMetric =
                    createMetric("SCORE", scoreLabel);

            VBox coinMetric =
                    createMetric("COINS", coinsLabel);

            VBox progressMetric =
                    createMetric("PROGRESS", progressLabel);

            if (mode == GameMode.ENDLESS) {

                progressMetric.setVisible(false);

                progressMetric.setManaged(false);

                progressBar.setVisible(false);

                progressBar.setManaged(false);
            }

            HBox metrics = new HBox(
                    16,
                    scoreMetric,
                    coinMetric,
                    progressMetric
            );

            HBox.setHgrow(
                    scoreMetric,
                    Priority.ALWAYS
            );

            HBox.setHgrow(
                    coinMetric,
                    Priority.ALWAYS
            );

            HBox.setHgrow(
                    progressMetric,
                    Priority.ALWAYS
            );

            loadButton.setId(prefix + "-load-button");

            deleteButton.setId(prefix + "-delete-button");

            loadButton.getStyleClass().add(
                    "save-primary-button"
            );

            deleteButton.getStyleClass().add(
                    "save-delete-button"
            );

            loadButton.setMaxWidth(Double.MAX_VALUE);

            deleteButton.setPrefWidth(120);

            HBox.setHgrow(
                    loadButton,
                    Priority.ALWAYS
            );

            loadButton.setOnAction(
                    event -> loadGame(this)
            );

            deleteButton.setOnAction(
                    event -> deleteGame(this)
            );

            HBox actions = new HBox(
                    12,
                    loadButton,
                    deleteButton
            );

            Region spacer = new Region();

            VBox.setVgrow(spacer, Priority.ALWAYS);

            container = new VBox(
                    7,
                    title,
                    detailLabel,
                    metrics,
                    progressBar,
                    savedAtLabel,
                    spacer,
                    actions
            );

            container.setId(prefix + "-save-slot");

            container.getStyleClass().add(
                    "save-slot-card"
            );

            container.setMaxWidth(Double.MAX_VALUE);

            showEmpty();
        }

        /**
         * Creates a reusable graphical gameplay statistic.
         *
         * @param title the statistic heading
         * @param value the existing value label
         * @return the configured statistic container
         */
        private VBox createMetric(
                String title,
                Label value) {

            Label heading = new Label(title);

            heading.getStyleClass().add(
                    "save-metric-heading"
            );

            value.getStyleClass().add(
                    "save-metric-value"
            );

            return new VBox(3, heading, value);
        }

        // =================================================
        // Valid saved game
        // =================================================

        /**
         * Displays a successfully loaded saved game.
         *
         * <p>Adventure saves display their level and objective
         * progress. Endless saves display their difficulty
         * and collected coin count.</p>
         *
         * <p>Both loading and deletion are enabled after
         * the saved information has been displayed.</p>
         *
         * @param savedGame the successfully loaded saved game
         * @throws NullPointerException if the saved game is null
         * @throws java.util.NoSuchElementException if an Endless
         *         save does not provide a difficulty profile
         */
        private void showSavedGame(SavedGame savedGame) {

            this.savedGame = savedGame;

            if (mode == GameMode.ADVENTURE) {

                detailLabel.setText(
                        "Level " + savedGame.levelNumber()
                );

            } else {

                String difficulty =
                        savedGame.difficulty()
                                .orElseThrow()
                                .name()
                                .toLowerCase(Locale.ROOT);

                String displayName =
                        Character.toUpperCase(
                                difficulty.charAt(0)
                        ) + difficulty.substring(1);

                detailLabel.setText(
                        displayName + " difficulty"
                );
            }

            scoreLabel.setText(
                    Integer.toString(savedGame.score())
            );

            if (mode == GameMode.ADVENTURE) {

                coinsLabel.setText(
                        savedGame.coinsCollected()
                                + " / "
                                + savedGame.snapshot()
                                .coinTarget()
                );

            } else {

                coinsLabel.setText(
                        Integer.toString(
                                savedGame.coinsCollected()
                        )
                );
            }

            double progress =
                    savedGame.snapshot()
                            .objectiveProgress();

            progressBar.setProgress(progress);

            progressLabel.setText(
                    Math.round(progress * 100) + "%"
            );

            savedAtLabel.setText(
                    "Saved: "
                            + DATE_FORMAT.format(
                            savedGame.savedAt()
                    )
            );

            loadButton.setDisable(false);

            deleteButton.setDisable(false);
        }

        // =================================================
        // Empty save slot
        // =================================================

        /**
         * Displays an empty save slot.
         *
         * <p>Both loading and deletion are disabled.</p>
         */
        private void showEmpty() {

            showNoData(
                    "No saved game",
                    "Start a new game and save it "
                            + "from the pause menu.",
                    false
            );
        }

        // =================================================
        // Invalid or corrupted saved game
        // =================================================

        /**
         * Displays an existing save that cannot be read.
         *
         * <p>Loading is disabled, but deletion remains
         * available to remove the unreadable save.</p>
         */
        private void showUnreadable() {

            showNoData(
                    "Saved game unavailable",
                    "The save could not be read. "
                            + "You may delete or replace it.",
                    true
            );
        }

        // =================================================
        // Storage access failure
        // =================================================

        /**
         * Displays a save slot whose storage is inaccessible.
         *
         * <p>Both loading and deletion are disabled.</p>
         */
        private void showUnavailable() {

            showNoData(
                    "Unable to access save slot",
                    "Check file permissions or storage access.",
                    false
            );
        }

        /**
         * Updates the slot when no readable save is available.
         *
         * <p>Clears the displayed snapshot and gameplay
         * statistics without modifying persistent storage.</p>
         *
         * @param detail the description of the slot state
         * @param message the explanatory availability message
         * @param allowDeletion whether deletion remains available
         */
        private void showNoData(
                String detail,
                String message,
                boolean allowDeletion) {

            savedGame = null;

            detailLabel.setText(detail);

            scoreLabel.setText("—");

            coinsLabel.setText("—");

            progressLabel.setText("—");

            progressBar.setProgress(0.0);

            savedAtLabel.setText(message);

            savedAtLabel.setWrapText(true);

            loadButton.setDisable(true);

            deleteButton.setDisable(!allowDeletion);
        }
    }
}