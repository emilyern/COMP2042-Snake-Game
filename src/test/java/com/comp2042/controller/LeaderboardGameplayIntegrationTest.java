
package com.comp2042.controller;

import com.comp2042.model.AdventureBoardSetup;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.powerup.Coin;

import com.comp2042.persistence.FileLeaderboardRepository;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.FxTestSupport;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.stage.Window;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardGameplayIntegrationTest {

    private static final long TIMEOUT_SECONDS = 10;

    private static final Instant TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    private static final Clock CLOCK =
            Clock.fixed(TIME, ZoneOffset.UTC);

    private static final LeaderboardCategory NORMAL =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    private static final LeaderboardCategory LEVEL_ONE =
            LeaderboardCategory.adventure(1);

    @TempDir
    Path temporaryDirectory;

    private Path filePath;

    private LeaderboardService service;

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    @BeforeEach
    void setUp() {

        filePath = temporaryDirectory.resolve(
                "leaderboard.tsv"
        );

        service = new LeaderboardService(
                new FileLeaderboardRepository(filePath)
        );
    }

    // =====================================================
    // Real gameplay fixture
    // =====================================================

    private static final class TestContext {

        private final Game game;

        private final Stage stage;

        private final Scene scene;

        private final GameController controller;

        private final AtomicInteger adventureVictoryCount =
                new AtomicInteger();

        private TestContext(
                GameConfig config,
                LeaderboardService service) {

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

            GameView gameView =
                    new GameView(game);

            stage = new Stage();

            // Inject temporary leaderboard storage.
            // Never access the player's real saved file.

            controller = new GameController(
                    snake,
                    coin,
                    game,
                    gameView,
                    obstacle,
                    stage,
                    randomSource,
                    stage::close,
                    service,
                    CLOCK
            );

            scene = gameView.createScene(
                    snake,
                    coin
            );

            scene.setOnKeyPressed(
                    controller::handle
            );

            controller.installPauseControls(scene);

            controller.setLevelSelectionAction(
                    stage::close
            );

            controller.setAdventureCompletionAction(
                    adventureVictoryCount::incrementAndGet
            );

            stage.setScene(scene);

            stage.show();

            scene.getRoot().applyCss();

            scene.getRoot().layout();
        }

        private void startMovement() {

            controller.handle(
                    new KeyEvent(
                            KeyEvent.KEY_PRESSED,
                            "",
                            "",
                            KeyCode.UP,
                            false,
                            false,
                            false,
                            false
                    )
            );
        }

        private void completeGame(int score) {

            startMovement();

            int maximumCollections =
                    game.getWidth()
                            * game.getHeight();

            for (int index = 0;
                 index < maximumCollections
                         && !game.gameWon();
                 index++) {

                game.incScore();
            }

            game.addPoints(score);

            assertTrue(
                    game.gameWon(),
                    "The victory objective must be completed"
            );
        }

        private Node endOverlay() {

            return scene.getRoot().lookup(
                    "#game-end-overlay"
            );
        }

        private Button endButton(String text) {

            assertNotNull(endOverlay());

            return endOverlay()
                    .lookupAll(".game-end-button")
                    .stream()
                    .filter(Button.class::isInstance)
                    .map(Button.class::cast)
                    .filter(button ->
                            button.getText().equals(text))
                    .findFirst()
                    .orElseThrow();
        }

        private String endTitle() {

            assertNotNull(endOverlay());

            Label label = (Label) endOverlay()
                    .lookup(".game-end-title");

            assertNotNull(label);

            return label.getText();
        }

        private Window leaderboardWindow() {

            for (Window window :
                    List.copyOf(Window.getWindows())) {

                if (!window.isShowing()
                        || window.getScene() == null) {

                    continue;
                }

                if (!(window instanceof Stage dialogStage)
                        || dialogStage.getOwner() != stage) {

                    continue;
                }

                Node root = window.getScene().getRoot();

                if (root.lookup(
                        "#leaderboard-player-name"
                ) != null) {

                    return window;
                }
            }

            return null;
        }

        private Node dialogNode(String selector) {

            Window window = leaderboardWindow();

            assertNotNull(
                    window,
                    "Expected a visible leaderboard dialog"
            );

            Node node = window.getScene()
                    .getRoot()
                    .lookup(selector);

            assertNotNull(node);

            return node;
        }

        private void saveScore(String playerName) {

            TextField field = (TextField) dialogNode(
                    "#leaderboard-player-name"
            );

            field.setText(playerName);

            Button saveButton = (Button) dialogNode(
                    "#leaderboard-save-button"
            );

            assertFalse(saveButton.isDisabled());

            saveButton.fire();
        }

        private void skipScore() {

            Button skipButton = (Button) dialogNode(
                    "#leaderboard-skip-button"
            );

            skipButton.fire();
        }

        private void close() {

            // Close any remaining dialog before its owner.

            if (leaderboardWindow() != null) {

                skipScore();
            }

            stage.close();
        }
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private TestContext createContext(
            GameConfig config) throws Exception {

        AtomicReference<TestContext> reference =
                new AtomicReference<>();

        FxTestSupport.runAndWait(() ->

                reference.set(
                        new TestContext(config, service)
                )
        );

        return reference.get();
    }

    private TestContext createEndlessContext()
            throws Exception {

        return createContext(
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                )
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
                new AtomicBoolean(false);

        while (System.nanoTime() < deadline) {

            FxTestSupport.runAndWait(() ->

                    completed.set(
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

    private void awaitLeaderboardDialog(
            TestContext context) throws Exception {

        awaitCondition(
                () -> context.leaderboardWindow() != null,
                "Expected the high score submission dialog"
        );
    }

    private void awaitEndOverlay(
            TestContext context) throws Exception {

        awaitCondition(
                () -> context.endOverlay() != null,
                "Expected the existing game end overlay"
        );
    }

    private void seedLeaderboard()
            throws IOException {

        for (int index = 1; index <= 10; index++) {

            CompletedScore result =
                    new CompletedScore(
                            NORMAL,
                            1000 + index * 10,
                            50 + index,
                            TIME.minusSeconds(index)
                    );

            assertTrue(
                    service.submit(
                            result,
                            "Player " + index
                    )
            );
        }
    }

    // =====================================================
    // Test 1 - Real high score submission
    // =====================================================

    @Test
    void qualifyingEndlessVictoryShouldSaveScore()
            throws Exception {

        TestContext context =
                createEndlessContext();

        try {

            FxTestSupport.runAndWait(
                    () -> context.completeGame(150)
            );

            awaitLeaderboardDialog(context);

            FxTestSupport.runAndWait(() -> {

                assertNull(context.endOverlay());

                CompletedScore completed =
                        context.controller
                                .getCompletedScore()
                                .orElseThrow();

                assertEquals(NORMAL, completed.category());

                assertEquals(150, completed.score());

                assertEquals(
                        context.game.getCollectedCoinCount(),
                        completed.coinsCollected()
                );

                assertEquals(TIME, completed.achievedAt());

                context.saveScore("Player One");
            });

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        "YOU WIN!",
                        context.endTitle()
                );

                assertNull(
                        context.leaderboardWindow()
                );
            });

            List<LeaderboardEntry> entries =
                    service.getEntries(NORMAL);

            assertEquals(1, entries.size());

            assertEquals(
                    "Player One",
                    entries.getFirst().playerName()
            );

            assertEquals(
                    150,
                    entries.getFirst().score()
            );

            assertEquals(
                    TIME,
                    entries.getFirst().achievedAt()
            );

            assertTrue(
                    Files.isRegularFile(filePath)
            );

        } finally {

            FxTestSupport.runAndWait(context::close);
        }
    }

    // =====================================================
    // Test 2 - Skip high score submission
    // =====================================================

    @Test
    void skippingHighScoreShouldPreserveVictoryWithoutSaving()
            throws Exception {

        TestContext context =
                createEndlessContext();

        try {

            FxTestSupport.runAndWait(
                    () -> context.completeGame(100)
            );

            awaitLeaderboardDialog(context);

            FxTestSupport.runAndWait(
                    context::skipScore
            );

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        "YOU WIN!",
                        context.endTitle()
                );

                assertTrue(context.game.gameWon());
            });

            assertFalse(Files.exists(filePath));

            assertTrue(
                    service.getEntries(NORMAL).isEmpty()
            );

        } finally {

            FxTestSupport.runAndWait(context::close);
        }
    }

    // =====================================================
    // Test 3 - Replay and save another independent score
    // =====================================================

    @Test
    void replayShouldAllowIndependentScoreSubmission()
            throws Exception {

        TestContext context =
                createEndlessContext();

        try {

            FxTestSupport.runAndWait(
                    () -> context.completeGame(100)
            );

            awaitLeaderboardDialog(context);

            FxTestSupport.runAndWait(
                    () -> context.saveScore("First Player")
            );

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                context.endButton("Play Again").fire();

                assertNull(context.endOverlay());

                assertEquals(
                        0,
                        context.game.getScorePoints()
                );

                assertTrue(
                        context.controller
                                .getCompletedScore()
                                .isEmpty()
                );

                context.completeGame(200);
            });

            awaitLeaderboardDialog(context);

            FxTestSupport.runAndWait(
                    () -> context.saveScore("Second Player")
            );

            awaitEndOverlay(context);

            List<LeaderboardEntry> entries =
                    service.getEntries(NORMAL);

            assertEquals(2, entries.size());

            assertEquals(
                    List.of(200, 100),
                    entries.stream()
                            .map(LeaderboardEntry::score)
                            .toList()
            );

            assertEquals(
                    "Second Player",
                    entries.getFirst().playerName()
            );

        } finally {

            FxTestSupport.runAndWait(context::close);
        }
    }

    // =====================================================
    // Test 4 - Adventure victory and category isolation
    // =====================================================

    @Test
    void adventureVictoryShouldSaveScoreAndContinueProgression()
            throws Exception {

        TestContext context = createContext(
                GameConfig.forAdventureLevel(
                        LevelRepository.getLevel(1)
                )
        );

        try {

            FxTestSupport.runAndWait(
                    () -> context.completeGame(100)
            );

            awaitLeaderboardDialog(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        0,
                        context.adventureVictoryCount.get()
                );

                context.saveScore("Adventure Player");
            });

            awaitCondition(
                    () -> context.adventureVictoryCount.get() == 1,
                    "Adventure completion callback was not executed"
            );

            FxTestSupport.runAndWait(() -> {

                assertTrue(
                        context.controller
                                .isCurrentAdventureVictory()
                );

                assertNull(context.endOverlay());
            });

            assertEquals(
                    100,
                    service.getHighScore(LEVEL_ONE)
            );

            assertEquals(
                    0,
                    service.getHighScore(NORMAL)
            );

            assertEquals(
                    "Adventure Player",
                    service.getEntries(LEVEL_ONE)
                            .getFirst()
                            .playerName()
            );

        } finally {

            FxTestSupport.runAndWait(context::close);
        }
    }

    // =====================================================
    // Test 5 - Score does not qualify
    // =====================================================

    @Test
    void nonQualifyingScoreShouldDisplayEndOverlayDirectly()
            throws Exception {

        seedLeaderboard();

        byte[] original =
                Files.readAllBytes(filePath);

        TestContext context =
                createEndlessContext();

        try {

            FxTestSupport.runAndWait(
                    () -> context.completeGame(100)
            );

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertNull(
                        context.leaderboardWindow()
                );

                assertEquals(
                        "YOU WIN!",
                        context.endTitle()
                );
            });

            assertEquals(
                    10,
                    service.getEntries(NORMAL).size()
            );

            assertArrayEquals(
                    original,
                    Files.readAllBytes(filePath)
            );

        } finally {

            FxTestSupport.runAndWait(context::close);
        }
    }

    // =====================================================
    // Test 6 - Zero score should not trigger name entry
    // =====================================================

    @Test
    void zeroScoreShouldNotOpenLeaderboardDialog()
            throws Exception {

        TestContext context =
                createEndlessContext();

        try {

            FxTestSupport.runAndWait(
                    () -> context.completeGame(0)
            );

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertNull(
                        context.leaderboardWindow()
                );

                assertEquals(
                        "YOU WIN!",
                        context.endTitle()
                );
            });

            assertFalse(Files.exists(filePath));

        } finally {

            FxTestSupport.runAndWait(context::close);
        }
    }

    // =====================================================
    // Test 7 - Corrupted leaderboard protection
    // =====================================================

    @Test
    void corruptedLeaderboardShouldNotPreventGameCompletion()
            throws Exception {

        String corruptedContent =
                "INVALID_LEADERBOARD\n";

        Files.writeString(
                filePath,
                corruptedContent
        );

        TestContext context =
                createEndlessContext();

        try {

            FxTestSupport.runAndWait(
                    () -> context.completeGame(150)
            );

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        "YOU WIN!",
                        context.endTitle()
                );

                assertNull(
                        context.leaderboardWindow()
                );
            });

            assertEquals(
                    corruptedContent,
                    Files.readString(filePath)
            );

        } finally {

            FxTestSupport.runAndWait(context::close);
        }
    }
}
