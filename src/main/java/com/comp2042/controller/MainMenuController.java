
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

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelProgression;
import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.powerup.Coin;

import com.comp2042.persistence.FileLeaderboardRepository;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import com.comp2042.view.AdventureHud;
import com.comp2042.view.AdventureWinDialog;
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

    // F07 - Shared Adventure progression.

    private final LevelProgression levelProgression =
            new LevelProgression();

    // F09 - Shared leaderboard service.

    private final LeaderboardService leaderboardService =
            new LeaderboardService(
                    new FileLeaderboardRepository()
            );

    // F10 - Use application-wide audio ownership.
    // May be null during isolated FXML resource tests.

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
    // F07 - Adventure level selection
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

        GameLogger.info(
                LOGGER,
                "Adventure level selection opened"
        );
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
                viewManager
                        .getPrimaryStage()
                        .getScene();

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

    // =====================================================
    // Shared menu scene construction
    // =====================================================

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

            if (Double.isFinite(width)
                    && width > 0) {

                stage.setWidth(width);
            }

            if (Double.isFinite(height)
                    && height > 0) {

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

        // F10 - Continue menu music without restarting
        // the track during navigation.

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
                        reopenLevelSelection
                );

        gameStage.setScene(gameScene);

        gameStage.setResizable(false);

        menuBounds.applyTo(gameStage);

        navigator.showGame(() -> {

            gameStage.show();

            menuBounds.applyTo(gameStage);

            // F10 - Switch from menu music to
            // gameplay music when the game appears.

            if (applicationAudio != null) {

                applicationAudio.showGameplay();
            }
        });

        if (config.getLevelConfig().isPresent()) {

            LevelConfig level =
                    config.getLevelConfig()
                            .orElseThrow();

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
            Runnable reopenLevelSelection) {

        Game game =
                new Game(config);

        RandomSource randomSource =
                new DefaultRandomSource();

        Obstacle obstacle =
                new Obstacle(
                        game.getWidth(),
                        game.getHeight(),
                        randomSource
                );

        AdventureBoardSetup.initialise(
                game,
                obstacle
        );

        Snake snake =
                new Snake(
                        game.getWidth(),
                        game.getHeight(),
                        game.isNoBorder(),
                        obstacle
                );

        Coin coin =
                new Coin(
                        game.getWidth(),
                        game.getHeight(),
                        snake,
                        obstacle,
                        randomSource
                );

        GameView gameView =
                new GameView(game);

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

        // F01 - Install pause controls.

        controller.installPauseControls(
                gameScene
        );

        // F09 - Category-specific high score HUD.

        installHighScoreHud(
                gameScene,
                game,
                controller
        );

        // F10 - Gameplay effects and music lifecycle.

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

        // Respond to existing gameplay lifecycle events.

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

        navigator.showMainMenu(
                gameStage::close
        );

        // Restore menu music after the game session
        // has been closed and disposed.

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
    // F07 - Adventure completion and navigation
    // =====================================================

    private void handleAdventureCompletion(
            LevelConfig level,
            Game game,
            GameController controller,
            Stage gameStage,
            SceneNavigator navigator,
            Runnable reopenLevelSelection) {

        int levelNumber =
                level.levelNumber();

        levelProgression.completeLevel(
                levelNumber
        );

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
    // Current game settings
    // =====================================================

    private void showSettings() {

        GameConfig config =
                GameConfig.defaults();

        String settings = """
                Board Size: %d x %d

                Power-ups: %s

                Adventure Mode uses level-specific
                gameplay configurations.

                Endless Mode difficulty is selected
                before starting gameplay.
                """.formatted(
                config.getWidth(),
                config.getHeight(),
                config.isPowerUp()
                        ? "Enabled"
                        : "Disabled"
        );

        showInformation(
                "Settings",
                "Current Game Settings",
                settings
        );
    }

    private void showInformation(
            String title,
            String header,
            String content) {

        Alert alert =
                new Alert(
                        Alert.AlertType.INFORMATION
                );

        alert.initOwner(
                viewManager.getPrimaryStage()
        );

        alert.setTitle(title);

        alert.setHeaderText(header);

        alert.setContentText(content);

        alert.getDialogPane().setPrefWidth(420);

        alert.showAndWait();
    }

    public ViewManager getViewManager() {

        return viewManager;
    }
}
