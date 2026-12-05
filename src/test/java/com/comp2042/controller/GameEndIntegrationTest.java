
package com.comp2042.controller;

import com.comp2042.event.GameEventType;

import com.comp2042.model.AdventureBoardSetup;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.powerup.Coin;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.FxTestSupport;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

class GameEndIntegrationTest {

    private static final long TIMEOUT_SECONDS = 10;

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Real gameplay integration fixture
    // =====================================================

    private static final class TestContext {

        private final Game game;

        private final Stage stage;

        private final Scene scene;

        private final GameController controller;

        private final AtomicInteger mainMenuCount =
                new AtomicInteger();

        private final AtomicInteger levelSelectionCount =
                new AtomicInteger();

        private final AtomicInteger adventureVictoryCount =
                new AtomicInteger();

        private final AtomicInteger disposalCount =
                new AtomicInteger();

        private final AtomicInteger resetCount =
                new AtomicInteger();

        private TestContext(GameConfig config) {

            game = new Game(config);

            RandomSource randomSource =
                    new DefaultRandomSource();

            Obstacle obstacle =
                    new Obstacle(
                            game.getWidth(),
                            game.getHeight(),
                            randomSource
                    );

            AdventureBoardSetup.initialise(
                    game,
                    obstacle
            );

            Snake snake =
                    new Snake(
                            game.getWidth(),
                            game.getHeight(),
                            game.isNoBorder(),
                            obstacle
                    );

            Coin coin =
                    new Coin(
                            game.getWidth(),
                            game.getHeight(),
                            snake,
                            obstacle,
                            randomSource
                    );

            GameView gameView =
                    new GameView(game);

            stage = new Stage();

            // F09 - Inject an isolated test leaderboard.
            // Existing game end tests must not depend on
            // real saved scores or player name dialogs.

            controller = new GameController(
                    snake,
                    coin,
                    game,
                    gameView,
                    obstacle,
                    stage,
                    randomSource,
                    () -> {

                        mainMenuCount.incrementAndGet();

                        stage.close();
                    },
                    GameEndTestLeaderboard.create(),
                    Clock.systemUTC()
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
                    () -> {

                        levelSelectionCount.incrementAndGet();

                        stage.close();
                    }
            );

            controller.setAdventureCompletionAction(
                    adventureVictoryCount::incrementAndGet
            );

            controller.subscribe(
                    GameEventType.GAME_DISPOSED,
                    event ->
                            disposalCount.incrementAndGet()
            );

            controller.subscribe(
                    GameEventType.GAME_RESET,
                    event ->
                            resetCount.incrementAndGet()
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

        private Node overlay() {

            return scene.getRoot().lookup(
                    "#game-end-overlay"
            );
        }

        private Button button(String text) {

            assertNotNull(overlay());

            return overlay()
                    .lookupAll(".game-end-button")
                    .stream()
                    .filter(Button.class::isInstance)
                    .map(Button.class::cast)
                    .filter(button ->
                            button.getText().equals(text))
                    .findFirst()
                    .orElseThrow();
        }

        private String overlayLabel(String selector) {

            assertNotNull(overlay());

            Node node =
                    overlay().lookup(selector);

            assertInstanceOf(Label.class, node);

            return ((Label) node).getText();
        }

        private String hudScore() {

            Label scoreLabel =
                    (Label) scene.getRoot().lookup(
                            "#scoreLabel"
                    );

            assertNotNull(scoreLabel);

            return scoreLabel.getText();
        }

        private void close() {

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
                        new TestContext(config)
                )
        );

        return reference.get();
    }

    private Difficulty solidBoundaryDifficulty() {

        return Arrays.stream(Difficulty.values())
                .filter(difficulty ->
                        !difficulty.isNoBorder())
                .findFirst()
                .orElseThrow(
                        () -> new IllegalStateException(
                                "No solid-boundary difficulty available"
                        )
                );
    }

    private GameConfig endlessCollisionConfig() {

        return new GameConfig(
                20,
                20,
                false,
                solidBoundaryDifficulty(),
                GameMode.ENDLESS
        );
    }

