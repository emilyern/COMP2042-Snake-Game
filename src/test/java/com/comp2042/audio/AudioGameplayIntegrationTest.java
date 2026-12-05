
package com.comp2042.audio;

import com.comp2042.controller.GameController;

import com.comp2042.event.GameEventType;

import com.comp2042.model.AdventureBoardSetup;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardEntry;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.powerup.Coin;

import com.comp2042.persistence.FileAudioSettingsRepository;
import com.comp2042.persistence.LeaderboardRepository;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.FxTestSupport;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;

import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import java.time.Clock;
import java.time.Instant;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

class AudioGameplayIntegrationTest {

    private static final long TIMEOUT_SECONDS = 10;

    @TempDir
    Path tempDirectory;

    private TestContext context;

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    @AfterEach
    void tearDown() throws Exception {

        if (context == null) {

            return;
        }

        FxTestSupport.runAndWait(() -> {

            try {

                context.stage.close();

            } finally {

                context.audio.close();
            }
        });
    }

    // =====================================================
    // Real gameplay integration fixture
    // =====================================================

    private static final class TestContext {

        private final Game game;

        private final Stage stage;

        private final Scene scene;

        private final GameController controller;

        private final FakeAudioService service;

        private final ApplicationAudio audio;

        private final AtomicInteger victoryCount =
                new AtomicInteger();

        private TestContext(
                GameConfig config,
                Path settingsPath) {

            service = new FakeAudioService();

            audio = new ApplicationAudio(
                    service,
                    new FileAudioSettingsRepository(
                            settingsPath
                    )
            );

            game = new Game(config);

            RandomSource randomSource =
                    new DefaultRandomSource();

            Obstacle obstacle = new Obstacle(
                    game.getWidth(),
                    game.getHeight(),
                    randomSource
            );

            AdventureBoardSetup.initialise(
                    game,
                    obstacle
            );

            Snake snake = new Snake(
                    game.getWidth(),
                    game.getHeight(),
                    game.isNoBorder(),
                    obstacle
            );

            Coin coin = new Coin(
                    game.getWidth(),
                    game.getHeight(),
                    snake,
                    obstacle,
                    randomSource
            );

            GameView gameView = new GameView(game);

            stage = new Stage();

            // Isolate leaderboard records and prevent
            // qualifying-score dialogs from blocking
            // the audio integration tests.

            Leaderboard leaderboard =
                    new Leaderboard();

            LeaderboardRepository leaderboardRepository =
                    new LeaderboardRepository() {

                        @Override
                        public Leaderboard load() {

                            return leaderboard;
                        }

                        @Override
                        public void save(
                                Leaderboard updated) {

                            throw new AssertionError(
                                    "Unexpected leaderboard write"
                            );
                        }
                    };

            LeaderboardService leaderboardService =
                    new LeaderboardService(
                            leaderboardRepository
                    );

            controller = new GameController(
                    snake,
                    coin,
                    game,
                    gameView,
                    obstacle,
                    stage,
                    randomSource,
                    () -> {

                        stage.close();

                        audio.showMenu();
                    },
                    leaderboardService,
                    Clock.systemUTC()
            );

            controller.getLeaderboardCategory()
                    .ifPresent(category -> {

                        for (int index = 0;
                             index < Leaderboard.MAX_ENTRIES;
                             index++) {

                            leaderboard.recordScore(
                                    category,
                                    new LeaderboardEntry(
                                            "Test Player " + index,
                                            Integer.MAX_VALUE,
                                            Integer.MAX_VALUE,
                                            Instant.EPOCH.plusSeconds(index)
                                    )
                            );
                        }
                    });

            scene = gameView.createScene(
                    snake,
                    coin
            );

            scene.setOnKeyPressed(
                    controller::handle
            );

            controller.installPauseControls(scene);

            controller.installGameplayAudio(
                    audio.getManager()
            );

            // Use the same lifecycle subscriptions
            // as MainMenuController.

            GameEventType[] musicEvents = {

                    GameEventType.GAME_STARTED,

                    GameEventType.GAME_PAUSED,

                    GameEventType.GAME_RESUMED,

                    GameEventType.GAME_RESET,

                    GameEventType.GAME_OVER,

                    GameEventType.GAME_WON,

                    GameEventType.GAME_DISPOSED
            };

            for (GameEventType type : musicEvents) {

                controller.subscribe(
                        type,
                        event -> audio.onGameplayEvent(
                                event.type()
                        )
                );
            }

            controller.setAdventureCompletionAction(
                    victoryCount::incrementAndGet
            );

            controller.setLevelSelectionAction(
                    stage::close
            );

            stage.setScene(scene);

            stage.show();

            scene.getRoot().applyCss();

            scene.getRoot().layout();

            audio.showMenu();

            audio.showGameplay();
        }

