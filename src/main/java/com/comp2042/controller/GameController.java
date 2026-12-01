
package com.comp2042.controller;

import com.comp2042.view.GameView;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.powerup.*;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameController {
    private Snake snek;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private Obstacle obstacle;

    private final RandomSource randomSource;

    public static Direction key = Direction.LEFT;
    public static Direction lastKey = Direction.LEFT;
    private boolean keyPressed = false;

    public GameController(Snake snek, Coin coin, Game game,
                          GameView gameView, Obstacle obstacle, Stage stage) {

        this(snek, coin, game, gameView, obstacle, stage,
                new DefaultRandomSource());
    }

    public GameController(Snake snek, Coin coin, Game game,
                          GameView gameView, Obstacle obstacle, Stage stage,
                          RandomSource randomSource) {

        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.randomSource = randomSource;

        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    private final Timeline animation = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {

                if (snek.getDead()) {
                    return;
                } else {

                    snek.move(key);

                    if (!snek.getDead() && snek.ateCoin(coin)) {
                        powerCoin();
                        game.incScore();

                        if (game.gameWon()) {
                            gameView.drawGrid(coin, snek, obstacle, gameView.gc);
                            return;
                        }

                        newCoin();
                    }

                    keyPressed = false;

                    if (!snek.getDead() || snek.hitSelf()) {
                        gameView.drawGrid(coin, snek, obstacle, gameView.gc);
                    }

                    gameView.gameWon();
                    gameView.gameOver(snek);
                    gameView.updateScoreLabel();
                }
            }));

    public void handle(KeyEvent event) {
        if (event.getCode().isArrowKey()) animation.play();

        Direction inputDirection = toDirection(event.getCode());

        if (valKey(inputDirection) && !keyPressed) {
            lastKey = key;
            key = inputDirection;
            keyPressed = true;
            gameView.turnDir(snek);
        }

        if (event.getCode().equals(KeyCode.P)) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            gameView.scoreLabel.setText("Score: " + game.getScorePoints());
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
            gameView.scoreLabel.setStyle("-fx-font-size: 35;");
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
            gameView.scoreLabel.setStyle("-fx-font-size: 15;");
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            MainMenuController mainMenuController = new MainMenuController();
            mainMenuController.getViewManager().getPrimaryStage().show();
            mainMenuController.getViewManager().getGameStage().close();
        }
    }

    private Direction toDirection(KeyCode keyCode) {
        return switch (keyCode) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    private boolean valKey(Direction inputDirection) {
        if (inputDirection == null) {
            return false;
        }

        return switch (inputDirection) {
            case LEFT -> key != Direction.RIGHT;
            case RIGHT -> key != Direction.LEFT;
            case DOWN -> key != Direction.DOWN;
            case UP -> key != Direction.DOWN;
        };
    }

    private void reset() {

        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snek = new Snake(
                game.getWidth(),
                game.getHeight(),
                game.isNoBorder(),
                obstacle
        );

        coin = new Coin(
                game.getWidth(),
                game.getHeight(),
                snek,
                obstacle,
                randomSource
        );

        animation.setRate(game.getSpeed());
        key = Direction.LEFT;
        keyPressed = false;
        game.resetScore();
        obstacle.reset();

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snek, obstacle, gameView.gc);
    }

    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snek.ignoreBorders(false);

        if (coin.getClass().equals(RainbowCoin.class)) {

            RainbowCoin tempCoin = (RainbowCoin) coin;
            animation.setRate(game.getSpeed() + tempCoin.getSpeedBonus());

        } else if (coin.getClass().equals(SilverCoin.class)) {

            obstacle.newObstacles(
                    snek,
                    coin,
                    randomSource.nextInt(
                            game.getWidth() * game.getHeight() / 20
                    ) + 3
            );

            game.decMaxScore(obstacle.getObstacles().size());

        } else if (coin.getClass().equals(BlueCoin.class)) {

            snek.ignoreBorders(true);
        }

        game.addPoints(coin.getPoints());
    }

    private void newCoin() {
        if (game.isPowerUp()) {

            int ran = randomSource.nextInt(12);

            if (ran == 1) {
                coin = new GoldCoin(
                        game.getWidth(), game.getHeight(),
                        snek, obstacle, randomSource
                );

            } else if (ran == 1) {
                coin = new RainbowCoin(
                        game.getWidth(), game.getHeight(),
                        snek, obstacle, randomSource
                );

            } else if (ran == 3) {
                coin = new BlueCoin(
                        game.getWidth(), game.getHeight(),
                        snek, obstacle, randomSource
                );

            } else if (ran == 4 && obstacle.getObstacles().size() == 0) {
                coin = new SilverCoin(
                        game.getWidth(), game.getHeight(),
                        snek, obstacle, randomSource
                );

            } else {
                coin = new Coin(
                        game.getWidth(), game.getHeight(),
                        snek, obstacle, randomSource
                );
            }

        } else {
            coin = new Coin(
                    game.getWidth(), game.getHeight(),
                    snek, obstacle, randomSource
            );
        }
    }
}