    // Wait outside the JavaFX application thread so
    // the real game Timeline can continue executing.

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

    private void awaitEndOverlay(
            TestContext context) throws Exception {

        awaitCondition(

                () -> context.overlay() != null,

                "The game ended without displaying "
                        + "the expected end overlay."
        );
    }

    private void completeObjective(Game game) {

        int maximumCollections =
                game.getWidth()
                        * game.getHeight();

        for (int index = 0;
             index < maximumCollections && !game.gameWon();
             index++) {

            game.incScore();
        }

        assertTrue(
                game.gameWon(),
                "The test must reach the victory condition."
        );
    }

    private String formatDifficulty(
            Difficulty difficulty) {

        String name =
                difficulty.name()
                        .toLowerCase(Locale.ROOT);

        return name.substring(0, 1)
                .toUpperCase(Locale.ROOT)
                + name.substring(1);
    }

    // =====================================================
    // Test 1 - Real Endless collision and replay
    // =====================================================

    @Test
    void endlessCollisionShouldDisplayGameOverAndAllowReplay()
            throws Exception {

        GameConfig config =
                endlessCollisionConfig();

        TestContext context =
                createContext(config);

        try {

            FxTestSupport.runAndWait(() -> {

                assertFalse(
                        context.game.isNoBorder()
                );

                assertNull(context.overlay());

                context.startMovement();
            });

            // Allow the snake to move until it reaches
            // the solid board boundary.

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        "GAME OVER",
                        context.overlayLabel(
                                ".game-end-title"
                        )
                );

                String expectedMode =
                        "Endless - "
                                + formatDifficulty(
                                config.getDifficultyProfile()
                        );

                assertEquals(
                        expectedMode,
                        context.overlayLabel(
                                ".game-end-subtitle"
                        )
                );

                context.button("Play Again").fire();

                assertNull(context.overlay());

                assertEquals(
                        0,
                        context.game.getScorePoints()
                );

                assertEquals(
                        0,
                        context.game.getCollectedCoinCount()
                );

                assertEquals(
                        "Score: 0",
                        context.hudScore()
                );

                assertEquals(
                        config.getDifficultyProfile(),
                        context.game.getConfig()
                                .getDifficultyProfile()
                );

                assertEquals(
                        1,
                        context.resetCount.get()
                );

                assertEquals(
                        0,
                        context.disposalCount.get()
                );
            });

            // Play again and verify a fresh end screen
            // appears after a second collision.

