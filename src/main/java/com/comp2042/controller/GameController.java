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
import com.comp2042.model.AdventureBoardSetup;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinFactory;
import com.comp2042.model.powerup.PowerUpContext;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import com.comp2042.view.GameView;
import com.comp2042.view.PauseOverlay;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import javafx.util.Duration;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.logging.Logger;

public class GameController {

    private static final Logger LOGGER =
            GameLogger.getLogger(GameController.class);

    private Snake snake;

    private Coin coin;

    private final GameView gameView;

    private final Game game;

    private final Stage stage;

    private final Obstacle obstacle;

    private final RandomSource randomSource;

    private final CoinFactory coinFactory;

    private final InputState inputState =
            new InputState();

    private final FullscreenControl fullscreenControl;

    private final InputHandler inputHandler;

    private final GameLoop gameLoop;

    private final GameEventDispatcher eventDispatcher =
            new GameEventDispatcher();

    private final GameEventPublisher eventPublisher;

    private final Runnable navigateToMenu;

    private final ChangeListener<Boolean>
            fullscreenListener;

    private boolean placementExhausted = false;

    // F01 - Pause feature components.
    private final PauseActions pauseActions;

    private PauseOverlay pauseOverlay;

    private PauseKeyboardControl pauseKeyboardControl;

    public GameController(
            Snake snake,
            Coin coin,
            Game game,
            GameView gameView,
            Obstacle obstacle,
            Stage stage,
            Runnable navigateToMenu) {

        this(
                snake,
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
            Snake snake,
            Coin coin,
            Game game,
            GameView gameView,
            Obstacle obstacle,
            Stage stage,
            RandomSource randomSource,
            Runnable navigateToMenu) {

        this.snake = snake;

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
                        () -> this.snake.getDead()
                );

        // F01 - Reuse existing playback lifecycle.
        this.pauseActions =
                new PauseActions(
                        playbackControl,
                        this::isGameFinished,
                        eventPublisher::publishTransition,
                        this::returnToMenu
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

        // B19 - Fullscreen control.
        this.fullscreenControl =
                new FullscreenControl(
                        stage::isFullScreen,
                        stage::setFullScreen,
                        fullscreen ->
                                this.gameView.applyFullscreenLayout(
                                        fullscreen,
                                        this.obstacle,
                                        this.snake,
                                        this.coin
                                )
                );

        // R10 - Keyboard input handling.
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

    // =====================================================
    // Animation and playback lifecycle
    // =====================================================

    private final Timeline animation =
            new Timeline(
                    new KeyFrame(
                            Duration.seconds(1),
                            event -> runMovementTick()
                    )
            );

    private final PlaybackControl playbackControl =
            new PlaybackControl(
                    animation::play,
                    animation::pause,
                    animation::stop
            );

    private final EventHandler<WindowEvent>
            windowHiddenHandler =
            event -> disposeSession();

    // =====================================================
    // R07 - Power-up strategies
    // =====================================================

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

                    snake.ignoreBorders(true);
                }

                @Override
                public void generateObstacles() {

                    int obstacleCount =
                            randomSource.nextInt(
                                    game.getWidth()
                                            * game.getHeight() / 20
                            ) + 3;

                    obstacle.newObstacles(
                            snake,
                            coin,
                            obstacleCount
                    );

                    game.decMaxScore(
                            obstacle.getObstacles().size()
                    );
                }
            };

    // =====================================================
    // F01 - Pause and resume feature
    // =====================================================

    public void installPauseControls(Scene scene) {

        Objects.requireNonNull(
                scene,
                "Game scene must not be null"
        );

        if (playbackControl.isDisposed()) {

            throw new IllegalStateException(
                    "Cannot install pause controls on a disposed session"
            );
        }

        if (pauseOverlay != null) {

            throw new IllegalStateException(
                    "Pause controls are already installed"
            );
        }

        PauseOverlay overlay =
                new PauseOverlay(
                        pauseActions::resume,
                        pauseActions::exitToMenu
                );

        overlay.getStylesheets().add(
                ResourceLoader.requireUrl(
                        GameResources.PAUSE_STYLESHEET
                ).toExternalForm()
        );

        overlay.attachTo(scene);

        pauseOverlay = overlay;

        // F01 - Keep overlay visibility synchronised
        // with the existing lifecycle events.
        GameEventListener pauseObserver =
                event -> updatePauseOverlay();

        for (GameEventType type
                : GameEventType.values()) {

            eventDispatcher.subscribe(
                    type,
                    pauseObserver
            );
        }

        pauseKeyboardControl =
                new PauseKeyboardControl(
                        scene,
                        stage,
                        pauseActions::toggle
                );

        updatePauseOverlay();
    }

