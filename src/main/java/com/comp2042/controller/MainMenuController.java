package com.comp2042.controller;

import com.comp2042.app.Main;
import com.comp2042.app.ViewManager;
import com.comp2042.app.SceneNavigator;
import com.comp2042.app.WindowAppearance;

import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainMenuController {

    private final ViewManager viewManager =
            Main.getViewManager();

    // R14 - Coordinate application navigation.
    public void handleStart() {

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

        // R17 - Keep the game scene as a local variable.
        Scene gameScene = createGameScene(
                gameStage,
                navigator
        );

        gameStage.setScene(gameScene);

        navigator.showGame(
                gameStage::show
        );
    }

    // R17 - Use a descriptive method name and return
    // the newly created scene directly.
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

        // R17 - Consistent snake naming.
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

        return gameScene;
    }

    public ViewManager getViewManager() {

        return viewManager;
    }
}