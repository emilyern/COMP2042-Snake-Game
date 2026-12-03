
package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinFactory;
import com.comp2042.model.powerup.PowerUpContext;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;

import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import javafx.util.Duration;

import java.util.function.BooleanSupplier;

public class GameController {

    private Snake snek;

    private Coin coin;

    private GameView gameView;

    private Game game;

    private Stage stage;

    private Obstacle obstacle;

    private final RandomSource randomSource;

    private final CoinFactory coinFactory;

    private final InputState inputState =
            new InputState();

    private final FullscreenControl fullscreenControl;

    private final ChangeListener<Boolean>
            fullscreenListener;

    private boolean placementExhausted = false;

    public GameController(
            Snake snek,
            Coin coin,
            Game game,
            GameView gameView,
            Obstacle obstacle,
            Stage stage) {

        this(
                snek,
                coin,
                game,
                gameView,
                obstacle,
                stage,
                new DefaultRandomSource()
        );
    }

    public GameController(
            Snake snek,
            Coin coin,
            Game game,
            GameView gameView,
            Obstacle obstacle,
            Stage stage,
            RandomSource randomSource) {

        this.snek = snek;

        this.coin = coin;

        this.game = game;

        this.gameView = gameView;

        this.obstacle = obstacle;

        this.stage = stage;

        this.randomSource = randomSource;

        this.coinFactory =
                new CoinFactory(randomSource);

        // B19 - Centralised fullscreen control.
        this.fullscreenControl =
                new FullscreenControl(
                        stage::isFullScreen,
                        stage::setFullScreen,
                        fullscreen ->
                                this.gameView.applyFullscreenLayout(
                                        fullscreen,
                                        this.obstacle,
                                        this.snek,
                                        this.coin
                                )
                );

        this.fullscreenListener =
                (observable, oldValue, newValue) -> {

                    if (!playbackControl.isDisposed()) {

                        fullscreenControl.onStageChanged(
                                newValue
                        );
                    }
                };

        stage.fullScreenProperty().addListener(
                fullscreenListener
        );

        animation.setCycleCount(
                Animation.INDEFINITE
        );

        animation.setRate(
                game.getSpeed()
        );

        // B14 - Dispose the session when the window closes.
        stage.addEventHandler(
                WindowEvent.WINDOW_HIDDEN,
                windowHiddenHandler
        );
    }

    private final Timeline animation =
            new Timeline(
                    new KeyFrame(
                            Duration.seconds(1),
                            event -> {

                                // B15 - Stop finished sessions.
                                if (checkGameTermination()) {

                                    return;
                                }

                                // B09 - Atomic snake movement.
                                boolean collected =
                                        snek.move(
                                                inputState.getDirection(),
                                                coin.getPos()
                                        );

                                boolean wonAfterCollection =
                                        false;

                                if (collected) {

                                    powerCoin();

                                    game.incScore();

                                    // B03 - Detect winning collection.
                                    wonAfterCollection =
                                            game.gameWon();

                                    if (!wonAfterCollection) {

                                        newCoin();
                                    }
                                }

                                completeMovementTick(
                                        wonAfterCollection
                                );
                            }
                    )
            );

    // B13/B14/B15 - Playback lifecycle management.
    private final PlaybackControl playbackControl =
            new PlaybackControl(
                    animation::play,
                    animation::pause,
                    animation::stop
            );

    private final EventHandler<WindowEvent>
            windowHiddenHandler =
            event -> disposeSession();

    // R07 - Adapt the current game session to the
    // operations required by power-up strategies.
    private final PowerUpContext powerUpContext =
            new PowerUpContext() {

                @Override
                public void addSpeedBonus(double bonus) {

                    animation.setRate(
                            game.getSpeed() + bonus
                    );
                }

                @Override
                public void enableBorderWrapping() {

                    snek.ignoreBorders(true);
                }

                @Override
                public void generateObstacles() {

                    // Preserve the existing obstacle
                    // generation parameters.
                    int amount = randomSource.nextInt(
                            game.getWidth()
                                    * game.getHeight() / 20
                    ) + 3;

                    obstacle.newObstacles(
                            snek,
                            coin,
                            amount
                    );

                    // B04 - Recalculate using total obstacles.
                    game.decMaxScore(
                            obstacle.getObstacles().size()
                    );
                }
            };

    // B03 - Preserve testable movement-tick completion.
    static void finishMovementTick(
            boolean wonAfterCollection,
            Runnable clearInput,
            BooleanSupplier shouldDraw,
            Runnable drawBoard,
            Runnable updateDisplay) {

        clearInput.run();

        if (wonAfterCollection
                || shouldDraw.getAsBoolean()) {

            drawBoard.run();
        }

        updateDisplay.run();
    }

