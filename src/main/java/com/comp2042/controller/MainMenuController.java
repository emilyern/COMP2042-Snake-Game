package com.comp2042.controller;

import com.comp2042.app.Main;
import com.comp2042.app.SceneNavigator;
import com.comp2042.app.ViewManager;
import com.comp2042.app.WindowAppearance;

import com.comp2042.audio.ApplicationAudio;

import com.comp2042.event.GameEventType;

import com.comp2042.model.AdventureBoardSetup;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.model.level.AdventureProgressService;
import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelProgression;
import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.powerup.Coin;

import com.comp2042.persistence.FileAdventureProgressRepository;
import com.comp2042.persistence.FileLeaderboardRepository;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import com.comp2042.view.AdventureHud;
import com.comp2042.view.AdventureWinDialog;
import com.comp2042.view.AudioSettingsView;
import com.comp2042.view.GameView;
import com.comp2042.view.HighScoreHud;
import com.comp2042.view.LeaderboardView;
import com.comp2042.view.SavedGameView;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;

import javafx.stage.Stage;

import com.comp2042.model.BoardStateRestorer;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SaveGameService;
import com.comp2042.persistence.FileSaveGameRepository;

import java.io.IOException;
import java.time.Clock;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * Coordinates main menu navigation and gameplay session creation.
 *
 * <p>Acts as the main entry point for player interactions
 * outside an active gameplay session. Responsibilities include
 * game mode selection, difficulty selection, Adventure level
 * selection, instructions, leaderboard access, audio settings
 * and loading saved gameplay.</p>
 *
 * <p>This controller constructs gameplay models and their
 * associated views and controllers using the selected
 * {@link GameConfig}. Once a gameplay session has been
 * created, active gameplay is coordinated by
 * {@link GameController}.</p>
 *
 * <p>Adventure progression, leaderboard records and saved
 * gameplay are managed through their respective services,
 * separating navigation from persistent storage operations.</p>
 *
 * <p>Application-wide audio is coordinated through
 * {@link ApplicationAudio}, while window transitions
 * are delegated to {@link SceneNavigator}.</p>
 *
 * <p>Menu and gameplay window dimensions are preserved
 * where valid to maintain a consistent application
 * appearance during navigation.</p>
 *
 * <p>Methods interacting with JavaFX graphical components
 * are intended to run on the JavaFX Application Thread.</p>
 *
 * @see GameController
 * @see ViewManager
 * @see SceneNavigator
 * @see GameConfig
 * @see AdventureProgressService
 * @see LeaderboardService
 * @see SaveGameService
 */
public class MainMenuController {

    /** Logger used for navigation, progression and storage failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(MainMenuController.class);

    /** Initial width of newly created menu scenes. */
    private static final double MENU_WIDTH = 760.0;

    /** Initial height of newly created menu scenes. */
    private static final double MENU_HEIGHT = 700.0;

    /** Application-wide manager of menu and gameplay stages. */
    private final ViewManager viewManager =
            Main.getViewManager();

    // F11 - Persistent Adventure progression.

    /**
     * Service coordinating Adventure level completion
     * and persistent progression.
     */
    private final AdventureProgressService adventureProgressService =
            new AdventureProgressService(
                    new FileAdventureProgressRepository()
            );

    /** Current in-memory Adventure level progression. */
    private final LevelProgression levelProgression =
            adventureProgressService.getProgression();

    /** Shared service responsible for saving and loading gameplay. */
    private final SaveGameService saveGameService =
            new SaveGameService(new FileSaveGameRepository());

    /** Whether the initial progression loading warning has been shown. */
    private boolean progressLoadWarningShown;

    // F09 - Shared leaderboard service.

    /** Shared service managing leaderboard qualification and storage. */
    private final LeaderboardService leaderboardService =
            new LeaderboardService(
                    new FileLeaderboardRepository()
            );

    // F10 - Application-wide audio ownership.

    /** Application-wide audio coordinator, when available. */
    private final ApplicationAudio applicationAudio =
            Main.getApplicationAudio();

    /** Coordinator for the primary main menu actions. */
    private final MenuActions menuActions =
            new MenuActions(
                    this::showGameModes,
                    this::showInstructions,
                    this::showSettings
            );

    // =====================================================
    // Main menu button handlers
    // =====================================================

    /**
     * Handles the Play button from the main menu.
     *
     * <p>Delegates to the shared menu actions to display
     * the game mode selection screen.</p>
     */
    @FXML
    public void handleStart() {

        menuActions.playGame();
    }

    /**
     * Handles the How to Play button from the main menu.
     *
     * <p>Delegates to the shared menu actions to display
     * the instructional interface.</p>
     */
    @FXML
    public void handleHowToPlay() {

        menuActions.showInstructions();
    }

    /**
     * Handles the Settings button from the main menu.
     *
     * <p>Delegates to the shared menu actions to display
     * the application settings interface.</p>
     */
    @FXML
    public void handleSettings() {

        menuActions.showSettings();
    }

