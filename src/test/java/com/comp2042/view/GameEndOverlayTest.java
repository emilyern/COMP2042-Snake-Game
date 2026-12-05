
package com.comp2042.view;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameOutcome;
import com.comp2042.model.level.LevelRepository;

import com.comp2042.util.FxTestSupport;

import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class GameEndOverlayTest {

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Test fixture
    // =====================================================

    private static final class TestContext
            implements AutoCloseable {

        private final Stage stage = new Stage();

        private final StackPane board = new StackPane();

        private final BorderPane root = new BorderPane();

        private final Scene scene;

        private final Game game;

        private final AtomicInteger replayCount =
                new AtomicInteger();

        private final AtomicInteger levelSelectionCount =
                new AtomicInteger();

        private final AtomicInteger mainMenuCount =
                new AtomicInteger();

        private Runnable dismissAction = () -> {};

        private TestContext(Game game) {

            this.game = game;

            root.setCenter(board);

            scene = new Scene(root, 500, 500);

            stage.setScene(scene);
        }

        private Runnable show(GameOutcome outcome) {

            return show(outcome, true);
        }

        private Runnable show(
                GameOutcome outcome,
                boolean includeLevelSelection) {

            String modeDescription =
                    game.getConfig()
                            .getLevelConfig()
                            .map(level ->
                                    "Adventure - Level "
                                            + level.levelNumber()
                            )
                            .orElse("Endless - Normal");

            dismissAction = GameEndOverlay.show(
                    stage,
                    game,
                    outcome,
                    modeDescription,
                    replayCount::incrementAndGet,
                    includeLevelSelection
                            ? levelSelectionCount::incrementAndGet
                            : null,
                    mainMenuCount::incrementAndGet
            );

            root.applyCss();

            root.layout();

            return dismissAction;
        }

        private Node overlay() {

            return root.lookup("#game-end-overlay");
        }

        private long overlayCount() {

            return board.getChildren()
                    .stream()
                    .filter(node ->
                            "game-end-overlay".equals(
                                    node.getId()
                            ))
                    .count();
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

        private Set<String> buttonTexts() {

            assertNotNull(overlay());

            return overlay()
                    .lookupAll(".game-end-button")
                    .stream()
                    .filter(Button.class::isInstance)
                    .map(Button.class::cast)
                    .map(Button::getText)
                    .collect(Collectors.toSet());
        }

        private String labelText(String selector) {

            assertNotNull(overlay());

            Node node = overlay().lookup(selector);

            assertInstanceOf(Label.class, node);

            return ((Label) node).getText();
        }

        private Set<String> statisticValues() {

            return overlay()
                    .lookupAll(".game-end-stat-value")
                    .stream()
                    .filter(Label.class::isInstance)
                    .map(Label.class::cast)
                    .map(Label::getText)
                    .collect(Collectors.toSet());
        }

        private long stylesheetCount() {

            return scene.getStylesheets()
                    .stream()
                    .filter(url ->
                            url.endsWith("/css/game-end.css"))
                    .count();
        }

        private void showStage() {

            stage.show();

            root.applyCss();

            root.layout();
        }

        @Override
        public void close() {

            dismissAction.run();

            stage.close();
        }
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private Game adventureGame() {

        return new Game(
                GameConfig.forAdventureLevel(
                        LevelRepository.getLevel(1)
                )
        );
    }

    private Game endlessGame() {

        return new Game(
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                )
        );
    }

    private void collectCoins(
            Game game,
            int count) {

        for (int index = 0; index < count; index++) {

            game.incScore();
        }
    }

    private void pressKey(
            Scene scene,
            KeyCode code,
            boolean shiftDown) {

        Event.fireEvent(
                scene,
                new KeyEvent(
                        KeyEvent.KEY_PRESSED,
                        "",
                        "",
                        code,
                        shiftDown,
                        false,
                        false,
                        false
                )
        );
    }

    // =====================================================
    // Test 1 - Adventure Game Over content
    // =====================================================

    @Test
    void shouldDisplayAdventureGameOver() throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = adventureGame();

            collectCoins(game, 6);

            game.addPoints(30);

            try (TestContext context =
                         new TestContext(game)) {

                context.show(GameOutcome.GAME_OVER);

                assertNotNull(context.overlay());

                assertEquals(
                        "GAME OVER",
                        context.labelText(".game-end-title")
                );

                assertEquals(
                        "Adventure - Level 1",
                        context.labelText(".game-end-subtitle")
                );

                assertEquals(
                        Set.of(
                                "30",
                                "6 / 10"
                        ),
                        context.statisticValues()
                );

                assertEquals(
                        Set.of(
                                "Retry Level",
                                "Level Selection",
                                "Main Menu"
                        ),
                        context.buttonTexts()
                );

                assertEquals(
                        "Try again to complete this level.",
                        context.labelText(".game-end-message")
                );

                assertNotNull(
                        context.overlay().lookup(
                                ".game-end-icon-defeat"
                        )
                );
            }
        });
    }

    // =====================================================
    // Test 2 - Endless Game Over content
    // =====================================================

    @Test
    void shouldDisplayEndlessGameOver() throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = endlessGame();

            collectCoins(game, 17);

            game.addPoints(85);

            try (TestContext context =
                         new TestContext(game)) {

                context.show(GameOutcome.GAME_OVER);

                assertEquals(
                        "GAME OVER",
                        context.labelText(".game-end-title")
                );

                assertEquals(
                        "Endless - Normal",
                        context.labelText(".game-end-subtitle")
                );

                assertEquals(
                        Set.of("85", "17"),
                        context.statisticValues()
                );

                assertEquals(
                        Set.of(
                                "Play Again",
                                "Main Menu"
                        ),
                        context.buttonTexts()
                );

                assertEquals(
                        "Try again to beat your score.",
                        context.labelText(".game-end-message")
                );
            }
        });
    }

    // =====================================================
    // Test 3 - Endless Victory content
    // =====================================================

    @Test
    void shouldDisplayEndlessVictory() throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = endlessGame();

            int maximumCoins =
                    game.getWidth()
                            * game.getHeight()
                            - 2;

            collectCoins(game, maximumCoins);

            game.addPoints(1990);

            assertTrue(game.gameWon());

            try (TestContext context =
                         new TestContext(game)) {

                context.show(
                        GameOutcome.ENDLESS_VICTORY
                );

                assertEquals(
                        "YOU WIN!",
                        context.labelText(".game-end-title")
                );

                assertEquals(
                        Set.of(
                                "1990",
                                String.valueOf(maximumCoins)
                        ),
                        context.statisticValues()
                );

                assertEquals(
                        "Congratulations! Board completed.",
                        context.labelText(".game-end-message")
                );

                assertNotNull(
                        context.overlay().lookup(
                                ".game-end-icon-victory"
                        )
                );

                assertNotNull(
                        context.overlay().lookup(
                                ".game-end-success-message"
                        )
                );

                assertEquals(
                        Set.of(
                                "Play Again",
                                "Main Menu"
                        ),
                        context.buttonTexts()
                );
            }
        });
    }

    // =====================================================
    // Test 4 - Placement exhaustion
    // =====================================================

    @Test
    void shouldDisplayPlacementExhaustion()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                context.show(
                        GameOutcome.PLACEMENT_EXHAUSTED
                );

                assertEquals(
                        "GAME ENDED",
                        context.labelText(".game-end-title")
                );

                assertEquals(
                        "No available space for another coin.",
                        context.labelText(".game-end-message")
                );

                assertNotNull(
                        context.overlay().lookup(
                                ".game-end-icon-warning"
                        )
                );

                assertNull(
                        context.overlay().lookup(
                                ".game-end-success-message"
                        )
                );
            }
        });
    }

    // =====================================================
    // Test 5 - Optional Level Selection callback
    // =====================================================

    @Test
    void shouldHideLevelSelectionWithoutCallback()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                context.show(
                        GameOutcome.GAME_OVER,
                        false
                );

                assertEquals(
                        Set.of(
                                "Retry Level",
                                "Main Menu"
                        ),
                        context.buttonTexts()
                );
            }
        });
    }

    // =====================================================
    // Test 6 - Adventure retry callback
    // =====================================================

    @Test
    void retryLevelShouldExecuteCallbackOnce()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                context.show(GameOutcome.GAME_OVER);

                Button retry =
                        context.button("Retry Level");

                retry.fire();

                assertEquals(
                        1,
                        context.replayCount.get()
                );

                assertEquals(
                        0,
                        context.levelSelectionCount.get()
                );

                assertEquals(
                        0,
                        context.mainMenuCount.get()
                );

                assertNull(context.overlay());

                // Repeated activation must not execute
                // the callback again.

                retry.fire();

                assertEquals(
                        1,
                        context.replayCount.get()
                );
            }
        });
    }

    // =====================================================
    // Test 7 - Endless replay callback
    // =====================================================

    @Test
    void playAgainShouldExecuteReplayCallback()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(endlessGame())) {

                context.show(GameOutcome.GAME_OVER);

                context.button("Play Again").fire();

                assertEquals(
                        1,
                        context.replayCount.get()
                );

                assertNull(context.overlay());
            }
        });
    }

    // =====================================================
    // Test 8 - Level Selection callback
    // =====================================================

    @Test
    void levelSelectionShouldExecuteCorrectCallback()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                context.show(GameOutcome.GAME_OVER);

                context.button("Level Selection").fire();

                assertEquals(
                        1,
                        context.levelSelectionCount.get()
                );

                assertEquals(
                        0,
                        context.replayCount.get()
                );

                assertEquals(
                        0,
                        context.mainMenuCount.get()
                );

                assertNull(context.overlay());
            }
        });
    }

    // =====================================================
    // Test 9 - Main Menu callback
    // =====================================================

    @Test
    void mainMenuShouldExecuteCorrectCallback()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(endlessGame())) {

                context.show(GameOutcome.GAME_OVER);

                context.button("Main Menu").fire();

                assertEquals(
                        1,
                        context.mainMenuCount.get()
                );

                assertEquals(
                        0,
                        context.replayCount.get()
                );

                assertNull(context.overlay());
            }
        });
    }

    // =====================================================
    // Test 10 - Prevent duplicate overlays
    // =====================================================

    @Test
    void shouldPreventDuplicateOverlays()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                Runnable firstDismiss =
                        context.show(
                                GameOutcome.GAME_OVER
                        );

                Node firstOverlay =
                        context.overlay();

                Runnable secondDismiss =
                        context.show(
                                GameOutcome.GAME_OVER
                        );

                assertSame(
                        firstOverlay,
                        context.overlay()
                );

                assertSame(
                        firstDismiss,
                        secondDismiss
                );

                assertEquals(
                        1,
                        context.overlayCount()
                );

                assertEquals(
                        1,
                        context.stylesheetCount()
                );
            }
        });
    }

    // =====================================================
    // Test 11 - Safe external dismissal
    // =====================================================

    @Test
    void externalDismissalShouldBeIdempotent()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                Runnable dismiss =
                        context.show(
                                GameOutcome.GAME_OVER
                        );

                Button oldRetryButton =
                        context.button("Retry Level");

                dismiss.run();

                dismiss.run();

                assertNull(context.overlay());

                assertEquals(
                        0,
                        context.overlayCount()
                );

                oldRetryButton.fire();

                assertEquals(
                        0,
                        context.replayCount.get()
                );

                assertEquals(
                        0,
                        context.mainMenuCount.get()
                );
            }
        });
    }

    // =====================================================
    // Test 12 - Reopen overlay after dismissal
    // =====================================================

    @Test
    void shouldAllowNewOverlayAfterDismissal()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(endlessGame())) {

                Runnable firstDismiss =
                        context.show(
                                GameOutcome.GAME_OVER
                        );

                Node firstOverlay =
                        context.overlay();

                firstDismiss.run();

                context.show(
                        GameOutcome.PLACEMENT_EXHAUSTED
                );

                assertNotSame(
                        firstOverlay,
                        context.overlay()
                );

                assertEquals(
                        1,
                        context.overlayCount()
                );

                assertEquals(
                        1,
                        context.stylesheetCount()
                );

                assertEquals(
                        "GAME ENDED",
                        context.labelText(".game-end-title")
                );
            }
        });
    }

    // =====================================================
    // Test 13 - Keyboard focus navigation
    // =====================================================

    @Test
    void shouldNavigateButtonsUsingKeyboard()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                context.showStage();

                context.show(GameOutcome.GAME_OVER);

                Button retry =
                        context.button("Retry Level");

                Button levelSelection =
                        context.button("Level Selection");

                Button mainMenu =
                        context.button("Main Menu");

                retry.requestFocus();

                assertSame(
                        retry,
                        context.scene.getFocusOwner()
                );

                pressKey(
                        context.scene,
                        KeyCode.TAB,
                        false
                );

                assertSame(
                        levelSelection,
                        context.scene.getFocusOwner()
                );

                pressKey(
                        context.scene,
                        KeyCode.TAB,
                        false
                );

                assertSame(
                        mainMenu,
                        context.scene.getFocusOwner()
                );

                // Wrap around to the first button.

                pressKey(
                        context.scene,
                        KeyCode.TAB,
                        false
                );

                assertSame(
                        retry,
                        context.scene.getFocusOwner()
                );

                // Reverse navigation.

                pressKey(
                        context.scene,
                        KeyCode.TAB,
                        true
                );

                assertSame(
                        mainMenu,
                        context.scene.getFocusOwner()
                );

                pressKey(
                        context.scene,
                        KeyCode.UP,
                        false
                );

                assertSame(
                        levelSelection,
                        context.scene.getFocusOwner()
                );

                pressKey(
                        context.scene,
                        KeyCode.LEFT,
                        false
                );

                assertSame(
                        retry,
                        context.scene.getFocusOwner()
                );

                pressKey(
                        context.scene,
                        KeyCode.RIGHT,
                        false
                );

                assertSame(
                        levelSelection,
                        context.scene.getFocusOwner()
                );

                pressKey(
                        context.scene,
                        KeyCode.DOWN,
                        false
                );

                assertSame(
                        mainMenu,
                        context.scene.getFocusOwner()
                );
            }
        });
    }

    // =====================================================
    // Test 14 - Enter activation
    // =====================================================

    @Test
    void enterShouldActivateSelectedButton()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                context.showStage();

                context.show(GameOutcome.GAME_OVER);

                context.button("Retry Level")
                        .requestFocus();

                pressKey(
                        context.scene,
                        KeyCode.ENTER,
                        false
                );

                assertEquals(
                        1,
                        context.replayCount.get()
                );

                assertNull(context.overlay());
            }
        });
    }

    // =====================================================
    // Test 15 - Space activation
    // =====================================================

    @Test
    void spaceShouldActivateSelectedButton()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(endlessGame())) {

                context.showStage();

                context.show(GameOutcome.GAME_OVER);

                context.button("Main Menu")
                        .requestFocus();

                pressKey(
                        context.scene,
                        KeyCode.SPACE,
                        false
                );

                assertEquals(
                        1,
                        context.mainMenuCount.get()
                );

                assertNull(context.overlay());
            }
        });
    }

    // =====================================================
    // Test 16 - Gameplay input isolation
    // =====================================================

    @Test
    void shouldBlockGameplayKeyboardInput()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                AtomicInteger gameplayInputCount =
                        new AtomicInteger();

                context.scene.setOnKeyPressed(
                        event ->
                                gameplayInputCount.incrementAndGet()
                );

                context.scene.setOnKeyReleased(
                        event ->
                                gameplayInputCount.incrementAndGet()
                );

                context.scene.setOnKeyTyped(
                        event ->
                                gameplayInputCount.incrementAndGet()
                );

                Runnable dismiss = context.show(
                        GameOutcome.GAME_OVER
                );

                pressKey(
                        context.scene,
                        KeyCode.P,
                        false
                );

                pressKey(
                        context.scene,
                        KeyCode.F11,
                        false
                );

                pressKey(
                        context.scene,
                        KeyCode.ESCAPE,
                        false
                );

                pressKey(
                        context.scene,
                        KeyCode.LEFT,
                        false
                );

                fireNonPressedKey(
                        context.scene,
                        KeyEvent.KEY_RELEASED
                );

                fireNonPressedKey(
                        context.scene,
                        KeyEvent.KEY_TYPED
                );

                assertEquals(
                        0,
                        gameplayInputCount.get()
                );

                // Input must be restored after dismissal.

                dismiss.run();

                pressKey(
                        context.scene,
                        KeyCode.LEFT,
                        false
                );

                assertEquals(
                        1,
                        gameplayInputCount.get()
                );
            }
        });
    }

    private void fireNonPressedKey(
            Scene scene,
            EventType<KeyEvent> eventType) {

        boolean typed =
                eventType == KeyEvent.KEY_TYPED;

        Event.fireEvent(
                scene,
                new KeyEvent(
                        eventType,
                        typed ? "p" : "",
                        typed ? "" : "P",
                        typed
                                ? KeyCode.UNDEFINED
                                : KeyCode.P,
                        false,
                        false,
                        false,
                        false
                )
        );
    }

    // =====================================================
    // Test 17 - Support a StackPane scene root
    // =====================================================

    @Test
    void shouldSupportStackPaneRoot()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Stage stage = new Stage();

            StackPane root = new StackPane();

            stage.setScene(
                    new Scene(root, 500, 500)
            );

            Runnable dismiss = () -> {};

            try {

                dismiss = GameEndOverlay.show(
                        stage,
                        endlessGame(),
                        GameOutcome.GAME_OVER,
                        "Endless - Normal",
                        () -> {},
                        null,
                        () -> {}
                );

                assertNotNull(
                        root.lookup("#game-end-overlay")
                );

                dismiss.run();

                assertNull(
                        root.lookup("#game-end-overlay")
                );

            } finally {

                dismiss.run();

                stage.close();
            }
        });
    }

    // =====================================================
    // Test 18 - Reject Adventure victory
    // =====================================================

    @Test
    void shouldRejectAdventureVictoryOutcome()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                assertThrows(
                        IllegalArgumentException.class,
                        () -> context.show(
                                GameOutcome.ADVENTURE_VICTORY
                        )
                );

                assertNull(context.overlay());
            }
        });
    }

    // =====================================================
    // Test 19 - Reject Endless victory in Adventure Mode
    // =====================================================

    @Test
    void shouldRejectEndlessVictoryForAdventureMode()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(adventureGame())) {

                assertThrows(
                        IllegalArgumentException.class,
                        () -> context.show(
                                GameOutcome.ENDLESS_VICTORY
                        )
                );

                assertNull(context.overlay());
            }
        });
    }

    // =====================================================
    // Test 20 - Reject unsupported scene layout
    // =====================================================

    @Test
    void shouldRejectUnsupportedSceneLayout()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Stage stage = new Stage();

            stage.setScene(
                    new Scene(
                            new VBox(),
                            500,
                            500
                    )
            );

            try {

                assertThrows(
                        IllegalStateException.class,
                        () -> GameEndOverlay.show(
                                stage,
                                endlessGame(),
                                GameOutcome.GAME_OVER,
                                "Endless - Normal",
                                () -> {},
                                null,
                                () -> {}
                        )
                );

            } finally {

                stage.close();
            }
        });
    }
}