        // =================================================
        // Simulate a complete keyboard interaction.
        //
        // F01 prevents repeated pause toggling while
        // the P key is held down. Therefore every
        // simulated press must have a matching release.
        // =================================================

        private void pressKey(KeyCode code) {

            KeyEvent pressedEvent = new KeyEvent(
                    KeyEvent.KEY_PRESSED,
                    "",
                    "",
                    code,
                    false,
                    false,
                    false,
                    false
            );

            KeyEvent releasedEvent = new KeyEvent(
                    KeyEvent.KEY_RELEASED,
                    "",
                    "",
                    code,
                    false,
                    false,
                    false,
                    false
            );

            try {

                Event.fireEvent(
                        scene.getRoot(),
                        pressedEvent
                );

            } finally {

                Event.fireEvent(
                        scene.getRoot(),
                        releasedEvent
                );
            }
        }

        private void startMovement() {

            pressKey(KeyCode.UP);
        }

        private List<SoundEffect> playedEffects() {

            return service.getEffectHistory()
                    .stream()
                    .map(
                            FakeAudioService.EffectPlayback::effect
                    )
                    .toList();
        }

        private long effectCount(SoundEffect effect) {

            return playedEffects()
                    .stream()
                    .filter(item -> item == effect)
                    .count();
        }
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private GameConfig endlessConfig() {

        Difficulty solidBoundaryDifficulty =
                Arrays.stream(Difficulty.values())
                        .filter(difficulty ->
                                !difficulty.isNoBorder()
                        )
                        .findFirst()
                        .orElseThrow();

        return new GameConfig(
                20,
                20,
                false,
                solidBoundaryDifficulty,
                GameMode.ENDLESS
        );
    }

    private GameConfig adventureConfig() {

        return GameConfig.forAdventureLevel(
                LevelRepository.getLevel(1)
        );
    }

    private void createContext(
            GameConfig config) throws Exception {

        Path settingsPath =
                tempDirectory.resolve(
                        "audio-settings.properties"
                );

        FxTestSupport.runAndWait(() -> {

            context = new TestContext(
                    config,
                    settingsPath
            );
        });
    }

    private void completeObjective(Game game) {

        int maximumCollections =
                game.getWidth() * game.getHeight();

        for (int index = 0;
             index < maximumCollections
                     && !game.gameWon();
             index++) {

            game.incScore();
        }

        assertTrue(
                game.gameWon(),
                "The test must reach the victory objective"
        );
    }

    private void awaitCondition(
            BooleanSupplier condition,
            String failureMessage) throws Exception {

        long deadline =
                System.nanoTime()
                        + TimeUnit.SECONDS.toNanos(
                        TIMEOUT_SECONDS
                );

        AtomicBoolean completed =
                new AtomicBoolean();

        while (System.nanoTime() < deadline) {

            FxTestSupport.runAndWait(
                    () -> completed.set(
                            condition.getAsBoolean()
                    )
            );

            if (completed.get()) {

                return;
            }

            Thread.sleep(25);
        }

        fail(failureMessage);
    }