    /**
     * Opens the saved-game selection interface.
     *
     * <p>The current main menu scene is retained so that
     * the player can return to it after leaving the
     * saved-game interface or restored gameplay.</p>
     *
     * <p>When a saved game is selected, its configuration
     * is reconstructed and validated through
     * {@link BoardStateRestorer}.</p>
     *
     * <p>Saved Adventure gameplay is additionally checked
     * against the current level progression. A saved game
     * belonging to a locked Adventure level is rejected.</p>
     *
     * <p>Adventure saves receive an appropriate callback
     * for reopening the level selection interface.
     * The selected saved session is then passed to the
     * shared gameplay initialisation operation.</p>
     *
     * @see SavedGameView
     * @see SavedGame
     * @see SaveGameService
     */
    @FXML
    public void handleContinueGame() {

        Scene mainMenu =
                viewManager.getPrimaryStage().getScene();

        SavedGameView savedGameView =
                new SavedGameView(
                        saveGameService,
                        saved -> {

                            GameConfig config =
                                    BoardStateRestorer.restoreConfiguration(
                                            saved.snapshot().configuration()
                                    );

                            if (saved.mode() == GameMode.ADVENTURE
                                    && !levelProgression.isUnlocked(
                                    saved.levelNumber())) {

                                throw new IOException(
                                        "Saved Adventure level is not unlocked"
                                );
                            }

                            Runnable reopenLevels = () -> {

                                showMenuScene(mainMenu);

                                showGameModes();

                                Scene modeScene =
                                        viewManager
                                                .getPrimaryStage()
                                                .getScene();

                                showLevelSelection(
                                        modeScene,
                                        () -> showMenuScene(mainMenu)
                                );
                            };

                            startGame(
                                    config,
                                    saved.mode() == GameMode.ADVENTURE
                                            ? reopenLevels
                                            : null,
                                    saved,
                                    mainMenu
                            );
                        },
                        () -> showMenuScene(mainMenu)
                );

        showMenuScene(savedGameView.createScene());
    }

    /**
     * Handles the Leaderboard button from the main menu.
     */
    @FXML
    public void handleLeaderboard() {

        showLeaderboard();
    }

    // =====================================================
    // F09 - Leaderboard screen
    // =====================================================

    /**
     * Creates and displays the leaderboard interface.
     *
     * <p>The leaderboard view receives the shared
     * leaderboard service and a callback that restores
     * the original main menu scene.</p>
     *
     * <p>Ranking retrieval and presentation are delegated
     * to {@link LeaderboardView} rather than being
     * implemented within this controller.</p>
     */
    private void showLeaderboard() {

        Stage primaryStage =
                viewManager.getPrimaryStage();

        Scene mainMenuScene =
                primaryStage.getScene();

        LeaderboardView leaderboardView =
                new LeaderboardView(
                        leaderboardService,
                        () -> showMenuScene(mainMenuScene)
                );

        Scene leaderboardScene =
                leaderboardView.createScene();

        showMenuScene(leaderboardScene);

        GameLogger.info(
                LOGGER,
                "Leaderboard screen opened"
        );
    }

    // =====================================================
    // F15 - Game mode selection
    // =====================================================

    /**
     * Displays the Adventure and Endless game mode selection screen.
     *
     * <p>The interface is loaded from its associated FXML
     * resource and configured through {@link GameModeController}.</p>
     *
     * <p>Endless Mode selection opens the difficulty
     * selection interface. Adventure Mode selection
     * opens the level selection interface.</p>
     *
     * <p>A callback retaining the original main menu
     * scene supports navigation back to the main menu
     * from either selection path.</p>
     *
     * @see GameModeController
     * @see GameMode
     */
    private void showGameModes() {

        Stage primaryStage =
                viewManager.getPrimaryStage();

        Scene mainMenuScene =
                primaryStage.getScene();

        FXMLLoader loader =
                new FXMLLoader(
                        ResourceLoader.requireUrl(
                                GameResources.GAME_MODE_FXML
                        )
                );

        Parent modeRoot =
                loadSelection(
                        loader,
                        "game mode selection"
                );

        GameModeController modeController =
                loader.getController();

        Scene modeScene =
                createMenuScene(
                        modeRoot,
                        GameResources.GAME_MODE_STYLESHEET
                );

        Runnable returnToMainMenu =
                () -> showMenuScene(mainMenuScene);

        modeController.configure(

                gameMode -> {

                    if (gameMode == GameMode.ENDLESS) {

                        showDifficultySelection(
                                modeScene,
                                returnToMainMenu
                        );

                    } else {

                        showLevelSelection(
                                modeScene,
                                returnToMainMenu
                        );
                    }
                },

                returnToMainMenu
        );

        showMenuScene(modeScene);
    }

    // =====================================================
    // F07 / F11 - Adventure level selection
    // =====================================================

