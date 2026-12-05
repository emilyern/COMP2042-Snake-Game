
package com.comp2042.controller;

import com.comp2042.audio.AudioEventListener;
import com.comp2042.audio.AudioManager;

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

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinFactory;
import com.comp2042.model.powerup.TimedPowerUpContext;

import com.comp2042.persistence.FileLeaderboardRepository;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import com.comp2042.view.GameEndOverlay;
import com.comp2042.view.GameView;
import com.comp2042.view.HighScoreDialog;
import com.comp2042.view.PauseOverlay;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

import com.comp2042.model.save.CoinSnapshot;
import com.comp2042.model.save.GameConfigurationSnapshot;
import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SaveGameService;
import com.comp2042.model.powerup.PowerUpStateRestorer;
import com.comp2042.view.PauseSaveButton;
import java.util.UUID;

import java.io.IOException;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BooleanSupplier;
import java.util.logging.Logger;

public class GameController {

    private static final Logger LOGGER =
            GameLogger.getLogger(GameController.class);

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

    private SaveGameService saveGameService;
    private UUID sessionId = UUID.randomUUID();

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
    // F09 - Leaderboard integration
    // =====================================================

    private final LeaderboardService leaderboardService;

    private final LeaderboardSession leaderboardSession;

    private boolean completionPending;

    // =====================================================
    // F10 - Gameplay sound effects
    // =====================================================

    private AudioEventListener audioEventListener;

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
    // F06 - Power-up lifecycle management
    // =====================================================

    private final TimedPowerUpContext powerUpContext;

    private final PowerUpLifecycle powerUpLifecycle;

    private final Timeline powerUpClock =
            new Timeline(
                    new KeyFrame(
                            Duration.millis(50),
                            event -> advancePowerUps()
                    )
            );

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

