
package com.comp2042.controller;

import com.comp2042.event.GameEventDispatcher;
import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventPublisher;
import com.comp2042.event.GameEventType;

import com.comp2042.model.AdventureBoardSetup;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import com.comp2042.model.GameOutcome;
import com.comp2042.model.GameState;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinFactory;
import com.comp2042.model.powerup.TimedPowerUpContext;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import com.comp2042.view.GameEndOverlay;
import com.comp2042.view.GameView;
import com.comp2042.view.PauseOverlay;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.beans.value.ChangeListener;

import javafx.event.EventHandler;

import javafx.scene.Scene;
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

    // F06 - Allow time to recover after Shield absorption.

    private static final long SHIELD_RECOVERY_NANOS =
            750_000_000L;

    // =====================================================
    // Gameplay dependencies
    // =====================================================

    private Snake snake;

    private Coin coin;

    private final GameView gameView;

    private final Game game;

    private final Stage stage;

    private final Obstacle obstacle;

    private final RandomSource randomSource;

    private final CoinFactory coinFactory;

    // =====================================================
    // Input and gameplay management
    // =====================================================

    private final InputState inputState =
            new InputState();

    private final FullscreenControl fullscreenControl;

    private final InputHandler inputHandler;

    private final GameLoop gameLoop;

    // =====================================================
    // Event management
    // =====================================================

    private final GameEventDispatcher eventDispatcher =
            new GameEventDispatcher();

    private final GameEventPublisher eventPublisher;

    private final Runnable navigateToMenu;

    private final ChangeListener<Boolean> fullscreenListener;

    private boolean placementExhausted = false;

    // =====================================================
    // F01 - Pause and resume
    // =====================================================

    private final PauseActions pauseActions;

    private PauseOverlay pauseOverlay;

    private PauseKeyboardControl pauseKeyboardControl;

    // =====================================================
    // F07 - Adventure level completion
    // =====================================================

    private Runnable adventureCompletionAction =
            () -> {};

    private boolean adventureCompletionNotified = false;

    // =====================================================
    // F04 - End screen management
    // =====================================================

    private boolean endScreenNotified = false;

    private Runnable endOverlayDismissAction =
            () -> {};

    private Runnable levelSelectionAction;

    // =====================================================
    // Animation and playback
    // =====================================================

    private final Timeline animation =
            new Timeline(
                    new KeyFrame(
                            Duration.seconds(1),
                            event -> runMovementTick()
                    )
            );

    private final PlaybackControl playbackControl;

    private final EventHandler<WindowEvent> windowHiddenHandler =
            event -> disposeSession();

    // =====================================================
    // F06 - Timed power-up management
    // =====================================================

    private final TimedPowerUpContext powerUpContext;

    private final Timeline powerUpClock =
            new Timeline(
                    new KeyFrame(
                            Duration.millis(50),
                            event -> advancePowerUps()
                    )
            );

    private boolean powerUpClockRunning = false;

    private long lastPowerUpNanos;

    // F06 - Remaining active gameplay recovery time.

    private long shieldRecoveryNanos;

    // =====================================================
    // Constructors
    // =====================================================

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

        this.snake = Objects.requireNonNull(snake);

        this.coin = Objects.requireNonNull(coin);

        this.game = Objects.requireNonNull(game);

        this.gameView = Objects.requireNonNull(gameView);

        this.obstacle = Objects.requireNonNull(obstacle);

        this.stage = Objects.requireNonNull(stage);

        this.randomSource =
                Objects.requireNonNull(randomSource);

        this.navigateToMenu =
                Objects.requireNonNull(navigateToMenu);

        this.coinFactory =
                new CoinFactory(randomSource);

        // F06 - Initialise the timed effect context.

        powerUpContext =
                new TimedPowerUpContext(
                        game::getSpeed,
                        game::isNoBorder,
                        animation::setRate,
                        enabled -> this.snake.ignoreBorders(
                                enabled
                        ),
                        this::generatePowerUpObstacles
                );

        powerUpClock.setCycleCount(
                Animation.INDEFINITE
        );

        playbackControl =
                new PlaybackControl(
                        this::resumePlayback,
                        this::pausePlayback,
                        this::stopPlayback
                );

        // Initialise event publishing.

        eventPublisher =
                new GameEventPublisher(
                        eventDispatcher,
                        game::getScorePoints,
                        playbackControl::getState,
                        game::gameWon,
                        () -> this.snake.getDead()
                );

        // Initialise pause actions.

        pauseActions =
                new PauseActions(
                        playbackControl,
                        this::isGameFinished,
                        eventPublisher::publishTransition,
                        this::returnToMenu
                );

        registerPresentationObservers();

        // Initialise gameplay loop.

        gameLoop =
                new GameLoop(
                        this::checkGameTermination,
                        this::moveSnake,
                        this::powerCoin,
                        this::incrementCollectionScore,
                        game::gameWon,
                        this::newCoin,
                        this::completeMovementTick
                );

        // Initialise fullscreen management.

        fullscreenControl =
                new FullscreenControl(
                        stage::isFullScreen,
                        stage::setFullScreen,
                        fullscreen ->
                                gameView.applyFullscreenLayout(
                                        fullscreen,
                                        obstacle,
                                        this.snake,
                                        this.coin
                                )
                );

        // F06 - Turn rendering is deferred until
        // the queued movement has been validated.
        // Preserve the existing InputHandler interface.

        inputHandler =
                new InputHandler(
                        inputState,
                        playbackControl,
                        fullscreenControl,
                        this::isGameFinished,
                        stage::isFullScreen,
                        () -> stage.setFullScreen(false),
                        this::reset,
                        (previous, current) -> {},
                        this::returnToMenu
                );

        fullscreenListener =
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

        stage.addEventHandler(
                WindowEvent.WINDOW_HIDDEN,
                windowHiddenHandler
        );

        GameLogger.info(
                LOGGER,
                "Game session initialised"
        );
    }

    // =====================================================
    // F06 - Coordinated playback
    // =====================================================

    private void resumePlayback() {

        if (!powerUpClockRunning) {

            lastPowerUpNanos = System.nanoTime();

            powerUpClockRunning = true;

            powerUpClock.play();
        }

        animation.play();
    }

    private void pausePlayback() {

        advancePowerUps();

        powerUpClockRunning = false;

        powerUpClock.pause();

        animation.pause();
    }

    private void stopPlayback() {

        animation.stop();

        powerUpClockRunning = false;

        powerUpClock.stop();

        lastPowerUpNanos = 0L;

        // F06 - Clear recovery and all active effects.

        shieldRecoveryNanos = 0L;

        powerUpContext.clear();
    }

    private void advancePowerUps() {

        if (!powerUpClockRunning) {

            return;
        }

        long now = System.nanoTime();

        long elapsedNanos =
                now - lastPowerUpNanos;

        lastPowerUpNanos = now;

        if (elapsedNanos <= 0) {

            return;
        }

        powerUpContext.advance(
                java.time.Duration.ofNanos(
                        elapsedNanos
                )
        );

        // F06 - Recovery uses the same active
        // gameplay time as the power-up effects.

        if (shieldRecoveryNanos > 0) {

            shieldRecoveryNanos =
                    Math.max(
                            0L,
                            shieldRecoveryNanos
                                    - elapsedNanos
                    );
        }
    }

    // =====================================================
    // Event subscription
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
    // F01 - Pause controls
    // =====================================================

    public void installPauseControls(Scene scene) {

        Objects.requireNonNull(scene);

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

        scene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        GameResources.PAUSE_STYLESHEET
                ).toExternalForm()
        );

        overlay.attachTo(scene);

        pauseOverlay = overlay;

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
    // F07 - Adventure completion callback
    // =====================================================

    public void setAdventureCompletionAction(
            Runnable adventureCompletionAction) {

        this.adventureCompletionAction =
                Objects.requireNonNull(
                        adventureCompletionAction,
                        "Adventure completion action must not be null"
                );
    }

    public boolean isCurrentAdventureVictory() {

        return game.getGameMode() == GameMode.ADVENTURE
                && game.getConfig()
                .getLevelConfig()
                .isPresent()
                && adventureCompletionNotified
                && playbackControl.getState()
                == GameState.FINISHED
                && game.gameWon()
                && !snake.getDead()
                && !placementExhausted;
    }

    private void notifyAdventureCompletion() {

        if (game.getGameMode() != GameMode.ADVENTURE) {

            return;
        }

        if (game.getConfig()
                .getLevelConfig()
                .isEmpty()) {

            return;
        }

        if (adventureCompletionNotified) {

            return;
        }

        if (playbackControl.getState()
                != GameState.FINISHED) {

            return;
        }

        if (!game.gameWon()
                || snake.getDead()
                || placementExhausted) {

            return;
        }

        adventureCompletionNotified = true;

        adventureCompletionAction.run();
    }

    // =====================================================
    // F04 - End screen management
    // =====================================================

    public void setLevelSelectionAction(
            Runnable levelSelectionAction) {

        this.levelSelectionAction =
                Objects.requireNonNull(
                        levelSelectionAction,
                        "Level selection action must not be null"
                );
    }

    private void notifyGameCompletion() {

        if (endScreenNotified
                || adventureCompletionNotified) {

            return;
        }

        GameOutcome.resolve(
                game,
                playbackControl.getState(),
                snake.getDead(),
                placementExhausted
        ).ifPresent(this::presentGameOutcome);
    }

    private void presentGameOutcome(
            GameOutcome outcome) {

        if (outcome == GameOutcome.ADVENTURE_VICTORY) {

            notifyAdventureCompletion();

            return;
        }

        endOverlayDismissAction =
                GameEndOverlay.show(
                        stage,
                        game,
                        outcome,
                        getModeDescription(),
                        this::reset,
                        levelSelectionAction == null
                                ? null
                                : this::returnToLevelSelection,
                        this::returnToMenu
                );

        endScreenNotified = true;

        GameLogger.info(
                LOGGER,
                "Game finished: " + outcome
        );
    }

    private String getModeDescription() {

        if (game.getGameMode()
                == GameMode.ADVENTURE) {

            return game.getConfig()
                    .getLevelConfig()
                    .map(level ->
                            "Adventure - Level "
                                    + level.levelNumber()
                                    + ": "
                                    + level.name()
                    )
                    .orElse("Adventure Mode");
        }

        String difficultyName =
                switch (game.getConfig().getDifficultyProfile()) {

                    case EASY -> "Easy";

                    case NORMAL -> "Normal";

                    case HARD -> "Hard";
                };

        return "Endless - " + difficultyName;
    }

    private void dismissEndOverlay() {

        endOverlayDismissAction.run();

        endOverlayDismissAction =
                () -> {};
    }

    private void returnToLevelSelection() {

        if (levelSelectionAction == null
                || playbackControl.isDisposed()) {

            return;
        }

        playbackControl.dispose();

        detachSessionHandlers();

        publishDisposalAndClear();

        try {

            levelSelectionAction.run();

        } catch (RuntimeException exception) {

            GameLogger.error(
                    LOGGER,
                    "Unable to return to Adventure level selection",
                    exception
            );

            throw exception;
        }
    }

    // =====================================================
    // Gameplay loop
    // =====================================================

    private void runMovementTick() {

        if (playbackControl.getState()
                != GameState.RUNNING) {

            return;
        }

        advancePowerUps();

        // F06 - Temporarily suspend snake movement
        // after an absorbed collision.
        //
        // Keep the game RUNNING so the player can
        // queue a legal direction during recovery.

        if (shieldRecoveryNanos > 0) {

            return;
        }

        gameLoop.tick();
    }

    // =====================================================
    // F06 - Shield-aware movement
    // =====================================================

    private boolean moveSnake() {

        Direction direction =
                inputState.getDirection();

        Direction previousDirection =
                inputState.getLastDirection();

        // Record the turn only when the movement
        // can succeed. Record it at the old head
        // position before the snake advances.

        if (inputState.isKeyPressed()
                && previousDirection != direction
                && snake.canMove(
                direction,
                coin.getPos())) {

            gameView.turnDir(
                    snake,
                    previousDirection,
                    direction
            );
        }

        boolean shieldWasActive =
                powerUpContext.isShieldActive();

        boolean collected =
                snake.move(
                        direction,
                        coin.getPos(),
                        powerUpContext::consumeShield
                );

        // A previously active Shield was consumed,
        // and the snake survived the rejected move.

        if (shieldWasActive
                && !powerUpContext.isShieldActive()
                && !snake.getDead()) {

            inputState.rejectPendingDirection();

            shieldRecoveryNanos =
                    SHIELD_RECOVERY_NANOS;

            GameLogger.info(
                    LOGGER,
                    "Shield absorbed a collision"
            );
        }

        return collected;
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

    private boolean checkGameTermination() {

        GameState previousState =
                playbackControl.getState();

        boolean finished =
                playbackControl.checkFinished(
                        isGameFinished()
                );

        eventPublisher.publishTransition(
                previousState
        );

        if (finished) {

            notifyGameCompletion();
        }

        return finished;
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

        notifyGameCompletion();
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
    // Input handling
    // =====================================================

    public void handle(KeyEvent event) {

        if (endScreenNotified
                && playbackControl.getState()
                == GameState.FINISHED) {

            event.consume();

            return;
        }

        if (event.getCode() == KeyCode.P) {

            event.consume();

            if (pauseKeyboardControl == null) {

                pauseActions.toggle();
            }

            return;
        }

        GameState previousState =
                playbackControl.getState();

        boolean consumed =
                inputHandler.handle(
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

    // =====================================================
    // Navigation and session disposal
    // =====================================================

    private void returnToMenu() {

        playbackControl.dispose();

        detachSessionHandlers();

        publishDisposalAndClear();

        try {

            navigateToMenu.run();

            GameLogger.info(
                    LOGGER,
                    "Returned to main menu"
            );

        } catch (RuntimeException exception) {

            GameLogger.error(
                    LOGGER,
                    "Unable to return to main menu",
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
                    "Game session disposed"
            );
        }
    }

    private void detachSessionHandlers() {

        stopPlayback();

        dismissEndOverlay();

        detachPauseControls();

        stage.fullScreenProperty().removeListener(
                fullscreenListener
        );

        stage.removeEventHandler(
                WindowEvent.WINDOW_HIDDEN,
                windowHiddenHandler
        );

        Scene scene =
                stage.getScene();

        if (scene != null) {

            scene.setOnKeyPressed(null);
        }
    }

    // =====================================================
    // Gameplay restart
    // =====================================================

    public void reset() {

        if (playbackControl.isDisposed()) {

            return;
        }

        dismissEndOverlay();

        endScreenNotified = false;

        int previousScore =
                game.getScorePoints();

        animation.jumpTo(Duration.ZERO);

        playbackControl.reset();

        // Clear active effects and Shield recovery.

        stopPlayback();

        placementExhausted = false;

        adventureCompletionNotified = false;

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

        powerUpContext.clear();

        inputState.reset();

        gameView.resetTurns();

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

        updatePauseOverlay();

        GameLogger.info(
                LOGGER,
                "Game session restarted"
        );
    }

    // =====================================================
    // F06 - Power-up effects
    // =====================================================

    private void powerCoin() {

        advancePowerUps();

        coin.applyEffect(
                powerUpContext
        );

        game.addPoints(
                coin.getPoints()
        );
    }

    private void generatePowerUpObstacles() {

        int obstacleCount =
                randomSource.nextInt(
                        game.getWidth()
                                * game.getHeight()
                                / 20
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

        } catch (Coin.NoAvailablePositionException exception) {

            placementExhausted = true;

            GameState previousState =
                    playbackControl.getState();

            playbackControl.checkFinished(true);

            eventPublisher.publishTransition(
                    previousState
            );

            GameLogger.warning(
                    LOGGER,
                    "No available position for a new coin",
                    exception
            );

            notifyGameCompletion();
        }
    }
}