    /**
     * Displays the Adventure level selection interface.
     *
     * <p>The interface is configured using the current
     * Adventure progression, allowing the level selection
     * controller to distinguish completed, unlocked and
     * locked levels.</p>
     *
     * <p>Selecting an available level restores the main
     * menu scene before starting the corresponding
     * gameplay session.</p>
     *
     * <p>A reusable navigation callback allows the level
     * selection interface to be reconstructed after
     * gameplay ends. Reconstructing the interface ensures
     * that updated level progression can be displayed.</p>
     *
     * <p>Any previously recorded progression loading
     * failure is reported to the player when required.</p>
     *
     * @param modeScene the game mode selection scene
     * @param returnToMainMenu the operation restoring the main menu
     * @see LevelSelectionController
     * @see LevelProgression
     */
    private void showLevelSelection(
            Scene modeScene,
            Runnable returnToMainMenu) {

        FXMLLoader loader =
                new FXMLLoader(
                        ResourceLoader.requireUrl(
                                GameResources.LEVEL_SELECTION_FXML
                        )
                );

        Parent levelRoot =
                loadSelection(
                        loader,
                        "Adventure level selection"
                );

        LevelSelectionController levelController =
                loader.getController();

        Scene levelScene =
                createMenuScene(
                        levelRoot,
                        GameResources.LEVEL_SELECTION_STYLESHEET
                );

        Runnable reopenLevelSelection =
                () -> showLevelSelection(
                        modeScene,
                        returnToMainMenu
                );

        levelController.configure(

                levelProgression,

                selectedLevel -> {

                    returnToMainMenu.run();

                    startAdventureLevel(
                            selectedLevel,
                            reopenLevelSelection
                    );
                },

                () -> showMenuScene(modeScene)
        );

        showMenuScene(levelScene);

        showProgressLoadWarningIfRequired();

        GameLogger.info(
                LOGGER,
                "Adventure level selection opened"
        );
    }

    // =====================================================
    // F11 - Progress loading failure notification
    // =====================================================

    /**
     * Reports an initial Adventure progression loading failure.
     *
     * <p>The warning is displayed at most once per controller
     * instance to avoid repeatedly interrupting level selection.</p>
     *
     * <p>The player is informed that gameplay can continue
     * using in-memory progression, but new progression
     * cannot be persisted when the original saved progress
     * could not be loaded.</p>
     *
     * <p>The underlying progression service is responsible
     * for preventing the original file from being overwritten.</p>
     */
    private void showProgressLoadWarningIfRequired() {

        if (progressLoadWarningShown) {

            return;
        }

        adventureProgressService.getLoadFailure()
                .ifPresent(exception -> {

                    progressLoadWarningShown = true;

                    GameLogger.warning(
                            LOGGER,
                            "Unable to restore Adventure progression",
                            exception
                    );

                    showProgressWarning(
                            viewManager.getPrimaryStage(),
                            "Adventure progress unavailable",
                            "Your previous Adventure progress "
                                    + "could not be loaded. "
                                    + "You can continue playing, "
                                    + "but new level progression "
                                    + "will not be saved during "
                                    + "this application session. "
                                    + "The original progress file "
                                    + "has not been overwritten."
                    );
                });
    }

    /**
     * Displays a warning dialog concerning Adventure progression.
     *
     * <p>The supplied stage owns the dialog. The operation
     * waits for the player to dismiss the warning before
     * continuing.</p>
     *
     * @param owner the stage owning the warning dialog
     * @param header the warning heading
     * @param content the explanatory warning message
     */
    private void showProgressWarning(
            Stage owner,
            String header,
            String content) {

        Alert alert =
                new Alert(Alert.AlertType.WARNING);

        alert.initOwner(owner);

        alert.setTitle("Adventure Progress");

        alert.setHeaderText(header);

        alert.setContentText(content);

        alert.getDialogPane().setPrefWidth(420);

        alert.showAndWait();
    }

    // =====================================================
    // F07 - Start selected Adventure level
    // =====================================================

    /**
     * Starts a new gameplay session for an Adventure level.
     *
     * <p>The requested level must be unlocked according
     * to the current Adventure progression.</p>
     *
     * <p>The level configuration is retrieved from
     * {@link LevelRepository} and converted into a
     * gameplay configuration using
     * {@link GameConfig#forAdventureLevel(LevelConfig)}.</p>
     *
     * <p>Actual gameplay construction is delegated to
     * the shared game initialisation operation.</p>
     *
     * @param levelNumber the requested Adventure level number
     * @param reopenLevelSelection the operation reopening level selection
     * @throws NullPointerException if the navigation callback is null
     * @throws IllegalArgumentException if the level number is invalid
     * @throws IllegalStateException if the requested level is locked
     */
    private void startAdventureLevel(
            int levelNumber,
            Runnable reopenLevelSelection) {

        Objects.requireNonNull(
                reopenLevelSelection,
                "Level selection action must not be null"
        );

        if (!levelProgression.isUnlocked(levelNumber)) {

            throw new IllegalStateException(
                    "Cannot start locked Adventure level: "
                            + levelNumber
            );
        }

        LevelConfig level =
                LevelRepository.getLevel(levelNumber);

        GameConfig config =
                GameConfig.forAdventureLevel(level);

        startGame(
                config,
                reopenLevelSelection
        );
    }

    // =====================================================
    // F05 - Endless difficulty selection
    // =====================================================