    private boolean checkGameTermination() {

        return playbackControl.checkFinished(
                isGameFinished()
        );
    }

    private void completeMovementTick(
            boolean wonAfterCollection) {

        playbackControl.completeTick(
                () -> finishMovementTick(
                        wonAfterCollection,
                        inputState::clearKeyPressed,
                        () -> !snek.getDead()
                                || snek.hitSelf(),
                        () -> gameView.drawGrid(
                                coin,
                                snek,
                                obstacle,
                                gameView.gc
                        ),
                        () -> {

                            gameView.gameWon();

                            gameView.gameOver(snek);

                            gameView.updateScoreLabel();
                        }
                ),
                this::isGameFinished
        );
    }

    private boolean isGameFinished() {

        return snek.getDead()
                || game.gameWon()
                || placementExhausted
                || playbackControl.isDisposed();
    }

    public void handle(KeyEvent event) {

        if (playbackControl.isDisposed()) {

            return;
        }

        // B13 - Explicit pause and resume.
        if (event.getCode().equals(KeyCode.P)) {

            playbackControl.onPauseKey(
                    isGameFinished()
            );

            return;
        }

        if (event.getCode().isArrowKey()) {

            if (!playbackControl.onArrow(
                    isGameFinished()
            )) {

                return;
            }

            Direction inputDirection =
                    toDirection(event.getCode());

            if (inputState.tryChangeDirection(
                    inputDirection
            )) {

                gameView.turnDir(
                        snek,
                        inputState.getLastDirection(),
                        inputState.getDirection()
                );
            }
        }

        if (event.getCode().equals(KeyCode.TAB)) {

            reset();

            gameView.scoreLabel.setText(
                    "Score: " + game.getScorePoints()
            );
        }

        // B19 - Fullscreen keyboard controls.
        if (fullscreenControl.handleKey(
                event.getCode(),
                event.isShiftDown()
        )) {

            event.consume();

            return;
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {

            if (stage.isFullScreen()) {

                stage.setFullScreen(false);

                event.consume();

                return;
            }

            playbackControl.onExit(
                    this::returnToMenu
            );
        }
    }

    private void returnToMenu() {

        detachSessionHandlers();

        MainMenuController mainMenuController =
                new MainMenuController();

        mainMenuController
                .getViewManager()
                .getPrimaryStage()
                .show();

        stage.close();
    }

    private void disposeSession() {

        playbackControl.dispose();

        detachSessionHandlers();
    }

    private void detachSessionHandlers() {

        stage.fullScreenProperty().removeListener(
                fullscreenListener
        );

        stage.removeEventHandler(
                WindowEvent.WINDOW_HIDDEN,
                windowHiddenHandler
        );

        if (stage.getScene() != null) {

            stage.getScene().setOnKeyPressed(null);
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

    private void reset() {

        if (playbackControl.isDisposed()) {

            return;
        }

        animation.jumpTo(Duration.ZERO);

        playbackControl.reset();

        placementExhausted = false;

        obstacle.reset();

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

        animation.setRate(
                game.getSpeed()
        );

        inputState.reset();

        gameView.resetTurns();

        game.resetScore();

        gameView.gameWon();

        gameView.gameOver(snek);

        gameView.updateScoreLabel();

        gameView.drawGrid(
                coin,
                snek,
                obstacle,
                gameView.gc
        );
    }

    // R07 - Execute power-ups through polymorphic strategies.
    private void powerCoin() {

        // Reset previous temporary power-up effects.
        animation.setRate(
                game.getSpeed()
        );

        snek.ignoreBorders(false);

        // Delegate effect selection and execution.
        coin.applyEffect(powerUpContext);

        game.addPoints(
                coin.getPoints()
        );
    }

    private void newCoin() {

        try {

            coin = coinFactory.createCoin(
                    game.getWidth(),
                    game.getHeight(),
                    snek,
                    obstacle,
                    game.isPowerUp()
            );

        } catch (
                Coin.NoAvailablePositionException exception
        ) {

            placementExhausted = true;

            playbackControl.checkFinished(true);

            Alert alert = new Alert(
                    Alert.AlertType.WARNING
            );

            alert.setTitle(
                    "Placement unavailable"
            );

            alert.setHeaderText(
                    "No available space for a new coin"
            );

            alert.setContentText(
                    "Press TAB to restart the game."
            );

            alert.show();
        }
    }
}