    // =====================================================
    // Test 1 - Initial music lifecycle
    // =====================================================

    @Test
    void enteringGameplayShouldReplaceMenuMusic()
            throws Exception {

        createContext(endlessConfig());

        FxTestSupport.runAndWait(() -> {

            assertEquals(
                    List.of(
                            "music:MAIN_MENU",
                            "stopMusic",
                            "music:GAMEPLAY"
                    ),
                    context.service.getOperationHistory()
            );

            assertEquals(
                    MusicTrack.GAMEPLAY,
                    context.service.getCurrentTrack()
            );

            assertTrue(
                    context.audio.getManager().isMusicStarted()
            );
        });
    }

    // =====================================================
    // Test 2 - Actual pause and resume input
    // =====================================================

    @Test
    void pauseAndResumeShouldControlGameplayMusic()
            throws Exception {

        createContext(endlessConfig());

        FxTestSupport.runAndWait(() -> {

            context.startMovement();

            // First complete P key interaction:
            // pause gameplay and background music.

            context.pressKey(KeyCode.P);

            assertTrue(
                    context.audio.getManager().isMusicPaused(),
                    "Music should pause after the first P press"
            );

            assertTrue(
                    context.service.isPaused()
            );

            assertEquals(
                    1,
                    context.service.getPauseCount()
            );

            // Second complete P key interaction:
            // resume gameplay and background music.

            context.pressKey(KeyCode.P);

            assertFalse(
                    context.audio.getManager().isMusicPaused(),
                    "Music should resume after the second P press"
            );

            assertFalse(
                    context.service.isPaused()
            );

            assertEquals(
                    1,
                    context.service.getResumeCount()
            );

            assertEquals(
                    2,
                    context.service.getMusicHistory().size()
            );
        });
    }

    // =====================================================
    // Test 3 - Actual gameplay reset
    // =====================================================

    @Test
    void resettingGameplayShouldRestartMusic()
            throws Exception {

        createContext(endlessConfig());

        FxTestSupport.runAndWait(() -> {

            context.startMovement();

            context.pressKey(KeyCode.P);

            assertTrue(
                    context.audio.getManager().isMusicPaused()
            );

            context.controller.reset();

            assertFalse(
                    context.audio.getManager().isMusicPaused()
            );

            assertEquals(
                    MusicTrack.GAMEPLAY,
                    context.service.getCurrentTrack()
            );

            assertEquals(
                    3,
                    context.service.getMusicHistory().size()
            );

            assertEquals(
                    2,
                    context.service.getStopMusicCount()
            );

            assertEquals(
                    1,
                    context.service.getStopEffectsCount()
            );
        });
    }

    // =====================================================
    // Test 4 - Gameplay stage disposal
    // =====================================================

    @Test
    void closingGameplayShouldStopAudioAndAllowMenuMusic()
            throws Exception {

        createContext(endlessConfig());

        FxTestSupport.runAndWait(() -> {

            context.stage.close();

            assertNull(
                    context.service.getCurrentTrack()
            );

            assertEquals(
                    1,
                    context.service.getStopEffectsCount()
            );

            assertFalse(
                    context.audio.getManager().isClosed()
            );

            context.audio.showMenu();

            assertEquals(
                    MusicTrack.MAIN_MENU,
                    context.service.getCurrentTrack()
            );

            assertTrue(
                    context.audio.getManager().isMusicStarted()
            );
        });
    }

    // =====================================================
    // Test 5 - Endless victory
    // =====================================================