    /**
     * Displays the Endless difficulty selection interface.
     *
     * <p>The interface is loaded from FXML and configured
     * through {@link DifficultySelectionController}.</p>
     *
     * <p>When a difficulty is selected, the corresponding
     * gameplay configuration is created using
     * {@link GameConfig#forEndlessDifficulty(
     * com.comp2042.model.Difficulty)}.</p>
     *
     * <p>The original main menu scene is restored before
     * starting gameplay. The Back action returns to the
     * game mode selection scene.</p>
     *
     * @param modeScene the preceding game mode selection scene
     * @param returnToMainMenu the operation restoring the main menu
     * @see DifficultySelectionController
     */
    private void showDifficultySelection(
            Scene modeScene,
            Runnable returnToMainMenu) {

        FXMLLoader loader =
                new FXMLLoader(
                        ResourceLoader.requireUrl(
                                GameResources.DIFFICULTY_SELECTION_FXML
                        )
                );

        Parent difficultyRoot =
                loadSelection(
                        loader,
                        "difficulty selection"
                );

        DifficultySelectionController difficultyController =
                loader.getController();

        Scene difficultyScene =
                createMenuScene(
                        difficultyRoot,
                        GameResources.DIFFICULTY_SELECTION_STYLESHEET
                );

        difficultyController.configure(

                difficulty -> {

                    GameConfig config =
                            GameConfig.forEndlessDifficulty(
                                    difficulty
                            );

                    returnToMainMenu.run();

                    startGame(config);
                },

                () -> showMenuScene(modeScene)
        );

        showMenuScene(difficultyScene);
    }

    // =====================================================
    // F03 - How to Play interface
    // =====================================================

    /**
     * Creates and displays the How to Play interface.
     *
     * <p>Loads the instructional layout from FXML and
     * configures its controller with a callback that
     * restores the original main menu scene.</p>
     *
     * <p>Instructional content and topic presentation
     * are managed by {@link InstructionsController}.</p>
     */
    private void showInstructions() {

        Scene mainMenuScene =
                viewManager.getPrimaryStage().getScene();

        FXMLLoader loader =
                new FXMLLoader(
                        ResourceLoader.requireUrl(
                                GameResources.INSTRUCTIONS_FXML
                        )
                );

        Parent instructionsRoot =
                loadSelection(
                        loader,
                        "instructions screen"
                );

        InstructionsController instructionsController =
                loader.getController();

        Scene instructionsScene =
                createMenuScene(
                        instructionsRoot,
                        GameResources.INSTRUCTIONS_STYLESHEET
                );

        instructionsController.configure(
                () -> showMenuScene(mainMenuScene)
        );

        showMenuScene(instructionsScene);

        GameLogger.info(
                LOGGER,
                "Instructions screen opened"
        );
    }

    // =====================================================
    // Shared screen loading
    // =====================================================

    /**
     * Loads a menu interface using the supplied FXML loader.
     *
     * <p>Input/output failures are logged with the
     * descriptive screen name and converted into
     * an unchecked exception.</p>
     *
     * <p>Centralising FXML loading provides consistent
     * error reporting across the menu interfaces.</p>
     *
     * @param loader the configured FXML loader
     * @param screenName the descriptive name of the interface
     * @return the root graphical component loaded from FXML
     * @throws IllegalStateException if FXML loading fails
     */
    private Parent loadSelection(
            FXMLLoader loader,
            String screenName) {

        try {

            return loader.load();

        } catch (IOException exception) {

            GameLogger.error(
                    LOGGER,
                    "Unable to load " + screenName,
                    exception
            );

            throw new IllegalStateException(
                    "Unable to load " + screenName,
                    exception
            );
        }
    }

