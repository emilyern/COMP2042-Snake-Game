package com.comp2042.controller;

import com.comp2042.event.GameEventDispatcher;
import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventPublisher;
import com.comp2042.event.GameEventType;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GameState;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinFactory;
import com.comp2042.model.powerup.PowerUpContext;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.GameLogger;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;

import javafx.scene.control.Alert;
import javafx.scene.input.KeyEvent;

import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import javafx.util.Duration;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.logging.Logger;

public class GameController {

    // R16 - Centralised gameplay diagnostics.
    private static final Logger LOGGER =
            GameLogger.getLogger(GameController.class);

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

    // R10 - Dedicated keyboard input handler.
    private final InputHandler inputHandler;

    // R11 - Dedicated gameplay-tick execution.
    private final GameLoop gameLoop;

    // R13 - Session-specific event dispatcher.
    private final GameEventDispatcher eventDispatcher =
            new GameEventDispatcher();

    private final GameEventPublisher eventPublisher;

    // R14 - Injected navigation operation.
    private final Runnable navigateToMenu;

    private final ChangeListener<Boolean>
            fullscreenListener;

    private boolean placementExhausted = false;

    public GameController(
            Snake snek,
            Coin coin,
            Game game,
            GameView gameView,
            Obstacle obstacle,
            Stage stage,
            Runnable navigateToMenu) {

        this(
                snek,
                coin,
                game,
                gameView,
                obstacle,
                stage,
                new DefaultRandomSource(),
                navigateToMenu
        );
    }