        this(
                snake,
                coin,
                game,
                gameView,
                obstacle,
                stage,
                randomSource,
                navigateToMenu,
                new LeaderboardService(
                        new FileLeaderboardRepository()
                ),
                Clock.systemUTC()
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
            Runnable navigateToMenu,
            LeaderboardService leaderboardService,
            Clock clock) {

        this.snake =
                Objects.requireNonNull(snake);

        this.coin =
                Objects.requireNonNull(coin);

        this.game =
                Objects.requireNonNull(game);

        this.gameView =
                Objects.requireNonNull(gameView);

        this.obstacle =
                Objects.requireNonNull(obstacle);

        this.stage =
                Objects.requireNonNull(stage);

        this.randomSource =
                Objects.requireNonNull(randomSource);

        this.navigateToMenu =
                Objects.requireNonNull(navigateToMenu);

        this.coinFactory =
                new CoinFactory(randomSource);

        // F09 - Initialise leaderboard support.

        this.leaderboardService =
                Objects.requireNonNull(leaderboardService);

        this.leaderboardSession =
                new LeaderboardSession(game, clock);

        // F06 - Initialise timed power-up effects.

        powerUpContext =
                new TimedPowerUpContext(
                        game::getSpeed,
                        game::isNoBorder,
                        animation::setRate,
                        enabled -> this.snake.ignoreBorders(enabled),
                        this::generatePowerUpObstacles
                );

        powerUpLifecycle =
                new PowerUpLifecycle(
                        powerUpContext,
                        System::nanoTime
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

        eventPublisher =
                new GameEventPublisher(
                        eventDispatcher,
                        game::getScorePoints,
                        playbackControl::getState,
                        game::gameWon,
                        () -> this.snake.getDead()
                );

        pauseActions =
                new PauseActions(
                        playbackControl,
                        this::isGameFinished,
                        eventPublisher::publishTransition,
                        this::returnToMenu
                );

        registerPresentationObservers();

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

        animation.setRate(game.getSpeed());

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
    // F09 - Leaderboard access
    // =====================================================

    public LeaderboardService getLeaderboardService() {

        return leaderboardService;
    }

    public Optional<LeaderboardCategory>
    getLeaderboardCategory() {

        return leaderboardSession.getCategory();
    }

    public Optional<CompletedScore>
    getCompletedScore() {

        return leaderboardSession.getCompletedScore();
    }

    // =====================================================
    // F10 - Gameplay audio integration
    // =====================================================

    public void installGameplayAudio(
            AudioManager audioManager) {

        Objects.requireNonNull(audioManager);

        if (playbackControl.isDisposed()) {

            throw new IllegalStateException(
                    "Cannot install audio on a disposed session"
            );
        }

        if (audioEventListener != null) {

            throw new IllegalStateException(
                    "Gameplay audio is already installed"
            );
        }

        audioEventListener =
                new AudioEventListener(
                        audioManager,
                        loadSavedHighScore()
                );

        // Subscribe to existing gameplay events.
        // No changes to scoring or session state are required.

        subscribe(
                GameEventType.SCORE_CHANGED,
                event -> audioEventListener.onScoreChanged(
                        game.getScorePoints()
                )
        );

        subscribe(
                GameEventType.GAME_RESET,
                event -> audioEventListener.onGameReset(
                        loadSavedHighScore()
                )
        );

        subscribe(
                GameEventType.GAME_DISPOSED,
                event -> audioEventListener.onGameDisposed()
        );
    }

    private OptionalInt loadSavedHighScore() {

        Optional<LeaderboardCategory> category =
                leaderboardSession.getCategory();

        if (category.isEmpty()) {

            return OptionalInt.empty();
        }

        try {

            return OptionalInt.of(
                    leaderboardService.getHighScore(
                            category.orElseThrow()
                    )
            );

        } catch (IOException | SecurityException exception) {

            GameLogger.warning(
                    LOGGER,
                    "Unable to load audio high score reference",
                    exception
            );

            return OptionalInt.empty();
        }
    }

    // =====================================================
    // F06 - Coordinated playback lifecycle
    // =====================================================

    private void resumePlayback() {

        powerUpLifecycle.resume();

        powerUpClock.play();

        animation.play();
    }

    private void pausePlayback() {

        powerUpLifecycle.pause();

        powerUpClock.pause();

        animation.pause();

        updatePowerUpPresentation();
    }

    private void stopPlayback() {

        animation.stop();

        powerUpClock.stop();

        powerUpLifecycle.stop();

        updatePowerUpPresentation();
    }

    private void advancePowerUps() {

        powerUpLifecycle.advance();

        updatePowerUpPresentation();
    }

    private void updatePowerUpPresentation() {

        gameView.updatePowerUps(
                powerUpContext.snapshot()
        );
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

        return eventDispatcher.subscribe(type, listener);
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

    /** Enable persistence explicitly; existing non-persistence tests stay isolated. */
    public void installSaveGameService(SaveGameService service) {
        if (pauseOverlay != null || playbackControl.isDisposed()) {
            throw new IllegalStateException("Install save service before pause controls");
        }
        saveGameService = Objects.requireNonNull(service);
    }

    public UUID getSessionId() { return sessionId; }

    /** Capture a consistent immutable snapshot while the game is paused. */
    public GameSnapshot captureSaveSnapshot() {
        if (!pauseActions.isPaused() || isGameFinished()) {
            throw new IllegalStateException("Pause unfinished gameplay before saving");
        }
        var config = game.getConfig();
        var configuration = new GameConfigurationSnapshot(config.getGameMode(),
                config.getWidth(), config.getHeight(), config.isPowerUp(),
                config.isBorderWrapping(), config.getMovementRate(),
                config.getDifficultyProfile(),
                config.getLevelConfig().map(level -> level.levelNumber()).orElse(0));
        return new GameSnapshot(configuration, inputState.snapshot(snake.snapshotBody()),
                new CoinSnapshot(coin.getPos(), coin.getType()), obstacle.getObstacles(),
                game.getScorePoints(), game.getCollectedCoinCount(), game.getSaveCoinTarget(),
                animation.getRate(), PowerUpStateRestorer.capture(powerUpContext),
                powerUpLifecycle.remainingRecovery().toNanos());
    }

    /** Called after the restored scene and its observers have been constructed. */
    public void restorePausedSession(SavedGame saved) {
        Objects.requireNonNull(saved);
        if (playbackControl.getState() != GameState.READY || isGameFinished()) {
            throw new IllegalStateException("Only an unfinished new session can be restored");
        }
        var snapshot = saved.snapshot();
        inputState.restore(snapshot.snake());
        powerUpLifecycle.restorePaused(snapshot);
        sessionId = saved.sessionId();
        if (audioEventListener != null) audioEventListener.restoreScoreBaseline(game.getScorePoints());
        playbackControl.restorePaused();
        gameView.restoreTurns(snake);
        gameView.render(coin, snake, obstacle);
        gameView.updateScoreLabel();
        updateGamePresentation();
        updatePauseOverlay();
    }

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
                        pauseActions::exitToMenu,
                        saveGameService == null ? null : PauseSaveButton.create(stage,
                                new SaveGameController(saveGameService,
                                        () -> pauseActions.isPaused() && !isGameFinished(),
                                        this::captureSaveSnapshot, this::getSessionId))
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

        updatePowerUpPresentation();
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
                && game.getConfig().getLevelConfig().isPresent()
                && adventureCompletionNotified
                && playbackControl.getState() == GameState.FINISHED
                && game.gameWon()
                && !snake.getDead()
                && !placementExhausted;
    }

    private void notifyAdventureCompletion() {

        if (game.getGameMode() != GameMode.ADVENTURE) {
            return;
        }

        if (game.getConfig().getLevelConfig().isEmpty()) {
            return;
        }

        if (adventureCompletionNotified) {
            return;
        }

        if (playbackControl.getState() != GameState.FINISHED) {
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
                || adventureCompletionNotified
                || completionPending) {

            return;
        }

        GameOutcome.resolve(
                game,
                playbackControl.getState(),
                snake.getDead(),
                placementExhausted
        ).ifPresent(outcome -> {

            // F10 - Play the outcome sound once,
            // before the leaderboard dialog appears.

            if (audioEventListener != null) {

                boolean victory =
                        game.gameWon()
                                && !snake.getDead()
                                && !placementExhausted;

                audioEventListener.onGameFinished(
                        victory
                );
            }

            Optional<CompletedScore> completed =
                    leaderboardSession.finish();

            if (saveGameService != null) {
                try {
                    if (!saveGameService.completeSession(game.getGameMode(), sessionId)) {
                        presentGameOutcome(outcome);
                        return;
                    }
                } catch (IOException | SecurityException exception) {
                    GameLogger.warning(LOGGER, "Unable to protect completed session; score not submitted", exception);
                    presentGameOutcome(outcome);
                    return;
                }
            }

            if (completed.isEmpty()
                    || completed.orElseThrow().score() == 0) {

                presentGameOutcome(outcome);

                return;
            }

            CompletedScore result =
                    completed.orElseThrow();

            try {

                if (!leaderboardService.qualifies(result)) {

                    presentGameOutcome(outcome);

                    return;
                }

            } catch (IOException | SecurityException exception) {

                GameLogger.warning(
                        LOGGER,
                        "Unable to access leaderboard",
                        exception
                );

                presentGameOutcome(outcome);

                return;
            }

            completionPending = true;

            Platform.runLater(
                    () -> processLeaderboardResult(
                            outcome,
                            result
                    )
            );
        });
    }

    // =====================================================
    // F09 - Qualified leaderboard submission
    // =====================================================

    private boolean isPendingResult(
            CompletedScore result) {

        return completionPending
                && !playbackControl.isDisposed()
                && playbackControl.getState() == GameState.FINISHED
                && leaderboardSession
                .getCompletedScore()
                .orElse(null) == result;
    }

    private void processLeaderboardResult(
            GameOutcome outcome,
            CompletedScore result) {

        if (!isPendingResult(result)) {
            return;
        }

        LeaderboardSubmission submission =
                new LeaderboardSubmission(
                        result,
                        leaderboardService
                );

        try {

            if (submission.qualifies()) {

                HighScoreDialog.show(
                        stage,
                        submission
                );

                if (submission.isSubmitted()) {

                    GameLogger.info(
                            LOGGER,
                            "Leaderboard score saved: "
                                    + result.score()
                    );
                }
            }

        } catch (IOException | SecurityException exception) {

            GameLogger.warning(
                    LOGGER,
                    "Unable to access leaderboard",
                    exception
            );

            if (isPendingResult(result)
                    && stage.isShowing()) {

                showLeaderboardUnavailable();
            }

        } finally {

            if (isPendingResult(result)) {

                completionPending = false;

                presentGameOutcome(outcome);
            }
        }
    }

    private void showLeaderboardUnavailable() {

        Alert alert =
                new Alert(Alert.AlertType.WARNING);

        alert.initOwner(stage);

        alert.setTitle(
                "Leaderboard unavailable"
        );

        alert.setHeaderText(
                "Unable to read saved leaderboard scores"
        );

        alert.setContentText(
                "Your game result is still valid. "
                        + "Continue to the game end screen."
        );

        alert.showAndWait();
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

        if (game.getGameMode() == GameMode.ADVENTURE) {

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

        endOverlayDismissAction = () -> {};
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

        if (playbackControl.getState() != GameState.RUNNING) {
            return;
        }

        advancePowerUps();

        if (powerUpLifecycle.isRecovering()) {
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

        if (inputState.isKeyPressed()
                && previousDirection != direction
                && snake.canMove(
                direction,
                coin.getPos()
        )) {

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

        if (shieldWasActive
                && !powerUpContext.isShieldActive()
                && !snake.getDead()) {

            inputState.rejectPendingDirection();

            powerUpLifecycle.beginShieldRecovery();

            updatePowerUpPresentation();

            // F10 - Shield protection feedback.

            if (audioEventListener != null) {

                audioEventListener.onShieldHit();
            }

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

        // F10 - Play the collected coin's sound
        // before generating the replacement coin.

        if (audioEventListener != null) {

            audioEventListener.onCoinCollected(
                    coin.getType()
            );
        }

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

        updatePowerUpPresentation();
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

        if (completionPending) {

            event.consume();

            return;
        }

        if (endScreenNotified
                && playbackControl.getState() == GameState.FINISHED) {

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

            audioEventListener = null;

            GameLogger.info(
                    LOGGER,
                    "Game session disposed"
            );
        }
    }

    private void detachSessionHandlers() {

        completionPending = false;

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

        if (playbackControl.isDisposed()
                || completionPending) {

            return;
        }

        dismissEndOverlay();

        endScreenNotified = false;

        completionPending = false;

        int previousScore =
                game.getScorePoints();

        animation.jumpTo(Duration.ZERO);

        playbackControl.reset();

        stopPlayback();

        placementExhausted = false;

        adventureCompletionNotified = false;

        leaderboardSession.reset();
        sessionId = UUID.randomUUID();

        game.resetScore();

        AdventureBoardSetup.initialise(
                game,
                obstacle
        );

        snake =
                new Snake(
                        game.getWidth(),
                        game.getHeight(),
                        game.isNoBorder(),
                        obstacle
                );

        coin =
                new Coin(
                        game.getWidth(),
                        game.getHeight(),
                        snake,
                        obstacle,
                        randomSource
                );

        powerUpContext.clear();

        updatePowerUpPresentation();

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

        // F10 - The reset observer also clears
        // audio achievement state and reloads the record.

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

        updatePowerUpPresentation();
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

            coin =
                    coinFactory.createCoin(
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