    private void updatePauseOverlay() {

        if (pauseOverlay == null) {

            return;
        }

        boolean paused =
                pauseActions.isPaused();

        if (pauseOverlay.isVisible() != paused) {

            pauseOverlay.setPaused(paused);
        }
    }

    private void detachPauseControls() {

        if (pauseKeyboardControl != null) {

            pauseKeyboardControl.close();

            pauseKeyboardControl = null;
        }

        if (pauseOverlay != null) {

            pauseOverlay.detach();

            pauseOverlay = null;
        }
    }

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

        // F01 - Defensive guard against movement
        // during an inactive gameplay state.
        if (playbackControl.getState()
                != GameState.RUNNING) {

            return;
        }

        gameLoop.tick();
    }

    private boolean moveSnake() {

        return snake.move(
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
    // B15/R13 - Game termination
    // =====================================================

    private boolean checkGameTermination() {

        GameState previousState =
                playbackControl.getState();

        boolean terminated =
                playbackControl.checkFinished(
                        isGameFinished()
                );

        eventPublisher.publishTransition(
                previousState
        );

        return terminated;
    }

    private void completeMovementTick(
            boolean wonAfterCollection) {

        GameState previousState =
                playbackControl.getState();

        playbackControl.completeTick(
                () -> finishMovementTick(
                        wonAfterCollection,
                        inputState::clearKeyPressed,
                        () -> !snake.getDead()
                                || snake.hitSelf(),
                        () -> gameView.render(
                                coin,
                                snake,
                                obstacle
                        ),
                        this::updateGamePresentation
                ),
                this::isGameFinished
        );

        eventPublisher.publishTransition(
                previousState
        );
    }

    private void updateGamePresentation() {

        eventPublisher.publish(
                GameEventType.PRESENTATION_UPDATED
        );
    }

    private boolean isGameFinished() {

        return snake.getDead()
                || game.gameWon()
                || placementExhausted
                || playbackControl.isDisposed();
    }

    // =====================================================
    // R10/F01 - Keyboard input
    // =====================================================

    public void handle(KeyEvent event) {

        // F01 - The scene-level keyboard filter normally
        // intercepts P before this handler is reached.
        if (event.getCode() == KeyCode.P) {

            event.consume();

            // Fallback for sessions without installed
            // pause keyboard controls.
            if (pauseKeyboardControl == null) {

                pauseActions.toggle();
            }

            return;
        }

        GameState previousState =
                playbackControl.getState();

        boolean consumed = inputHandler.handle(
                event.getCode(),
                event.isShiftDown()
        );

        if (consumed) {

            event.consume();
        }

        eventPublisher.publishTransition(
                previousState
        );
    }

    private void recordTurn(
            Direction previousDirection,
            Direction currentDirection) {

        gameView.turnDir(
                snake,
                previousDirection,
                currentDirection
        );
    }

    // =====================================================
    // B14/R13/R14/R16/F01 - Navigation and disposal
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

            GameLogger.info(
                    LOGGER,
                    "Game session disposed; "
                            + "event subscriptions cleared"
            );
        }
    }

    private void detachSessionHandlers() {

        // F01 - Remove keyboard filters, focus listener
        // and the pause overlay.
        detachPauseControls();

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

        game.resetScore();

        AdventureBoardSetup.initialise(
                game,
                obstacle
        );

        snake = new Snake(
                game.getWidth(),
                game.getHeight(),
                game.isNoBorder(),
                obstacle
        );

        coin = new Coin(
                game.getWidth(),
                game.getHeight(),
                snake,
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
                snake,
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

        // F01 - Ensure the overlay is hidden after reset.
        updatePauseOverlay();

        GameLogger.info(
                LOGGER,
                "Game session reset; previous score="
                        + previousScore
        );
    }

    // =====================================================
    // R07 - Power-up operations
    // =====================================================

    private void powerCoin() {

        animation.setRate(
                game.getSpeed()
        );

        snake.ignoreBorders(false);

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
                    snake,
                    obstacle,
                    game.isPowerUp()
            );

        } catch (
                Coin.NoAvailablePositionException exception
        ) {

            placementExhausted = true;

            GameState previousState =
                    playbackControl.getState();

            playbackControl.checkFinished(true);

            eventPublisher.publishTransition(
                    previousState
            );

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