            FxTestSupport.runAndWait(
                    context::startMovement
            );

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        "GAME OVER",
                        context.overlayLabel(
                                ".game-end-title"
                        )
                );

                context.button("Main Menu").fire();

                assertEquals(
                        1,
                        context.mainMenuCount.get()
                );

                assertEquals(
                        1,
                        context.disposalCount.get()
                );

                assertFalse(
                        context.stage.isShowing()
                );

                assertNull(context.overlay());
            });

        } finally {

            FxTestSupport.runAndWait(
                    context::close
            );
        }
    }

    // =====================================================
    // Test 2 - Adventure defeat and level selection
    // =====================================================

    @Test
    void adventureCollisionShouldAllowLevelSelection()
            throws Exception {

        // Level 3 uses solid boundaries.

        GameConfig config =
                GameConfig.forAdventureLevel(
                        LevelRepository.getLevel(3)
                );

        TestContext context =
                createContext(config);

        try {

            FxTestSupport.runAndWait(() -> {

                assertFalse(
                        context.game.isNoBorder()
                );

                context.startMovement();
            });

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        "GAME OVER",
                        context.overlayLabel(
                                ".game-end-title"
                        )
                );

                String expectedMode =
                        "Adventure - Level 3: "
                                + LevelRepository
                                .getLevel(3)
                                .name();

                assertEquals(
                        expectedMode,
                        context.overlayLabel(
                                ".game-end-subtitle"
                        )
                );

                assertNotNull(
                        context.button("Retry Level")
                );

                assertNotNull(
                        context.button("Level Selection")
                );

                assertNotNull(
                        context.button("Main Menu")
                );

                // Losing must not trigger the Adventure
                // completion callback.

                assertEquals(
                        0,
                        context.adventureVictoryCount.get()
                );

                context.button("Level Selection").fire();

                assertEquals(
                        1,
                        context.levelSelectionCount.get()
                );

                assertEquals(
                        0,
                        context.mainMenuCount.get()
                );

                assertEquals(
                        1,
                        context.disposalCount.get()
                );

                assertFalse(
                        context.stage.isShowing()
                );

                assertNull(context.overlay());
            });

        } finally {

            FxTestSupport.runAndWait(
                    context::close
            );
        }
    }

    // =====================================================
    // Test 3 - Endless victory integration
    // =====================================================

    @Test
    void endlessVictoryShouldDisplayVictoryAndAllowReplay()
            throws Exception {

        GameConfig config =
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                );

        TestContext context =
                createContext(config);

        try {

            FxTestSupport.runAndWait(() -> {

                context.startMovement();

                // Arrange a completed objective without
                // requiring hundreds of manual movements.

                completeObjective(context.game);

                context.game.addPoints(1990);
            });

            // The real controller observes the completed
            // objective during the next movement tick.
            // The isolated leaderboard prevents a name
            // entry dialog from blocking this test.

            awaitEndOverlay(context);

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        "YOU WIN!",
                        context.overlayLabel(
                                ".game-end-title"
                        )
                );

                assertEquals(
                        "Endless - Normal",
                        context.overlayLabel(
                                ".game-end-subtitle"
                        )
                );

                assertTrue(
                        context.game.gameWon()
                );

                assertEquals(
                        0,
                        context.adventureVictoryCount.get()
                );

                context.button("Play Again").fire();

                assertNull(context.overlay());

                assertFalse(
                        context.game.gameWon()
                );

                assertEquals(
                        0,
                        context.game.getScorePoints()
                );

                assertEquals(
                        0,
                        context.game.getCollectedCoinCount()
                );

                assertEquals(
                        Difficulty.NORMAL,
                        context.game.getConfig()
                                .getDifficultyProfile()
                );

                assertEquals(
                        1,
                        context.resetCount.get()
                );
            });

        } finally {

            FxTestSupport.runAndWait(
                    context::close
            );
        }
    }

    // =====================================================
    // Test 4 - Preserve existing Adventure victory mechanism
    // =====================================================

    @Test
    void adventureVictoryShouldUseExistingCompletionCallback()
            throws Exception {

        TestContext context =
                createContext(
                        GameConfig.forAdventureLevel(
                                LevelRepository.getLevel(1)
                        )
                );

        try {

            FxTestSupport.runAndWait(() -> {

                context.startMovement();

                completeObjective(context.game);
            });

            awaitCondition(

                    () -> context.adventureVictoryCount.get() == 1,

                    "Adventure victory completion callback "
                            + "was not executed."
            );

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        1,
                        context.adventureVictoryCount.get()
                );

                assertTrue(
                        context.controller
                                .isCurrentAdventureVictory()
                );

                // The F04 overlay must not replace the
                // existing F07 Adventure victory mechanism.

                assertNull(context.overlay());

                context.controller.reset();

                assertFalse(
                        context.controller
                                .isCurrentAdventureVictory()
                );

                assertFalse(
                        context.game.gameWon()
                );

                assertEquals(
                        1,
                        context.resetCount.get()
                );

                // A new session can complete successfully.

                context.startMovement();

                completeObjective(context.game);
            });

            awaitCondition(

                    () -> context.adventureVictoryCount.get() == 2,

                    "Adventure completion was not restored "
                            + "after restarting."
            );

            FxTestSupport.runAndWait(() -> {

                assertEquals(
                        2,
                        context.adventureVictoryCount.get()
                );

                assertTrue(
                        context.controller
                                .isCurrentAdventureVictory()
                );

                assertNull(context.overlay());
            });

        } finally {

            FxTestSupport.runAndWait(
                    context::close
            );
        }
    }
}
