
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

    private Scene gameScene;

    private final ViewManager viewManager =
            Main.getViewManager();

    // R14 - Coordinate navigation through SceneNavigator.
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

        // R14 - Standardise window title and icon.
        WindowAppearance.applyFrom(
                primaryStage,
                gameStage
        );

        launchSnake(
                gameStage,
                navigator
        );

        gameStage.setScene(gameScene);

        // R14 - Show destination before closing source.
        navigator.showGame(
                gameStage::show
        );
    }

    private void launchSnake(
            Stage gameStage,
            SceneNavigator navigator) {

        // B22/R08 - Centralised game configuration.
        GameConfig config =
                GameConfig.defaults();

        Game game =
                new Game(config);

        // R03 - Share an injected random source.
        RandomSource randomSource =
                new DefaultRandomSource();

        Obstacle obstacle =
                new Obstacle(
                        game.getWidth(),
                        game.getHeight(),
                        randomSource
                );

        Snake snek =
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
                        snek,
                        obstacle,
                        randomSource
                );

        // R12 - Separated presentation layer.
        GameView gameView =
                new GameView(game);

        // R14 - Inject navigation callback.
        GameController controller =
                new GameController(
                        snek,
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

        // B18/R12 - Delegate scene construction.
        gameScene =
                gameView.createScene(
                        snek,
                        coin
                );

        // R10 - Register keyboard input handler.
        gameScene.setOnKeyPressed(
                controller::handle
        );
    }

    public ViewManager getViewManager() {

        return viewManager;
    }
}
