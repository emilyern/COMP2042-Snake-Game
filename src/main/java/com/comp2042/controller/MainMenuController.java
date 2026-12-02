
package com.comp2042.controller;

import com.comp2042.app.Main;
import com.comp2042.app.ViewManager;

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
import javafx.stage.Stage;

public class MainMenuController {

    // B22 - Use centralised default game settings.
    private final GameConfig config =
            GameConfig.defaults();

    private final ViewManager viewManager =
            Main.getViewManager();

    private Stage gameStage;

    @FXML
    public void handleStart() {

        gameStage = new Stage();

        Scene gameScene = launchGame(gameStage);

        gameStage.setScene(gameScene);

        viewManager.getPrimaryStage().close();

        gameStage.show();
    }

    private Scene launchGame(Stage stage) {

        // B22 - Initialise the game using GameConfig.
        Game game = new Game(config);

        // R03 - Shared random-source dependency.
        RandomSource randomSource =
                new DefaultRandomSource();

        Obstacle obstacle = new Obstacle(
                game.getWidth(),
                game.getHeight(),
                randomSource
        );

        Snake snek = new Snake(
                game.getWidth(),
                game.getHeight(),
                game.isNoBorder(),
                obstacle
        );

        Coin coin = new Coin(
                game.getWidth(),
                game.getHeight(),
                snek,
                obstacle,
                randomSource
        );

        GameView gameView = new GameView(game);

        GameController gameController =
                new GameController(
                        snek,
                        coin,
                        game,
                        gameView,
                        obstacle,
                        stage,
                        randomSource
                );

        // B18 - Use the separated HUD and board layout.
        Scene scene = gameView.createScene(
                snek,
                coin
        );

        scene.setOnKeyPressed(
                gameController::handle
        );

        return scene;
    }

    public ViewManager getViewManager() {

        return viewManager;
    }

    public Stage getGameStage() {

        return gameStage;
    }

    // B22 - Preserve compatibility with existing callers.
    public static int getxValue() {

        return GameConfig.DEFAULT_WIDTH;
    }

    public static int getyValue() {

        return GameConfig.DEFAULT_HEIGHT;
    }
}
