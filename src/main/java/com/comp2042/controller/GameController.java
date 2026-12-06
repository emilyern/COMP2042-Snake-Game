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

/**
 * Coordinates the gameplay of an individual Snake game session.
 *
 * <p>Acts as the primary controller within the application's
 * Model-View-Controller architecture. It connects the gameplay
 * models, JavaFX presentation, keyboard input, animation,
 * lifecycle management and persistent gameplay services.</p>
 *
 * <p>Specialised responsibilities are delegated to supporting
 * components:</p>
 *
 * <ul>
 *     <li>{@link InputHandler} routes keyboard commands.</li>
 *     <li>{@link InputState} maintains buffered movement input.</li>
 *     <li>{@link GameLoop} coordinates movement-tick operations.</li>
 *     <li>{@link PlaybackControl} manages lifecycle transitions.</li>
 *     <li>{@link CoinFactory} creates replacement coins.</li>
 *     <li>{@link TimedPowerUpContext} applies timed effects.</li>
 *     <li>{@link PowerUpLifecycle} manages effect countdowns.</li>
 *     <li>{@link GameEventDispatcher} distributes gameplay events.</li>
 * </ul>
 *
 * <p>The controller integrates Adventure progression, leaderboard
 * submission, audio feedback and save/load functionality without
 * implementing their underlying storage or ranking algorithms.</p>
 *
 * <p>Gameplay events support Observer-style communication between
 * the controller and interested presentation components.</p>
 *
 * <p>Each controller manages one gameplay window and its successive
 * gameplay attempts. Session handlers and animation resources are
 * detached when leaving gameplay or closing the associated window.</p>
 *
 * <p>Operations interacting with JavaFX components are intended
 * to be performed on the JavaFX Application Thread.</p>
 *
 * @see Game
 * @see Snake
 * @see GameView
 * @see GameLoop
 * @see PlaybackControl
 * @see MainMenuController
 */
public class GameController {

    /** Logger used for gameplay lifecycle events and failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(GameController.class);

    // =====================================================
    // Gameplay dependencies
    // =====================================================

    /** Snake associated with the current gameplay attempt. */
    private Snake snake;

    /** Coin currently available for collection. */
    private Coin coin;

    /** View responsible for rendering gameplay. */
    private final GameView gameView;

    /** Model containing configuration, scoring and completion rules. */
    private final Game game;

    /** JavaFX stage displaying the gameplay session. */
    private final Stage stage;

    /** Model maintaining occupied obstacle positions. */
    private final Obstacle obstacle;

    /** Random source used for coin and obstacle generation. */
    private final RandomSource randomSource;

    /** Factory responsible for selecting and creating new coins. */
    private final CoinFactory coinFactory;

    // =====================================================
    // Input and gameplay management
    // =====================================================

    /** Current and buffered movement input state. */
    private final InputState inputState =
            new InputState();

    /** Controller coordinating fullscreen requests and layout updates. */
    private final FullscreenControl fullscreenControl;

    /** Handler routing gameplay keyboard commands. */
    private final InputHandler inputHandler;

    /** Coordinator responsible for gameplay-tick execution order. */
    private final GameLoop gameLoop;

    // =====================================================
    // Event management
    // =====================================================

    /** Dispatcher maintaining the session's event subscriptions. */
    private final GameEventDispatcher eventDispatcher =
            new GameEventDispatcher();

    /** Publisher responsible for creating gameplay notifications. */
    private final GameEventPublisher eventPublisher;

    /** Callback returning the player to the main menu. */
    private final Runnable navigateToMenu;

    /** Listener synchronising the view with actual fullscreen changes. */
    private final ChangeListener<Boolean> fullscreenListener;

    /** Whether replacement coin placement has failed. */
    private boolean placementExhausted = false;

    // =====================================================
    // F01 - Pause and resume
    // =====================================================

    /** Shared pause, resume and paused-exit operations. */
    private final PauseActions pauseActions;

    /** Optional service enabling saved-game persistence. */
    private SaveGameService saveGameService;

    /** Unique identifier of the current gameplay attempt. */
    private UUID sessionId = UUID.randomUUID();

    /** Optional graphical pause overlay. */
    private PauseOverlay pauseOverlay;

