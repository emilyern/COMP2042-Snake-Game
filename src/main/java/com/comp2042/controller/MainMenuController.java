package com.comp2042.controller;

import com.comp2042.app.Main;
import com.comp2042.app.SceneNavigator;
import com.comp2042.app.ViewManager;
import com.comp2042.app.WindowAppearance;

import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import com.comp2042.view.GameView;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;

import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Logger;

public class MainMenuController {

    private static final Logger LOGGER =
            GameLogger.getLogger(MainMenuController.class);

    private final ViewManager viewManager =
            Main.getViewManager();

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

        Parent modeRoot = loadSelection(
                loader,
                "game mode selection"
        );

        GameModeController modeController =
                loader.getController();

        Scene modeScene =
                new Scene(modeRoot);

        modeScene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        GameResources.GAME_MODE_STYLESHEET
                ).toExternalForm()
        );

        Runnable returnToMainMenu =
                () -> showMenuScene(mainMenuScene);

        modeController.configure(

                gameMode -> {

                    // F05 - Endless Mode requires difficulty selection.
                    if (gameMode == GameMode.ENDLESS) {

                        showDifficultySelection(
                                modeScene,
                                returnToMainMenu
                        );

                    } else {

                        // Adventure Mode retains its own configuration.
                        returnToMainMenu.run();

                        startGame(
                                GameConfig.forMode(gameMode)
                        );
                    }
                },

                returnToMainMenu
        );

        showMenuScene(modeScene);
    }

    // =====================================================
    // F05 - Endless Mode difficulty selection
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

        Parent difficultyRoot = loadSelection(
                loader,
                "difficulty selection"
        );

        DifficultySelectionController difficultyController =
                loader.getController();

        Scene difficultyScene =
                new Scene(difficultyRoot);

        difficultyScene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        GameResources.DIFFICULTY_SELECTION_STYLESHEET
                ).toExternalForm()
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

                // Back returns to the existing mode-selection scene.
                () -> showMenuScene(modeScene)
        );

        showMenuScene(difficultyScene);
    }

    // =====================================================
    // Shared selection-screen loading and navigation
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

    private void showMenuScene(Scene scene) {

        Stage primaryStage =
                viewManager.getPrimaryStage();

        primaryStage.setScene(scene);

        primaryStage.sizeToScene();
    }

    // =====================================================
    // Gameplay initialisation
    // =====================================================

    private void startGame(GameConfig config) {

        Stage primaryStage =
                viewManager.getPrimaryStage();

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
                        config
                );

        gameStage.setScene(gameScene);

        navigator.showGame(
                gameStage::show
        );

        GameLogger.info(
                LOGGER,
                "Started game mode: "
                        + config.getGameMode()
                        + ", difficulty: "
                        + config.getDifficultyProfile()
        );
    }

    private Scene createGameScene(
            Stage gameStage,
            SceneNavigator navigator,
            GameConfig config) {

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
                        () -> navigator.showMainMenu(
                                gameStage::close
                        )
                );

        Scene gameScene =
                gameView.createScene(
                        snake,
                        coin
                );

        gameScene.setOnKeyPressed(
                controller::handle
        );

        controller.installPauseControls(gameScene);

        return gameScene;
    }

    // =====================================================
    // Gameplay instructions
    // =====================================================

    private void showInstructions() {

        String instructions = """
                CONTROLS

                Arrow Keys - Start and move the snake
                P - Pause or resume the game
                TAB - Restart the game
                F11 - Toggle fullscreen
                ESC - Exit fullscreen or return to main menu

                GAME RULES

                Collect coins to increase your score
                and grow the snake.

                Avoid colliding with obstacles,
                your own body and active board boundaries.

                Special coins provide different effects.

                GAME MODES

                Adventure Mode:
                Complete the required coin objective.

                Endless Mode:
                Survive and achieve the highest possible score.

                ENDLESS DIFFICULTIES

                Easy - Normal speed with border wrapping.
                Normal - Normal speed with solid boundaries.
                Hard - Faster movement with solid boundaries.
                """;

        showInformation(
                "How to Play",
                "Game Controls and Rules",
                instructions
        );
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

                Adventure Mode uses its own configuration.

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