    @Test
    void endlessVictoryShouldStopMusicAndPlayVictorySound()
            throws Exception {

        createContext(endlessConfig());

        FxTestSupport.runAndWait(() -> {

            context.startMovement();

            completeObjective(context.game);
        });

        awaitCondition(
                () -> context.effectCount(
                        SoundEffect.VICTORY
                ) == 1,
                "Endless victory sound was not played"
        );

        FxTestSupport.runAndWait(() -> {

            assertEquals(
                    1L,
                    context.effectCount(SoundEffect.VICTORY)
            );

            assertEquals(
                    0L,
                    context.effectCount(SoundEffect.GAME_OVER)
            );

            assertNull(
                    context.service.getCurrentTrack()
            );

            assertFalse(
                    context.audio.getManager().isMusicStarted()
            );
        });
    }

    // =====================================================
    // Test 6 - Adventure victory
    // =====================================================

    @Test
    void adventureVictoryShouldPreserveCompletionCallback()
            throws Exception {

        createContext(adventureConfig());

        FxTestSupport.runAndWait(() -> {

            context.startMovement();

            completeObjective(context.game);
        });

        awaitCondition(
                () -> context.victoryCount.get() == 1,
                "Adventure completion callback was not invoked"
        );

        FxTestSupport.runAndWait(() -> {

            assertEquals(
                    1L,
                    context.effectCount(SoundEffect.VICTORY)
            );

            assertEquals(
                    0L,
                    context.effectCount(SoundEffect.GAME_OVER)
            );

            assertNull(
                    context.service.getCurrentTrack()
            );

            assertTrue(
                    context.controller.isCurrentAdventureVictory()
            );
        });
    }

    // =====================================================
    // Test 7 - Fatal boundary collision
    // =====================================================

    @Test
    void fatalCollisionShouldStopMusicAndPlayGameOverSound()
            throws Exception {

        createContext(endlessConfig());

        FxTestSupport.runAndWait(
                context::startMovement
        );

        // Allow the snake to reach the solid boundary.

        awaitCondition(
                () -> context.effectCount(
                        SoundEffect.GAME_OVER
                ) == 1,
                "Game Over sound was not played"
        );

        FxTestSupport.runAndWait(() -> {

            assertEquals(
                    1L,
                    context.effectCount(SoundEffect.GAME_OVER)
            );

            assertEquals(
                    0L,
                    context.effectCount(SoundEffect.VICTORY)
            );

            assertNull(
                    context.service.getCurrentTrack()
            );
        });
    }

    // =====================================================
    // Test 8 - Saved muted preferences
    // =====================================================

    @Test
    void savedMutedPreferencesShouldBeRespectedByGameplay()
            throws Exception {

        Path settingsPath =
                tempDirectory.resolve(
                        "audio-settings.properties"
                );

        FileAudioSettingsRepository repository =
                new FileAudioSettingsRepository(
                        settingsPath
                );

        AudioSettings muted = new AudioSettings(
                false,
                false,
                0.35,
                0.85
        );

        repository.save(muted);

        createContext(endlessConfig());

        FxTestSupport.runAndWait(() -> {

            assertEquals(
                    muted,
                    context.audio.getSettings()
            );

            assertTrue(
                    context.service.getMusicHistory().isEmpty()
            );

            context.startMovement();

            // Verify that the logical pause state
            // still works when music is disabled.

            context.pressKey(KeyCode.P);

            assertTrue(
                    context.audio.getManager().isMusicPaused(),
                    "Muted gameplay should still pause"
            );

            context.pressKey(KeyCode.P);

            assertFalse(
                    context.audio.getManager().isMusicPaused(),
                    "Muted gameplay must resume before completion"
            );

            completeObjective(context.game);
        });

        awaitCondition(
                () -> context.controller
                        .getCompletedScore()
                        .isPresent(),
                "Muted gameplay did not complete normally"
        );

        FxTestSupport.runAndWait(() -> {

            assertTrue(
                    context.service.getMusicHistory().isEmpty()
            );

            assertTrue(
                    context.service.getEffectHistory().isEmpty()
            );

            assertFalse(
                    context.audio.getManager().isMusicStarted()
            );
        });

        assertEquals(muted, repository.load());
    }
}