    public GameController(
            Snake snek,
            Coin coin,
            Game game,
            GameView gameView,
            Obstacle obstacle,
            Stage stage,
            RandomSource randomSource,
            Runnable navigateToMenu) {

        this.snek = snek;

        this.coin = coin;

        this.game = game;

        this.gameView = gameView;

        this.obstacle = obstacle;

        this.stage = stage;

        this.randomSource = randomSource;

        this.coinFactory =
                new CoinFactory(randomSource);

        this.navigateToMenu = Objects.requireNonNull(
                navigateToMenu,
                "Navigation operation must not be null"
        );

        // R13 - Immutable gameplay-event snapshots.
        this.eventPublisher =
                new GameEventPublisher(
                        eventDispatcher,
                        () -> this.game.getScorePoints(),
                        playbackControl::getState,
                        () -> this.game.gameWon(),
                        () -> this.snek.getDead()
                );

        registerPresentationObservers();

        // R11/R13 - Independent gameplay execution.
        this.gameLoop =
                new GameLoop(
                        this::checkGameTermination,
                        this::moveSnake,
                        this::powerCoin,
                        this::incrementCollectionScore,
                        () -> this.game.gameWon(),
                        this::newCoin,
                        this::completeMovementTick
                );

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

        // R10 - Delegate keyboard input.
        this.inputHandler =
                new InputHandler(
                        inputState,
                        playbackControl,
                        fullscreenControl,
                        this::isGameFinished,
                        stage::isFullScreen,
                        () -> stage.setFullScreen(false),
                        this::reset,
                        this::recordTurn,
                        this::returnToMenu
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

        // R16 - Record session initialisation.
        GameLogger.info(
                LOGGER,
                "Game session initialised: "
                        + game.getWidth()
                        + "x"
                        + game.getHeight()
                        + ", speed="
                        + game.getSpeed()
                        + ", powerUps="
                        + game.isPowerUp()
        );
    }

    // R11 - JavaFX schedules gameplay updates.
    private final Timeline animation =
            new Timeline(
                    new KeyFrame(
                            Duration.seconds(1),
                            event -> runMovementTick()
                    )
            );

    // B13/B14/B15/R09 - Playback lifecycle management.
    private final PlaybackControl playbackControl =
            new PlaybackControl(
                    animation::play,
                    animation::pause,
                    animation::stop
            );

    private final EventHandler<WindowEvent>
            windowHiddenHandler =
            event -> disposeSession();

    // R07 - Adapt gameplay operations for power-up strategies.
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

                    int amount = randomSource.nextInt(
                            game.getWidth()
                                    * game.getHeight() / 20
                    ) + 3;

                    obstacle.newObstacles(
                            snek,
                            coin,
                            amount
                    );

                    game.decMaxScore(
                            obstacle.getObstacles().size()
                    );
                }
            };

    // =====================================================
    // R13 - Event subscriptions
    // =====================================================

    private void registerPresentationObservers() {

        eventDispatcher.subscribe(
                GameEventType.PRESENTATION_UPDATED,
                gameView::onGameEvent
        );
    }

    public boolean subscribe(
            GameEventType type,
            GameEventListener listener) {

        if (playbackControl.isDisposed()) {

            return false;
        }

        return eventDispatcher.subscribe(
                type,
                listener
        );
    }

    public boolean unsubscribe(
            GameEventType type,
            GameEventListener listener) {

        return eventDispatcher.unsubscribe(
                type,
                listener
        );
    }

    // =====================================================
    // R11 - Gameplay execution
    // =====================================================

    private void runMovementTick() {

        gameLoop.tick();
    }

    private boolean moveSnake() {

        return snek.move(
                inputState.getDirection(),
                coin.getPos()
        );
    }

    private void incrementCollectionScore() {

        game.incScore();

        eventPublisher.coinCollected(
                coin.getType()
        );

        eventPublisher.publish(
                GameEventType.SCORE_CHANGED
        );
    }

    // Preserve existing regression-test interface.
    static void finishMovementTick(
            boolean wonAfterCollection,
            Runnable clearInput,
            BooleanSupplier shouldDraw,
            Runnable drawBoard,
            Runnable updateDisplay) {

        GameLoop.finishMovementTick(
                wonAfterCollection,
                clearInput,
                shouldDraw,
                drawBoard,
                updateDisplay
        );
    }

    // =====================================================
    // B15/R13 - Game termination and lifecycle notifications
    // =====================================================

    private boolean checkGameTermination() {

        GameState previous =
                playbackControl.getState();

        boolean terminated =
                playbackControl.checkFinished(
                        isGameFinished()
                );

        eventPublisher.publishTransition(
                previous
        );

        return terminated;
    }

    private void completeMovementTick(
            boolean wonAfterCollection) {

        GameState previous =
                playbackControl.getState();

        playbackControl.completeTick(
                () -> finishMovementTick(
                        wonAfterCollection,
                        inputState::clearKeyPressed,
                        () -> !snek.getDead()
                                || snek.hitSelf(),
                        () -> gameView.render(
                                coin,
                                snek,
                                obstacle
                        ),
                        this::updateGamePresentation
                ),
                this::isGameFinished
        );

        eventPublisher.publishTransition(
                previous
        );
    }

    private void updateGamePresentation() {

        eventPublisher.publish(
                GameEventType.PRESENTATION_UPDATED
        );
    }

    private boolean isGameFinished() {

        return snek.getDead()
                || game.gameWon()
                || placementExhausted
                || playbackControl.isDisposed();
    }

    // =====================================================
    // R10/R13 - Keyboard input and lifecycle events
    // =====================================================

    public void handle(KeyEvent event) {

        GameState previous =
                playbackControl.getState();

        boolean consumed = inputHandler.handle(
                event.getCode(),
                event.isShiftDown()
        );

        if (consumed) {

            event.consume();
        }

        eventPublisher.publishTransition(
                previous
        );
    }

    private void recordTurn(
            Direction previous,
            Direction current) {

        gameView.turnDir(
                snek,
                previous,
                current
        );
    }

    // =====================================================
    // B14/R13/R14/R16 - Navigation and session disposal
    // =====================================================

    private void returnToMenu() {

        detachSessionHandlers();

        publishDisposalAndClear();

        try {

            navigateToMenu.run();

            GameLogger.info(
                    LOGGER,
                    "Returned to main menu successfully"
            );

        } catch (RuntimeException exception) {

            // R16 - Report navigation failure.
            GameLogger.error(
                    LOGGER,
                    "Unable to return to the main menu",
                    exception
            );

            throw exception;
        }
    }

    private void disposeSession() {

        try {

            if (playbackControl.dispose()) {

                publishDisposalAndClear();
            }

        } finally {

            detachSessionHandlers();
        }
    }

    private void publishDisposalAndClear() {

        try {

            eventPublisher.publish(
                    GameEventType.GAME_DISPOSED
            );

        } finally {

            eventDispatcher.clear();

            // R16 - Record observer cleanup.
            GameLogger.info(
                    LOGGER,
                    "Game session disposed; "
                            + "event subscriptions cleared"
            );
        }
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

    // =====================================================
    // Game reset
    // =====================================================

    private void reset() {

        if (playbackControl.isDisposed()) {

            return;
        }

        int previousScore =
                game.getScorePoints();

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

        updateGamePresentation();

        gameView.render(
                coin,
                snek,
                obstacle
        );

        if (previousScore != game.getScorePoints()) {

            eventPublisher.publish(
                    GameEventType.SCORE_CHANGED
            );
        }

        eventPublisher.publish(
                GameEventType.GAME_RESET
        );

        // R16 - Record successful reset.
        GameLogger.info(
                LOGGER,
                "Game session reset; previous score="
                        + previousScore
        );
    }

    // =====================================================
    // R07 - Power-up strategies
    // =====================================================

    private void powerCoin() {

        animation.setRate(
                game.getSpeed()
        );

        snek.ignoreBorders(false);

        coin.applyEffect(powerUpContext);

        game.addPoints(
                coin.getPoints()
        );
    }

    // =====================================================
    // Coin generation
    // =====================================================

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

            GameState previous =
                    playbackControl.getState();

            playbackControl.checkFinished(true);

            eventPublisher.publishTransition(
                    previous
            );

            // R16 - Record placement exhaustion with context.
            GameLogger.warning(
                    LOGGER,
                    "Coin placement exhausted: "
                            + "board="
                            + game.getWidth()
                            + "x"
                            + game.getHeight()
                            + ", score="
                            + game.getScorePoints()
                            + ", obstacles="
                            + obstacle.getObstacles().size(),
                    exception
            );

            // B10 - Preserve the existing user-facing warning.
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