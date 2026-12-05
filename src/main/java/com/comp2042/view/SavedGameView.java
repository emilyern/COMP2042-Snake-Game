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
 * The view delegates gameplay restoration to an injected
 * loading action and persistence to SaveGameService.
 */
public final class SavedGameView {

    private static final Logger LOGGER =
            Logger.getLogger(SavedGameView.class.getName());

    private static final double WIDTH = 760.0;
    private static final double HEIGHT = 700.0;

    private static final String STYLESHEET =
            "/css/saved-games.css";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy, HH:mm",
                    Locale.ENGLISH
            ).withZone(ZoneId.systemDefault());

    /**
     * Loads the selected saved game.
     * The action must restore gameplay before returning.
     */
    @FunctionalInterface
    public interface LoadAction {

        void load(SavedGame savedGame)
                throws IOException;
    }

    private final SaveGameService service;

    private final LoadAction loadAction;

    private final Runnable backAction;

    private final Predicate<GameMode> deleteConfirmation;

    private final Predicate<SavedGame> loadConfirmation;

    private final Map<GameMode, SaveSlot> slots =
            new EnumMap<>(GameMode.class);

    private final Label statusLabel = new Label();

    private Scene scene;

    private boolean busy;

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

    public SavedGameView(
            SaveGameService service,
            LoadAction loadAction,
            Runnable backAction,
            Predicate<GameMode> deleteConfirmation) {

        this(service, loadAction, backAction, deleteConfirmation, null);
    }

    public SavedGameView(SaveGameService service, LoadAction loadAction,
                         Runnable backAction, Predicate<GameMode> deleteConfirmation,
                         Predicate<SavedGame> loadConfirmation) {
        this.service =
                Objects.requireNonNull(service);

        this.loadAction =
                Objects.requireNonNull(loadAction);

        this.backAction =
                Objects.requireNonNull(backAction);

        this.deleteConfirmation =
                deleteConfirmation == null
                        ? this::confirmDeletion
                        : deleteConfirmation;
        this.loadConfirmation = loadConfirmation == null
                ? this::confirmLoad : loadConfirmation;
    }

    // =====================================================
    // Scene construction
    // =====================================================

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

            } else if (!current.get().equals(
                    slot.savedGame)) {

                refreshRequired = true;

                errorMessage =
                        "The saved game has changed. "
                                + "Please review it before loading.";

            } else {

                // Restoration is delegated to the
                // gameplay loading implementation.

                if (loadConfirmation.test(current.get())) {
                    // A modal confirmation can outlive the file on disk.
                    Optional<SavedGame> confirmed = service.load(slot.mode);
                    if (confirmed.isEmpty() || !confirmed.get().equals(current.get())) {
                        refreshRequired = true;
                        errorMessage = "The saved game changed. Please review it before loading.";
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

    private boolean confirmLoad(SavedGame saved) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        if (scene.getWindow() != null) {
            alert.initOwner(scene.getWindow());
            alert.initModality(Modality.WINDOW_MODAL);
        }
        alert.setTitle("Load Saved Game");
        alert.setHeaderText("Continue " + modeName(saved.mode()) + " gameplay?");
        alert.setContentText("The game will open paused. Your saved file will remain available until completion or deletion.");
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.CANCEL);
        return alert.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }

    private boolean confirmDeletion(GameMode mode) {

        Alert alert =
                new Alert(
                        Alert.AlertType.CONFIRMATION
                );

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

    private static String modeName(GameMode mode) {

        return switch (mode) {

            case ADVENTURE -> "Adventure";

            case ENDLESS -> "Endless";
        };
    }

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

    private final class SaveSlot {

        private final GameMode mode;

        private final VBox container;

        private final Label detailLabel = new Label();

        private final Label scoreLabel = new Label();

        private final Label coinsLabel = new Label();

        private final Label progressLabel = new Label();

        private final Label savedAtLabel = new Label();

        private final ProgressBar progressBar =
                new ProgressBar(0.0);

        private final Button loadButton =
                new Button("Load Game");

        private final Button deleteButton =
                new Button("Delete");

        private SavedGame savedGame;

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

        private void showUnavailable() {

            showNoData(
                    "Unable to access save slot",
                    "Check file permissions or storage access.",
                    false
            );
        }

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