    /**
     * Creates a menu scene using the shared initial dimensions.
     *
     * <p>The supplied stylesheet is resolved through
     * {@link ResourceLoader} and attached to the scene.</p>
     *
     * <p>Existing window dimensions may subsequently
     * be restored when the scene is displayed through
     * {@link #showMenuScene(Scene)}.</p>
     *
     * @param root the root graphical component
     * @param stylesheet the classpath location of the stylesheet
     * @return the newly configured menu scene
     * @throws NullPointerException if either argument is null
     */
    private Scene createMenuScene(
            Parent root,
            String stylesheet) {

        Objects.requireNonNull(root);

        Objects.requireNonNull(stylesheet);

        Scene scene =
                new Scene(
                        root,
                        MENU_WIDTH,
                        MENU_HEIGHT
                );

        scene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        stylesheet
                ).toExternalForm()
        );

        return scene;
    }

    // =====================================================
    // Shared window dimensions
    // =====================================================

    /**
     * Represents an immutable snapshot of a stage's size
     * and screen position.
     *
     * <p>Used when switching menu scenes and creating
     * gameplay windows to preserve a consistent window
     * appearance.</p>
     *
     * <p>Only finite dimensions and positions are applied
     * to a destination stage. Width and height must
     * additionally be positive.</p>
     *
     * @param width the captured stage width
     * @param height the captured stage height
     * @param x the captured horizontal screen position
     * @param y the captured vertical screen position
     */
    private record WindowBounds(
            double width,
            double height,
            double x,
            double y) {

        /**
         * Captures the current dimensions and position
         * of a JavaFX stage.
         *
         * @param stage the stage whose bounds are captured
         * @return an immutable snapshot of the stage bounds
         */
        private static WindowBounds capture(Stage stage) {

            return new WindowBounds(
                    stage.getWidth(),
                    stage.getHeight(),
                    stage.getX(),
                    stage.getY()
            );
        }

        /**
         * Applies valid captured dimensions and positions
         * to the supplied stage.
         *
         * <p>Invalid properties are skipped independently,
         * allowing valid properties to be restored even
         * when another captured value is unavailable.</p>
         *
         * @param stage the stage receiving the captured bounds
         */
        private void applyTo(Stage stage) {

            if (Double.isFinite(width) && width > 0) {

                stage.setWidth(width);
            }

            if (Double.isFinite(height) && height > 0) {

                stage.setHeight(height);
            }

            if (Double.isFinite(x)) {

                stage.setX(x);
            }

            if (Double.isFinite(y)) {

                stage.setY(y);
            }
        }
    }

    // =====================================================
    // Shared menu navigation
    // =====================================================

    /**
     * Displays the supplied scene on the primary stage.
     *
     * <p>Captures the current window bounds before
     * replacing the scene. The stage remains non-resizable
     * and valid captured bounds are restored.</p>
     *
     * <p>Menu audio is requested after navigation to maintain
     * the appropriate application-wide audio state.</p>
     *
     * @param scene the menu scene to display
     * @throws NullPointerException if the scene is null
     */
    private void showMenuScene(Scene scene) {

        Objects.requireNonNull(scene);

        Stage primaryStage =
                viewManager.getPrimaryStage();

        WindowBounds bounds =
                WindowBounds.capture(primaryStage);

        primaryStage.setScene(scene);

        primaryStage.setResizable(false);

        bounds.applyTo(primaryStage);

        playMenuMusic();
    }

    /**
     * Requests the menu audio state when audio is available.
     *
     * <p>Audio playback decisions are delegated to
     * {@link ApplicationAudio}, which manages the
     * application-wide audio lifecycle.</p>
     *
     * <p>When the audio system is unavailable, this
     * operation has no effect.</p>
     */
    private void playMenuMusic() {

        if (applicationAudio != null) {

            applicationAudio.showMenu();
        }
    }

    // =====================================================
    // Gameplay initialisation
    // =====================================================

    /**
     * Starts a new game without an Adventure level
     * selection callback.
     *
     * <p>This overload is used for gameplay configurations
     * that do not require Adventure level navigation.</p>
     *
     * @param config the gameplay configuration
     * @throws NullPointerException if the configuration is null
     *         or requires an Adventure navigation callback
     */
    private void startGame(GameConfig config) {

        startGame(config, null);
    }

    /**
     * Starts a new game using the supplied configuration
     * and optional Adventure navigation callback.
     *
     * <p>Delegates to the shared gameplay initialisation
     * method with no saved gameplay snapshot.</p>
     *
     * @param config the gameplay configuration
     * @param reopenLevelSelection the Adventure level selection
     *                             operation, or null when not required
     */
    private void startGame(
            GameConfig config,
            Runnable reopenLevelSelection) {

        startGame(
                config,
                reopenLevelSelection,
                null,
                viewManager.getPrimaryStage().getScene()
        );
    }

    /**
     * Initialises and displays a new or restored gameplay session.
     *
     * <p>Adventure level configurations require a callback
     * for returning to the level selection interface.</p>
     *
     * <p>The current main menu window bounds are captured,
     * and a separate gameplay stage is initialised.
     * Window appearance is transferred through
     * {@link WindowAppearance}.</p>
     *
     * <p>The gameplay scene is fully constructed before
     * menu-to-game navigation occurs. When loading a save,
     * the Continue Game interface remains displayed until
     * gameplay restoration has succeeded.</p>
     *
     * <p>New gameplay requests the ordinary gameplay audio
     * state. Restored gameplay requests the paused audio
     * state because saved sessions initially remain paused.</p>
     *
     * <p>The selected game configuration is logged after
     * gameplay navigation.</p>
     *
     * @param config the configuration of the gameplay session
     * @param reopenLevelSelection the callback reopening Adventure
     *                             level selection, when required
     * @param saved the saved gameplay to restore, or null for a new game
     * @param mainMenuScene the main menu scene restored after loading
     * @throws NullPointerException if the configuration is null
     *         or a required Adventure navigation callback is missing
     * @throws IllegalArgumentException if saved gameplay data fails
     *         validation during restoration
     */
    private void startGame(
            GameConfig config,
            Runnable reopenLevelSelection,
            SavedGame saved,
            Scene mainMenuScene) {

        Objects.requireNonNull(config);

        if (config.getLevelConfig().isPresent()) {

            Objects.requireNonNull(
                    reopenLevelSelection,
                    "Adventure level selection action must not be null"
            );
        }

        Stage primaryStage =
                viewManager.getPrimaryStage();

        WindowBounds menuBounds =
                WindowBounds.capture(primaryStage);

        SceneNavigator navigator =
                new SceneNavigator(
                        primaryStage::show,
                        primaryStage::close
                );

        viewManager.initGameStage();

        Stage gameStage =
                viewManager.getGameStage();

        WindowAppearance.applyFrom(
                primaryStage,
                gameStage
        );

        Scene gameScene =
                createGameScene(
                        gameStage,
                        navigator,
                        config,
                        reopenLevelSelection,
                        saved
                );

        // Do not navigate away from the Continue page until restoration succeeds.
        if (saved != null) primaryStage.setScene(mainMenuScene);

        gameStage.setScene(gameScene);

        gameStage.setResizable(false);

        menuBounds.applyTo(gameStage);

        navigator.showGame(() -> {

            gameStage.show();

            menuBounds.applyTo(gameStage);

            if (applicationAudio != null) {

                if (saved == null) applicationAudio.showGameplay();
                else applicationAudio.showLoadedGameplayPaused();
            }
        });

        if (config.getLevelConfig().isPresent()) {

            LevelConfig level =
                    config.getLevelConfig().orElseThrow();

            GameLogger.info(
                    LOGGER,
                    "Started Adventure level: "
                            + level.levelNumber()
                            + ", target: "
                            + level.coinTarget()
                            + ", movement rate: "
                            + config.getMovementRate()
            );

        } else {

            GameLogger.info(
                    LOGGER,
                    "Started game mode: "
                            + config.getGameMode()
                            + ", difficulty: "
                            + config.getDifficultyProfile()
            );
        }
    }

    // =====================================================
    // Gameplay scene construction
    // =====================================================

    /**
     * Constructs the models, view and controller required
     * for a gameplay scene.
     *
     * <p>For a new session, the board obstacles are
     * initialised according to the selected configuration,
     * and a new snake and coin are created.</p>
     *
     * <p>For a restored session, the exact obstacle
     * positions, score, snake body and coin state are
     * reconstructed from the saved snapshot rather than
     * generated randomly.</p>
     *
     * <p>A shared random source is supplied to gameplay
     * components for subsequent coin and obstacle generation.</p>
     *
     * <p>The gameplay controller is constructed using the
     * model, view, navigation callback, shared leaderboard
     * service and achievement clock.</p>
     *
     * <p>After scene creation, the following supporting
     * functionality is installed:</p>
     *
     * <ul>
     *     <li>Keyboard input handling.</li>
     *     <li>Pause and saved-game controls.</li>
     *     <li>Category-specific high score presentation.</li>
     *     <li>Gameplay audio and lifecycle subscriptions.</li>
     *     <li>Adventure objectives and progression callbacks,
     *         when a level configuration is present.</li>
     * </ul>
     *
     * <p>Saved controller state is restored after the
     * supporting components have been installed.
     * The restored session remains paused.</p>
     *
     * <p>This method acts as a composition point, connecting
     * specialised gameplay components without implementing
     * their underlying algorithms.</p>
     *
     * @param gameStage the stage that will display gameplay
     * @param navigator the coordinator for window navigation
     * @param config the selected gameplay configuration
     * @param reopenLevelSelection the Adventure level navigation callback
     * @param saved the saved gameplay to restore, or null for a new game
     * @return the constructed gameplay scene
     * @throws IllegalArgumentException if saved gameplay fails
     *         reconstruction or validation
     * @see GameController
     * @see GameView
     * @see BoardStateRestorer
     * @see AdventureBoardSetup
     */
    private Scene createGameScene(
            Stage gameStage,
            SceneNavigator navigator,
            GameConfig config,
            Runnable reopenLevelSelection,
            SavedGame saved) {

        Game game = new Game(config);

        RandomSource randomSource =
                new DefaultRandomSource();

        Obstacle obstacle = saved != null
                ? BoardStateRestorer.restoreObstacles(
                saved.snapshot(),
                randomSource
        )
                : new Obstacle(
                game.getWidth(),
                game.getHeight(),
                randomSource
        );

        if (saved == null) AdventureBoardSetup.initialise(game, obstacle);
        else game.restoreScore(saved.snapshot());

        Snake snake = saved != null
                ? Snake.restore(saved.snapshot(), obstacle)
                : new Snake(
                game.getWidth(),
                game.getHeight(),
                game.isNoBorder(),
                obstacle
        );

        Coin coin = saved != null
                ? new Coin(saved.snapshot().coin())
                : new Coin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                randomSource
        );

        GameView gameView = new GameView(game);

        GameController controller =
                new GameController(
                        snake,
                        coin,
                        game,
                        gameView,
                        obstacle,
                        gameStage,
                        randomSource,
                        () -> returnToMenu(
                                navigator,
                                gameStage
                        ),
                        leaderboardService,
                        Clock.systemUTC()
                );

        Scene gameScene =
                gameView.createScene(
                        snake,
                        coin
                );

        gameScene.setOnKeyPressed(
                controller::handle
        );

        // F01 - Pause controls.

        controller.installSaveGameService(saveGameService);
        controller.installPauseControls(gameScene);

        // F09 - Category-specific high score HUD.

        installHighScoreHud(
                gameScene,
                game,
                controller
        );

        // F10 - Gameplay audio.

        installGameplayAudio(controller);

        // F07 - Adventure-specific functionality.

        config.getLevelConfig().ifPresent(level -> {

            controller.setLevelSelectionAction(
                    () -> {

                        returnToMenu(
                                navigator,
                                gameStage
                        );

                        reopenLevelSelection.run();
                    }
            );

            AdventureHud adventureHud =
                    new AdventureHud(game);

            gameScene.getStylesheets().add(
                    ResourceLoader.requireUrl(
                            GameResources.ADVENTURE_HUD_STYLESHEET
                    ).toExternalForm()
            );

            adventureHud.attachTo(gameScene);

            controller.subscribe(
                    GameEventType.PRESENTATION_UPDATED,
                    event -> adventureHud.update()
            );

            controller.subscribe(
                    GameEventType.GAME_RESET,
                    event -> adventureHud.update()
            );

            controller.setAdventureCompletionAction(
                    () -> handleAdventureCompletion(
                            level,
                            game,
                            controller,
                            gameStage,
                            navigator,
                            reopenLevelSelection
                    )
            );
        });

        if (saved != null) controller.restorePausedSession(saved);

        return gameScene;
    }

    // =====================================================
    // F10 - Gameplay audio integration
    // =====================================================

    /**
     * Installs audio support for a gameplay controller.
     *
     * <p>When the application audio coordinator is available,
     * the gameplay controller receives the shared audio manager.</p>
     *
     * <p>The application audio coordinator subscribes to
     * gameplay lifecycle events to manage background music
     * consistently during starting, pausing, resuming,
     * restarting, finishing and disposing gameplay.</p>
     *
     * <p>Audio behaviour remains separate from the gameplay
     * rules through event-based communication.</p>
     *
     * <p>No audio support is installed when the application
     * audio coordinator is unavailable.</p>
     *
     * @param controller the gameplay controller receiving audio support
     * @see ApplicationAudio
     * @see GameEventType
     */
    private void installGameplayAudio(
            GameController controller) {

        if (applicationAudio == null) {

            return;
        }

        controller.installGameplayAudio(
                applicationAudio.getManager()
        );

        GameEventType[] musicEvents = {

                GameEventType.GAME_STARTED,

                GameEventType.GAME_PAUSED,

                GameEventType.GAME_RESUMED,

                GameEventType.GAME_RESET,

                GameEventType.GAME_OVER,

                GameEventType.GAME_WON,

                GameEventType.GAME_DISPOSED
        };

        for (GameEventType type : musicEvents) {

            controller.subscribe(
                    type,
                    event -> applicationAudio.onGameplayEvent(
                            event.type()
                    )
            );
        }
    }

    /**
     * Returns from gameplay to the main menu.
     *
     * <p>Window navigation is delegated to
     * {@link SceneNavigator}, using the gameplay stage's
     * close operation.</p>
     *
     * <p>Menu background music is requested after
     * navigation completes.</p>
     *
     * @param navigator the coordinator responsible for navigation
     * @param gameStage the gameplay stage to close
     */
    private void returnToMenu(
            SceneNavigator navigator,
            Stage gameStage) {

        navigator.showMainMenu(gameStage::close);

        playMenuMusic();
    }

    // =====================================================
    // F09 - High score HUD integration
    // =====================================================

    /**
     * Installs a category-specific high score display.
     *
     * <p>The high score HUD is created only when the
     * gameplay controller provides a leaderboard category.</p>
     *
     * <p>The HUD initially loads the category's saved
     * high score and compares it with the current
     * gameplay score.</p>
     *
     * <p>Score-change events update the displayed
     * achievement state. Game-reset events reload
     * the saved category record for the new attempt.</p>
     *
     * <p>The HUD receives updates through gameplay
     * event subscriptions rather than being updated
     * directly by the scoring algorithm.</p>
     *
     * @param gameScene the scene receiving the high score HUD
     * @param game the model supplying the current score
     * @param controller the gameplay controller providing
     *                   leaderboard access and event subscriptions
     * @see HighScoreHud
     * @see LeaderboardService
     */
    private void installHighScoreHud(
            Scene gameScene,
            Game game,
            GameController controller) {

        controller.getLeaderboardCategory()
                .ifPresent(category -> {

                    HighScoreHud highScoreHud =
                            new HighScoreHud(
                                    controller.getLeaderboardService(),
                                    category
                            );

                    highScoreHud.attachTo(gameScene);

                    highScoreHud.reload(
                            game.getScorePoints()
                    );

                    controller.subscribe(
                            GameEventType.SCORE_CHANGED,
                            event -> highScoreHud.update(
                                    game.getScorePoints()
                            )
                    );

                    controller.subscribe(
                            GameEventType.GAME_RESET,
                            event -> highScoreHud.reload(
                                    game.getScorePoints()
                            )
                    );
                });
    }

    // =====================================================
    // F07 / F11 - Adventure completion
    // =====================================================

    /**
     * Processes successful completion of an Adventure level.
     *
     * <p>The completed level is recorded through the
     * progression service and persistent storage is attempted.
     * The final collected coin count and score are captured
     * for subsequent outcome presentation.</p>
     *
     * <p>The victory dialog is scheduled through
     * {@link Platform#runLater(Runnable)} so that its
     * presentation occurs through the JavaFX event queue.</p>
     *
     * <p>Before displaying the dialog, the controller checks
     * that the gameplay stage is still visible and the
     * current gameplay attempt remains a valid Adventure
     * victory.</p>
     *
     * <p>When progression cannot be saved, a warning
     * is displayed. The current victory is retained,
     * allowing the player to continue using the
     * in-memory progression.</p>
     *
     * <p>The current victory is checked again after
     * the warning is dismissed, preventing stale outcome
     * presentation if the gameplay session has changed.</p>
     *
     * <p>The victory dialog receives callbacks for starting
     * a selected level, reopening level selection and
     * returning to the main menu.</p>
     *
     * @param level the completed Adventure level configuration
     * @param game the model supplying the completed gameplay result
     * @param controller the controller validating the current victory
     * @param gameStage the gameplay stage owning the victory dialog
     * @param navigator the coordinator for window navigation
     * @param reopenLevelSelection the operation reopening level selection
     * @see AdventureWinDialog
     * @see AdventureProgressService
     * @see GameController#isCurrentAdventureVictory()
     */
    private void handleAdventureCompletion(
            LevelConfig level,
            Game game,
            GameController controller,
            Stage gameStage,
            SceneNavigator navigator,
            Runnable reopenLevelSelection) {

        int levelNumber = level.levelNumber();

        // F11 - Persist the completed level.

        boolean progressionSaved =
                completeAndSaveLevel(levelNumber);

        int collectedCoins =
                game.getCollectedCoinCount();

        int finalScore =
                game.getScorePoints();

        GameLogger.info(
                LOGGER,
                "Adventure level completed: "
                        + levelNumber
                        + ", coins: "
                        + collectedCoins
                        + ", score: "
                        + finalScore
        );

        Runnable returnToMainMenu =
                () -> returnToMenu(
                        navigator,
                        gameStage
                );

        Platform.runLater(() -> {

            if (!gameStage.isShowing()
                    || !controller.isCurrentAdventureVictory()) {

                return;
            }

            if (!progressionSaved) {

                showProgressWarning(
                        gameStage,
                        "Progress could not be saved",
                        "Your level completion is valid. "
                                + "You can continue playing "
                                + "unlocked levels, but your "
                                + "latest progression has not "
                                + "been saved to disk."
                );
            }

            if (!gameStage.isShowing()
                    || !controller.isCurrentAdventureVictory()) {

                return;
            }

            AdventureWinDialog.show(

                    gameStage,

                    level,

                    collectedCoins,

                    finalScore,

                    selectedLevel -> {

                        returnToMainMenu.run();

                        startAdventureLevel(
                                selectedLevel,
                                reopenLevelSelection
                        );
                    },

                    () -> {

                        returnToMainMenu.run();

                        reopenLevelSelection.run();
                    },

                    returnToMainMenu
            );
        });
    }

    // =====================================================
    // F11 - Persistent level completion
    // =====================================================

    /**
     * Records Adventure level completion and attempts
     * to persist the updated progression.
     *
     * <p>The progression service is responsible for
     * validating level completion, updating unlocked
     * levels and saving pending progression.</p>
     *
     * <p>Input/output failures are logged and reported
     * through the return value instead of preventing
     * normal victory presentation.</p>
     *
     * <p>When persistence fails after successful in-memory
     * completion, the completed level remains available
     * for subsequent navigation.</p>
     *
     * @param levelNumber the Adventure level being completed
     * @return {@code true} if the service completes without an
     *         input/output failure; otherwise {@code false}
     * @throws IllegalArgumentException if the level number is invalid
     * @throws IllegalStateException if the level cannot be completed
     */
    private boolean completeAndSaveLevel(int levelNumber) {

        try {

            adventureProgressService.completeLevel(
                    levelNumber
            );

            return true;

        } catch (IOException exception) {

            GameLogger.warning(
                    LOGGER,
                    "Unable to save Adventure level progression",
                    exception
            );

            // The level remains completed in memory.
            // A storage failure must not prevent victory
            // or normal level navigation.

            return false;
        }
    }

    // =====================================================
    // F10 - Dedicated audio settings page
    // =====================================================

    /**
     * Opens the application audio settings interface.
     *
     * <p>If the application audio system has not been
     * initialised, a warning is displayed and navigation
     * to the settings interface is cancelled.</p>
     *
     * <p>Otherwise, an {@link AudioSettingsView} is
     * created using the shared application audio
     * coordinator and a callback that restores the
     * original main menu scene.</p>
     *
     * <p>Audio preference editing, validation and
     * persistence are delegated to the settings view
     * and associated audio components.</p>
     */
    private void showSettings() {

        Stage primaryStage =
                viewManager.getPrimaryStage();

        if (applicationAudio == null) {

            Alert alert =
                    new Alert(Alert.AlertType.WARNING);

            alert.initOwner(primaryStage);

            alert.setTitle("Settings unavailable");

            alert.setHeaderText(
                    "Audio settings are unavailable"
            );

            alert.setContentText(
                    "The audio system has not been initialised."
            );

            alert.showAndWait();

            return;
        }

        Scene mainMenuScene =
                primaryStage.getScene();

        AudioSettingsView settingsView =
                new AudioSettingsView(
                        applicationAudio,
                        () -> showMenuScene(mainMenuScene)
                );

        Scene settingsScene =
                settingsView.createScene();

        showMenuScene(settingsScene);

        GameLogger.info(
                LOGGER,
                "Audio settings screen opened"
        );
    }

    /**
     * Returns the application-wide view manager.
     *
     * @return the view manager responsible for menu
     *         and gameplay stages
     */
    public ViewManager getViewManager() {

        return viewManager;
    }
}