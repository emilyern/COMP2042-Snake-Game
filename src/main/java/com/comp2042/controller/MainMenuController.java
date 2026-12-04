package com.comp2042.controller;

import com.comp2042.app.Main;
import com.comp2042.app.SceneNavigator;
import com.comp2042.app.ViewManager;
import com.comp2042.app.WindowAppearance;

import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class MainMenuController {

    private final ViewManager viewManager =
            Main.getViewManager();

    // F02 - Shared menu action coordination.
    private final MenuActions menuActions =
            new MenuActions(
                    this::startGame,
                    this::showInstructions,
                    this::showSettings
            );

    // =====================================================
    // F02 - Main menu button handlers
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
    // Game initialisation and navigation
    // =====================================================

    private void startGame() {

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
                        navigator
                );

        gameStage.setScene(gameScene);

        navigator.showGame(
                gameStage::show
        );
    }

    private Scene createGameScene(
            Stage gameStage,
            SceneNavigator navigator) {

        GameConfig config =
                GameConfig.defaults();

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

        // F01 - Preserve interactive pause controls.
        controller.installPauseControls(gameScene);

        return gameScene;
    }

    // =====================================================
    // F02 - Basic instructions dialog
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
                """;

        showInformation(
                "How to Play",
                "Game Controls and Rules",
                instructions
        );
    }

    // =====================================================
    // F02 - Current game settings
    // =====================================================

    private void showSettings() {

        GameConfig config =
                GameConfig.defaults();

        String settings = """
                Difficulty: %s

                Board Size: %d x %d

                Power-ups: %s

                These are the current default game settings.
                """.formatted(
                config.getDifficultyProfile().name(),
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