    /** Registered pause-specific keyboard controls. */
    private PauseKeyboardControl pauseKeyboardControl;

    // =====================================================
    // F07 - Adventure level completion
    // =====================================================

    /** Callback executed following successful Adventure completion. */
    private Runnable adventureCompletionAction = () -> {};

    /** Whether Adventure completion has already been reported. */
    private boolean adventureCompletionNotified = false;

    // =====================================================
    // F04 - End screen management
    // =====================================================

    /** Whether the game-end overlay has already been displayed. */
    private boolean endScreenNotified = false;

    /** Operation dismissing the currently displayed end overlay. */
    private Runnable endOverlayDismissAction = () -> {};

    /** Optional callback returning to Adventure level selection. */
    private Runnable levelSelectionAction;

    // =====================================================
    // F09 - Leaderboard integration
    // =====================================================

    /** Service responsible for leaderboard qualification and storage. */
    private final LeaderboardService leaderboardService;

    /** Captures the immutable result of a completed gameplay attempt. */
    private final LeaderboardSession leaderboardSession;

    /** Whether asynchronous leaderboard result processing is pending. */
    private boolean completionPending;

    // =====================================================
    // F10 - Gameplay sound effects
    // =====================================================

    /** Optional listener coordinating gameplay audio feedback. */
    private AudioEventListener audioEventListener;

    // =====================================================
    // Animation and playback
    // =====================================================

    /**
     * Movement animation using a one-second base keyframe interval.
     *
     * <p>The animation rate determines the configured number
     * of movement ticks per second.</p>
     */
    private final Timeline animation =
            new Timeline(
                    new KeyFrame(
                            Duration.seconds(1),
                            event -> runMovementTick()
                    )
            );

    /** Controller coordinating valid playback lifecycle transitions. */
    private final PlaybackControl playbackControl;

    /** Window handler disposing the gameplay session when hidden. */
    private final EventHandler<WindowEvent> windowHiddenHandler =
            event -> disposeSession();

    // =====================================================
    // F06 - Power-up lifecycle management
    // =====================================================

    /** Context applying active power-up effects to gameplay properties. */
    private final TimedPowerUpContext powerUpContext;

    /** Coordinator advancing effects and Shield recovery time. */
    private final PowerUpLifecycle powerUpLifecycle;

    /**
     * Separate animation updating power-up countdowns every
     * 50 milliseconds independently of the snake's movement rate.
     */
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

    /**
     * Creates a gameplay controller using the default random source.
     *
     * @param snake the initial snake model
     * @param coin the initial collectible coin
     * @param game the game configuration and scoring model
     * @param gameView the gameplay presentation
     * @param obstacle the obstacle model
     * @param stage the gameplay window
     * @param navigateToMenu the operation returning to the main menu
     * @throws NullPointerException if a required argument is null
     */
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

    /**
     * Creates a gameplay controller with an injected random source.
     *
     * <p>Uses the standard file-based leaderboard repository
     * and the system UTC clock.</p>
     *
     * @param snake the initial snake model
     * @param coin the initial collectible coin
     * @param game the gameplay model
     * @param gameView the gameplay presentation
     * @param obstacle the obstacle model
     * @param stage the gameplay window
     * @param randomSource the random source for gameplay generation
     * @param navigateToMenu the operation returning to the main menu
     * @throws NullPointerException if a required argument is null
     */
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

    /**
     * Creates and initialises a gameplay controller with
     * explicitly supplied gameplay and leaderboard dependencies.
     *
     * <p>Configures coin creation, timed power-up effects,
     * playback operations, event publication, movement input
     * and fullscreen handling.</p>
     *
     * <p>Registers presentation observers and stage listeners.
     * Animation playback is configured but does not start
     * until an accepted gameplay start operation occurs.</p>
     *
     * <p>Injecting the random source, leaderboard service
     * and clock supports deterministic and isolated testing.</p>
     *
     * @param snake the initial snake model
     * @param coin the initial collectible coin
     * @param game the gameplay model
     * @param gameView the gameplay presentation
     * @param obstacle the obstacle model
     * @param stage the gameplay window
     * @param randomSource the random source for gameplay generation
     * @param navigateToMenu the operation returning to the main menu
     * @param leaderboardService the leaderboard persistence service
     * @param clock the clock supplying achievement timestamps
     * @throws NullPointerException if a required argument is null
     */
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

