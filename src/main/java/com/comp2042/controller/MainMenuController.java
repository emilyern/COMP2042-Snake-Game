
package com.comp2042.controller;

import com.comp2042.app.Main;
import com.comp2042.app.ViewManager;
import com.comp2042.model.Game;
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

    private static final int X = 20;
    private static final int Y = 20;

    private static final boolean POWER_UP = true;

    private static final char DIFFICULTY = 'N';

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

        Game game = new Game(
                X,
                Y,
                POWER_UP,
                DIFFICULTY
        );

        // R03 - Shared random source for the game session.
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

        // B18 - Create a structured gameplay scene
        // with separate HUD and gameplay areas.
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

    public static int getxValue() {

        return X;
    }

    public static int getyValue() {

        return Y;
    }
}
