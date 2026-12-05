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
import com.comp2042.view.SavedGameView;

import java.io.IOException;
import java.time.Clock;
import java.util.Objects;
import java.util.logging.Logger;

public class MainMenuController {

    private static final Logger LOGGER =
            GameLogger.getLogger(MainMenuController.class);

    private static final double MENU_WIDTH = 760.0;

    private static final double MENU_HEIGHT = 700.0;

    private final ViewManager viewManager =
            Main.getViewManager();

    // F11 - Persistent Adventure progression.

    private final AdventureProgressService adventureProgressService =
            new AdventureProgressService(
                    new FileAdventureProgressRepository()
            );

    private final LevelProgression levelProgression =
            adventureProgressService.getProgression();

    private final SaveGameService saveGameService =
            new SaveGameService(new FileSaveGameRepository());

    private boolean progressLoadWarningShown;

    // F09 - Shared leaderboard service.

    private final LeaderboardService leaderboardService =
            new LeaderboardService(
                    new FileLeaderboardRepository()
            );

    // F10 - Application-wide audio ownership.

    private final ApplicationAudio applicationAudio =
            Main.getApplicationAudio();

    private final MenuActions menuActions =
            new MenuActions(
                    this::showGameModes,
                    this::showInstructions,
                    this::showSettings
            );

    // =====================================================
    // Main menu button handlers
    // =====================================================

    @FXML
    public void handleStart() {

        menuActions.playGame();
    }

    @FXML
    public void handleHowToPlay() {

        menuActions.showInstructions();
    }

    @FXML
    public void handleSettings() {

        menuActions.showSettings();
    }

    @FXML
    public void handleContinueGame() {
        Scene mainMenu = viewManager.getPrimaryStage().getScene();
        SavedGameView savedGameView = new SavedGameView(saveGameService,
                saved -> {
                    GameConfig config = BoardStateRestorer.restoreConfiguration(saved.snapshot().configuration());
                    if (saved.mode() == GameMode.ADVENTURE && !levelProgression.isUnlocked(saved.levelNumber())) {
                        throw new IOException("Saved Adventure level is not unlocked");
                    }
                    Runnable reopenLevels = () -> {
                        showMenuScene(mainMenu);
                        showGameModes();
                        Scene modeScene = viewManager.getPrimaryStage().getScene();
                        showLevelSelection(modeScene, () -> showMenuScene(mainMenu));
                    };
                    startGame(config, saved.mode() == GameMode.ADVENTURE ? reopenLevels : null,
                            saved, mainMenu);
                }, () -> showMenuScene(mainMenu));
        showMenuScene(savedGameView.createScene());
    }

    @FXML
    public void handleLeaderboard() {

        showLeaderboard();
    }

    // =====================================================
    // F09 - Leaderboard screen
    // =====================================================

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

    private record WindowBounds(
            double width,
            double height,
            double x,
            double y) {

        private static WindowBounds capture(Stage stage) {

            return new WindowBounds(
                    stage.getWidth(),
                    stage.getHeight(),
                    stage.getX(),
                    stage.getY()
            );
        }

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

    private void playMenuMusic() {

        if (applicationAudio != null) {

            applicationAudio.showMenu();
        }
    }

    // =====================================================
    // Gameplay initialisation
    // =====================================================

    private void startGame(GameConfig config) {

        startGame(config, null);
    }

    private void startGame(
            GameConfig config,
            Runnable reopenLevelSelection) {

        startGame(config, reopenLevelSelection, null, viewManager.getPrimaryStage().getScene());
    }

    private void startGame(GameConfig config, Runnable reopenLevelSelection,
                           SavedGame saved, Scene mainMenuScene) {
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
                ? BoardStateRestorer.restoreObstacles(saved.snapshot(), randomSource)
                : new Obstacle(
                        game.getWidth(),
                        game.getHeight(),
                        randomSource
                );

        if (saved == null) AdventureBoardSetup.initialise(game, obstacle);
        else game.restoreScore(saved.snapshot());

        Snake snake = saved != null ? Snake.restore(saved.snapshot(), obstacle)
                : new Snake(
                        game.getWidth(),
                        game.getHeight(),
                        game.isNoBorder(),
                        obstacle
                );

        Coin coin = saved != null ? new Coin(saved.snapshot().coin())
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

    private void returnToMenu(
            SceneNavigator navigator,
            Stage gameStage) {

        navigator.showMainMenu(gameStage::close);

        playMenuMusic();
    }

    // =====================================================
    // F09 - High score HUD integration
    // =====================================================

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

    public ViewManager getViewManager() {

        return viewManager;
    }
}