        this.snake = Objects.requireNonNull(snake);
        this.coin = Objects.requireNonNull(coin);
        this.game = Objects.requireNonNull(game);
        this.gameView = Objects.requireNonNull(gameView);
        this.obstacle = Objects.requireNonNull(obstacle);
        this.stage = Objects.requireNonNull(stage);
        this.randomSource = Objects.requireNonNull(randomSource);
        this.navigateToMenu = Objects.requireNonNull(navigateToMenu);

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

    /**
     * Returns the leaderboard service associated with this controller.
     *
     * @return the configured leaderboard service
     */
    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }

    /**
     * Returns the leaderboard category associated with gameplay.
     *
     * @return the resolved category, or an empty optional
     *         when no category is available
     */
    public Optional<LeaderboardCategory> getLeaderboardCategory() {
        return leaderboardSession.getCategory();
    }

    /**
     * Returns the captured result of completed gameplay.
     *
     * @return the completed score, or an empty optional
     *         when no result has been captured
     */
    public Optional<CompletedScore> getCompletedScore() {
        return leaderboardSession.getCompletedScore();
    }

    // =====================================================
    // F10 - Gameplay audio integration
    // =====================================================

    /**
     * Installs gameplay audio support and registers audio observers.
     *
     * <p>Initialises the audio listener using the saved high score
     * for the current category. Registers notifications for score
     * changes, gameplay resets and session disposal.</p>
     *
     * <p>Coin collection, Shield protection and gameplay outcomes
     * provide additional audio feedback through direct callbacks.</p>
     *
     * @param audioManager the manager providing audio playback
     * @throws NullPointerException if the audio manager is null
     * @throws IllegalStateException if audio is already installed
     *         or the session has been disposed
     */
    public void installGameplayAudio(AudioManager audioManager) {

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

    /**
     * Loads the saved high score used for audio achievement feedback.
     *
     * <p>Unavailable categories and persistence failures produce
     * an empty result. Storage failures are logged without
     * preventing gameplay from continuing.</p>
     *
     * @return the saved high score, or an empty optional
     *         when unavailable
     */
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

    /**
     * Starts or resumes gameplay animation and effect countdowns.
     *
     * <p>The timing reference is restored before starting
     * the associated JavaFX animations.</p>
     */
    private void resumePlayback() {

        powerUpLifecycle.resume();

        powerUpClock.play();

        animation.play();
    }

    /**
     * Pauses movement animation and effect countdowns.
     *
     * <p>Retains active effects and refreshes their presentation
     * after suspending gameplay timing.</p>
     */
    private void pausePlayback() {

        powerUpLifecycle.pause();

        powerUpClock.pause();

        animation.pause();

        updatePowerUpPresentation();
    }

    /**
     * Stops gameplay animations and clears active power-up state.
     *
     * <p>Unlike pausing, stopping discards remaining effect
     * durations and Shield recovery state.</p>
     */
    private void stopPlayback() {

        animation.stop();

        powerUpClock.stop();

        powerUpLifecycle.stop();

        updatePowerUpPresentation();
    }

    /**
     * Advances active effect countdowns and updates their presentation.
     *
     * <p>Actual elapsed time is calculated by the power-up
     * lifecycle coordinator.</p>
     */
    private void advancePowerUps() {

        powerUpLifecycle.advance();

        updatePowerUpPresentation();
    }

    /**
     * Refreshes the view using an immutable active-effect snapshot.
     */
    private void updatePowerUpPresentation() {

        gameView.updatePowerUps(
                powerUpContext.snapshot()
        );
    }

    // =====================================================
    // Event subscription
    // =====================================================

    /**
     * Registers the gameplay view as a presentation-event observer.
     */
    private void registerPresentationObservers() {

        eventDispatcher.subscribe(
                GameEventType.PRESENTATION_UPDATED,
                gameView::onGameEvent
        );
    }

    /**
     * Registers a listener for the specified gameplay event type.
     *
     * <p>Disposed sessions reject new subscriptions.</p>
     *
     * @param type the event type to observe
     * @param listener the listener receiving notifications
     * @return the subscription result, or false if the session
     *         has been disposed
     */
    public boolean subscribe(
            GameEventType type,
            GameEventListener listener) {

        if (playbackControl.isDisposed()) {
            return false;
        }

        return eventDispatcher.subscribe(type, listener);
    }

    /**
     * Removes a listener from the specified gameplay event type.
     *
     * @param type the event type being observed
     * @param listener the listener to remove
     * @return the result reported by the event dispatcher
     */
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

    /**
     * Enables saved-game persistence for this gameplay controller.
     *
     * <p>Persistence must be installed before creating the
     * pause controls. Explicit installation keeps gameplay
     * that does not require persistence isolated from storage.</p>
     *
     * @param service the saved-game persistence service
     * @throws NullPointerException if the service is null
     * @throws IllegalStateException if pause controls already exist
     *         or the session has been disposed
     */
    public void installSaveGameService(SaveGameService service) {

        if (pauseOverlay != null || playbackControl.isDisposed()) {
            throw new IllegalStateException(
                    "Install save service before pause controls"
            );
        }

        saveGameService = Objects.requireNonNull(service);
    }

    /**
     * Returns the identifier of the current gameplay attempt.
     *
     * <p>Restarting creates a new identifier, while restoration
     * preserves the identifier of the saved gameplay session.</p>
     *
     * @return the current gameplay session identifier
     */
    public UUID getSessionId() {
        return sessionId;
    }

    /**
     * Captures a consistent immutable snapshot of unfinished gameplay.
     *
     * <p>Saving is permitted only while gameplay is paused.
     * The snapshot includes configuration, snake positions,
     * buffered inputs, coin, obstacles, score, objective,
     * effective movement rate and active timed effects.</p>
     *
     * @return the captured gameplay snapshot
     * @throws IllegalStateException if gameplay is not paused
     *         or has already finished
     * @throws IllegalArgumentException if captured values fail
     *         snapshot validation
     */
    public GameSnapshot captureSaveSnapshot() {

        if (!pauseActions.isPaused() || isGameFinished()) {
            throw new IllegalStateException(
                    "Pause unfinished gameplay before saving"
            );
        }

        var config = game.getConfig();

        var configuration = new GameConfigurationSnapshot(
                config.getGameMode(),
                config.getWidth(),
                config.getHeight(),
                config.isPowerUp(),
                config.isBorderWrapping(),
                config.getMovementRate(),
                config.getDifficultyProfile(),
                config.getLevelConfig()
                        .map(level -> level.levelNumber())
                        .orElse(0)
        );

        return new GameSnapshot(
                configuration,
                inputState.snapshot(snake.snapshotBody()),
                new CoinSnapshot(coin.getPos(), coin.getType()),
                obstacle.getObstacles(),
                game.getScorePoints(),
                game.getCollectedCoinCount(),
                game.getSaveCoinTarget(),
                animation.getRate(),
                PowerUpStateRestorer.capture(powerUpContext),
                powerUpLifecycle.remainingRecovery().toNanos()
        );
    }

    /**
     * Restores controller-specific state for a saved gameplay session.
     *
     * <p>The reconstructed scene, gameplay models and observers
     * must already have been created by the caller.</p>
     *
     * <p>Restores movement input, active effects, recovery time
     * and session identity. Updates audio achievement state
     * when audio is installed.</p>
     *
     * <p>The session transitions directly to paused gameplay.
     * Rendering and pause presentation are then refreshed
     * without starting movement animation.</p>
     *
     * @param saved the saved gameplay session
     * @throws NullPointerException if the saved session is null
     * @throws IllegalStateException if the controller is not
     *         ready to restore unfinished gameplay
     * @throws IllegalArgumentException if restored movement or
     *         power-up state fails validation
     */
    public void restorePausedSession(SavedGame saved) {

        Objects.requireNonNull(saved);

        if (playbackControl.getState() != GameState.READY
                || isGameFinished()) {

            throw new IllegalStateException(
                    "Only an unfinished new session can be restored"
            );
        }

        var snapshot = saved.snapshot();

        inputState.restore(snapshot.snake());

        powerUpLifecycle.restorePaused(snapshot);

        sessionId = saved.sessionId();

        if (audioEventListener != null)
            audioEventListener.restoreScoreBaseline(game.getScorePoints());

        playbackControl.restorePaused();

        gameView.restoreTurns(snake);

        gameView.render(coin, snake, obstacle);

        gameView.updateScoreLabel();

        updateGamePresentation();

        updatePauseOverlay();
    }

    /**
     * Installs the pause overlay and pause-specific keyboard controls.
     *
     * <p>The overlay provides resume and main-menu operations.
     * A save button is included only when a save service
     * has been installed.</p>
     *
     * <p>Registers observers that synchronise overlay visibility
     * with gameplay state, and loads the pause stylesheet.</p>
     *
     * @param scene the gameplay scene receiving the pause controls
     * @throws NullPointerException if the scene is null
     * @throws IllegalStateException if the session is disposed
     *         or pause controls are already installed
     */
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
                        saveGameService == null ? null :
                                PauseSaveButton.create(
                                        stage,
                                        new SaveGameController(
                                                saveGameService,
                                                () -> pauseActions.isPaused()
                                                        && !isGameFinished(),
                                                this::captureSaveSnapshot,
                                                this::getSessionId
                                        )
                                )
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

        for (GameEventType type : GameEventType.values()) {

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

    /**
     * Synchronises pause overlay visibility with gameplay state.
     *
     * <p>Does nothing when no pause overlay is installed.
     * Redundant visibility changes are avoided.</p>
     */
    private void updatePauseOverlay() {

        if (pauseOverlay == null) {
            return;
        }

        boolean paused = pauseActions.isPaused();

        if (pauseOverlay.isVisible() != paused) {
            pauseOverlay.setPaused(paused);
        }
    }

    /**
     * Removes the installed pause controls and overlay.
     *
     * <p>Keyboard event filters and focus listeners are
     * released through the pause keyboard controller.</p>
     */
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

    /**
     * Configures the operation executed following Adventure victory.
     *
     * <p>The caller may use this callback to record progression,
     * unlock subsequent levels and present the Adventure
     * completion dialog.</p>
     *
     * @param adventureCompletionAction the completion callback
     * @throws NullPointerException if the callback is null
     */
    public void setAdventureCompletionAction(
            Runnable adventureCompletionAction) {

        this.adventureCompletionAction =
                Objects.requireNonNull(
                        adventureCompletionAction,
                        "Adventure completion action must not be null"
                );
    }

    /**
     * Determines whether the current attempt represents
     * an already reported Adventure victory.
     *
     * <p>A valid victory requires Adventure Mode with a level
     * configuration, finished lifecycle state and a completed
     * objective without fatal collision or placement exhaustion.</p>
     *
     * @return {@code true} if all Adventure victory conditions
     *         are satisfied and completion has been reported
     */
    public boolean isCurrentAdventureVictory() {

        return game.getGameMode() == GameMode.ADVENTURE
                && game.getConfig().getLevelConfig().isPresent()
                && adventureCompletionNotified
                && playbackControl.getState() == GameState.FINISHED
                && game.gameWon()
                && !snake.getDead()
                && !placementExhausted;
    }

    /**
     * Reports successful Adventure level completion once.
     *
     * <p>Rejects non-Adventure sessions, games without a level
     * configuration, unfinished sessions and unsuccessful
     * outcomes.</p>
     *
     * <p>The notification flag is assigned before invoking
     * the completion callback to prevent repeated notification.</p>
     */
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

    /**
     * Configures navigation to Adventure level selection.
     *
     * @param levelSelectionAction the level-selection callback
     * @throws NullPointerException if the callback is null
     */
    public void setLevelSelectionAction(
            Runnable levelSelectionAction) {

        this.levelSelectionAction =
                Objects.requireNonNull(
                        levelSelectionAction,
                        "Level selection action must not be null"
                );
    }

    /**
     * Resolves and processes the final gameplay outcome.
     *
     * <p>Repeated completion processing is prevented while an
     * end screen has already been presented, Adventure completion
     * has been reported or leaderboard processing is pending.</p>
     *
     * <p>The outcome is resolved using the current gameplay
     * model, lifecycle state, collision state and placement
     * exhaustion flag.</p>
     *
     * <p>When an outcome exists, the controller provides audio
     * feedback, captures the completed score and claims persistent
     * session completion if saved-game support is installed.</p>
     *
     * <p>Eligible leaderboard results are processed through
     * {@link Platform#runLater(Runnable)}. Results that do not
     * qualify proceed directly to outcome presentation.</p>
     *
     * <p>Persistence failures are logged. Failure to claim
     * completed-session protection prevents leaderboard submission
     * but does not prevent gameplay outcome presentation.</p>
     */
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

                audioEventListener.onGameFinished(victory);
            }

            Optional<CompletedScore> completed =
                    leaderboardSession.finish();

            if (saveGameService != null) {

                try {

                    if (!saveGameService.completeSession(
                            game.getGameMode(),
                            sessionId)) {

                        presentGameOutcome(outcome);

                        return;
                    }

                } catch (IOException | SecurityException exception) {

                    GameLogger.warning(
                            LOGGER,
                            "Unable to protect completed session; score not submitted",
                            exception
                    );

                    presentGameOutcome(outcome);

                    return;
                }
            }

            if (completed.isEmpty()
                    || completed.orElseThrow().score() == 0) {

                presentGameOutcome(outcome);

                return;
            }

            CompletedScore result = completed.orElseThrow();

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

    /**
     * Checks whether a queued leaderboard result remains current.
     *
     * <p>The session must still be finished, undisposed and
     * awaiting completion processing. The captured result must
     * be the same object as the session's current completed result.</p>
     *
     * <p>This prevents deferred JavaFX operations from processing
     * stale results belonging to an earlier gameplay attempt.</p>
     *
     * @param result the completed result awaiting processing
     * @return {@code true} if the result remains current
     */
    private boolean isPendingResult(CompletedScore result) {

        return completionPending
                && !playbackControl.isDisposed()
                && playbackControl.getState() == GameState.FINISHED
                && leaderboardSession
                .getCompletedScore()
                .orElse(null) == result;
    }

    /**
     * Processes an eligible leaderboard result and presents
     * the final gameplay outcome.
     *
     * <p>Revalidates the pending result before creating a
     * leaderboard submission coordinator. Qualification is
     * checked again before displaying the player-name dialog.</p>
     *
     * <p>Storage failures are logged and may produce a warning
     * dialog if the original result remains pending and
     * the gameplay stage is still visible.</p>
     *
     * <p>The final outcome is presented after submission processing,
     * provided the result still belongs to the current session.</p>
     *
     * @param outcome the resolved gameplay outcome
     * @param result the captured completed score
     */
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

    /**
     * Displays a warning when leaderboard storage is unavailable.
     *
     * <p>The warning informs the player that the gameplay
     * result remains valid despite the storage failure.</p>
     */
    private void showLeaderboardUnavailable() {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.initOwner(stage);

        alert.setTitle("Leaderboard unavailable");

        alert.setHeaderText(
                "Unable to read saved leaderboard scores"
        );

        alert.setContentText(
                "Your game result is still valid. "
                        + "Continue to the game end screen."
        );

        alert.showAndWait();
    }

    /**
     * Presents the appropriate interface for a resolved outcome.
     *
     * <p>Adventure victories are delegated to the configured
     * Adventure completion operation. Other outcomes use
     * the standard game-end overlay.</p>
     *
     * <p>The end overlay receives callbacks for restarting,
     * returning to level selection when available, and
     * returning to the main menu.</p>
     *
     * @param outcome the final gameplay outcome
     */
    private void presentGameOutcome(GameOutcome outcome) {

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

    /**
     * Creates the user-facing description of the current game mode.
     *
     * <p>Adventure descriptions include the level number and
     * name when available. Endless descriptions include the
     * selected difficulty.</p>
     *
     * @return the formatted gameplay mode description
     */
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

    /**
     * Dismisses the currently registered game-end overlay.
     *
     * <p>Replaces the dismissal operation with a no-operation
     * callback after execution.</p>
     */
    private void dismissEndOverlay() {

        endOverlayDismissAction.run();

        endOverlayDismissAction = () -> {};
    }

    /**
     * Disposes gameplay before returning to Adventure level selection.
     *
     * <p>Navigation is ignored if no level-selection callback
     * exists or the session is already disposed.</p>
     *
     * <p>Stops playback, detaches session handlers and clears
     * gameplay event subscriptions before executing navigation.</p>
     *
     * @throws RuntimeException if the navigation callback fails
     */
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

    /**
     * Executes a movement tick when gameplay is running.
     *
     * <p>Power-up countdowns are advanced before movement
     * is attempted. Movement is temporarily suspended while
     * Shield recovery time remains.</p>
     *
     * <p>The actual gameplay operation sequence is delegated
     * to {@link GameLoop#tick()}.</p>
     */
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

    /**
     * Attempts to move the snake using the next buffered direction.
     *
     * <p>F13 - Turn rendering is recorded only when a pending
     * direction differs from the previous direction and the
     * proposed movement passes collision validation.</p>
     *
     * <p>F06 - Collision protection is supplied to the snake
     * through the timed power-up context. When Shield absorbs
     * a collision, pending movement inputs are discarded and
     * the recovery countdown begins.</p>
     *
     * <p>Shield consumption also refreshes power-up presentation
     * and provides audio feedback when audio is installed.</p>
     *
     * @return {@code true} if movement collects the current coin;
     *         otherwise {@code false}
     */
    private boolean moveSnake() {

        Direction direction = inputState.getDirection();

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

    /**
     * Records coin collection and publishes scoring notifications.
     *
     * <p>Increments the collected coin count separately from
     * score points, which are awarded by {@link #powerCoin()}.</p>
     *
     * <p>Publishes the collected coin type, plays optional
     * collection audio and then publishes the score-change event.</p>
     */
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

    /**
     * Delegates movement-tick completion to the gameplay loop.
     *
     * <p>Retains the package-private entry point used for
     * coordinating and testing input completion, rendering
     * and display-update ordering.</p>
     *
     * @param wonAfterCollection whether collection caused victory
     * @param clearInput the operation completing movement input
     * @param shouldDraw the condition controlling ordinary rendering
     * @param drawBoard the board-rendering operation
     * @param updateDisplay the presentation-update operation
     */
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

    /**
     * Checks gameplay termination and coordinates completion processing.
     *
     * <p>Delegates lifecycle termination to the playback controller,
     * then publishes any resulting lifecycle transition.</p>
     *
     * <p>When gameplay is terminated, outcome processing is requested.</p>
     *
     * @return {@code true} if gameplay is finished or disposed
     */
    private boolean checkGameTermination() {

        GameState previousState =
                playbackControl.getState();

        boolean finished =
                playbackControl.checkFinished(
                        isGameFinished()
                );

        eventPublisher.publishTransition(previousState);

        if (finished) {
            notifyGameCompletion();
        }

        return finished;
    }

    /**
     * Completes movement input, rendering and lifecycle checks
     * following a gameplay tick.
     *
     * <p>Delegates update ordering to the gameplay loop and
     * playback controller. Presentation is updated before
     * the final completion condition is evaluated.</p>
     *
     * <p>Publishes lifecycle changes and requests outcome
     * processing after completing the tick.</p>
     *
     * @param wonAfterCollection whether the current collection
     *                           satisfied the completion condition
     */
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

        eventPublisher.publishTransition(previousState);

        notifyGameCompletion();
    }

    /**
     * Publishes a presentation-update event and refreshes
     * active power-up information.
     */
    private void updateGamePresentation() {

        eventPublisher.publish(
                GameEventType.PRESENTATION_UPDATED
        );

        updatePowerUpPresentation();
    }

    /**
     * Determines whether gameplay should no longer continue.
     *
     * <p>Gameplay terminates following a fatal collision,
     * successful completion, replacement coin placement
     * exhaustion or disposal of the session.</p>
     *
     * @return {@code true} if any termination condition is satisfied
     */
    private boolean isGameFinished() {

        return snake.getDead()
                || game.gameWon()
                || placementExhausted
                || playbackControl.isDisposed();
    }

    // =====================================================
    // Input handling
    // =====================================================

    /**
     * Processes a gameplay keyboard event.
     *
     * <p>Ordinary gameplay input is consumed and ignored
     * while leaderboard result processing is pending or
     * a finished game's end overlay is displayed.</p>
     *
     * <p>The P key is handled separately to avoid processing
     * the same pause operation through both the pause-specific
     * event filter and the ordinary keyboard handler.</p>
     *
     * <p>Other commands are delegated to {@link InputHandler}.
     * Any resulting lifecycle transition is published through
     * the gameplay event publisher.</p>
     *
     * @param event the JavaFX keyboard event
     */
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

        eventPublisher.publishTransition(previousState);
    }

    // =====================================================
    // Navigation and session disposal
    // =====================================================

    /**
     * Disposes gameplay resources before returning to the main menu.
     *
     * <p>Stops playback, detaches registered session handlers,
     * publishes the disposal event and clears event subscriptions
     * before executing the configured navigation operation.</p>
     *
     * <p>Navigation failures are logged and propagated
     * to the caller.</p>
     *
     * @throws RuntimeException if the navigation callback fails
     */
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

    /**
     * Disposes the gameplay session when its window is hidden.
     *
     * <p>A successful disposal transition publishes the
     * disposal event and clears subscriptions.</p>
     *
     * <p>Session handlers are detached in a finally block
     * so cleanup is attempted even when disposal notification
     * fails.</p>
     */
    private void disposeSession() {

        try {

            if (playbackControl.dispose()) {

                publishDisposalAndClear();
            }

        } finally {

            detachSessionHandlers();
        }
    }

    /**
     * Publishes the gameplay disposal event and clears subscriptions.
     *
     * <p>Observers receive the disposal notification before
     * being removed. The audio listener reference is released
     * after notification.</p>
     *
     * <p>Subscription cleanup occurs even when event publication
     * throws an exception.</p>
     */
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

    /**
     * Detaches gameplay-specific animation, overlay and input resources.
     *
     * <p>Cancels pending leaderboard processing, stops playback,
     * dismisses the end overlay and removes pause controls.</p>
     *
     * <p>Removes the fullscreen listener, window-hidden handler
     * and the scene's ordinary keyboard press handler to prevent
     * obsolete gameplay components from receiving later events.</p>
     *
     * <p>This method does not perform menu navigation itself.</p>
     */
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

        Scene scene = stage.getScene();

        if (scene != null) {

            scene.setOnKeyPressed(null);
        }
    }

    // =====================================================
    // Gameplay restart
    // =====================================================

    /**
     * Restarts gameplay using the current game configuration.
     *
     * <p>Disposed sessions and sessions awaiting leaderboard
     * completion processing reject restart requests.</p>
     *
     * <p>Resets the animation position, playback lifecycle,
     * completion flags, captured leaderboard result and
     * score. A new session identifier is created for
     * the new gameplay attempt.</p>
     *
     * <p>Reinitialises obstacles and constructs a new snake
     * and normal coin. Existing game dimensions, mode,
     * difficulty and Adventure level configuration are retained.</p>
     *
     * <p>Active effects, pending movement directions and
     * recorded rendering turns are cleared. The gameplay
     * view is refreshed and reset notifications are published.</p>
     *
     * <p>The restarted game remains ready until gameplay
     * is started through movement input.</p>
     */
    public void reset() {

        if (playbackControl.isDisposed()
                || completionPending) {

            return;
        }

        dismissEndOverlay();

        endScreenNotified = false;

        completionPending = false;

        int previousScore = game.getScorePoints();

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

    /**
     * Applies the collected coin's effect and awards score points.
     *
     * <p>Advances existing effect countdowns before activating
     * the newly collected effect, ensuring earlier elapsed time
     * is processed before the new effect begins.</p>
     *
     * <p>Effect behaviour is delegated to the coin and its
     * configured power-up strategy. Score points are obtained
     * from the collected coin's metadata.</p>
     *
     * <p>The active power-up presentation is refreshed after
     * effect application.</p>
     */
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

    /**
     * Requests additional obstacles for the Silver Coin effect.
     *
     * <p>The requested obstacle count is randomly selected
     * using a range derived from the total board area,
     * with a minimum requested count of three.</p>
     *
     * <p>Actual placement is delegated to the obstacle model,
     * which manages available positions and placement limits.</p>
     *
     * <p>The maximum collectible coin capacity is recalculated
     * using the resulting total obstacle count.</p>
     */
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

    /**
     * Generates a replacement collectible coin.
     *
     * <p>Coin selection and placement are delegated to
     * {@link CoinFactory}, using the current board dimensions,
     * snake, obstacles and power-up configuration.</p>
     *
     * <p>If no valid position is available, placement exhaustion
     * is recorded and gameplay is marked finished. The resulting
     * lifecycle transition and completion outcome are processed
     * without repeatedly attempting coin placement.</p>
     */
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