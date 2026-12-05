
package com.comp2042.view;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;
import com.comp2042.util.FxTestSupport;

import javafx.event.Event;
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

class AdventureWinDialogTest {

    private static final String OVERLAY_ID =
            "adventure-win-overlay";

    @BeforeAll
    static void setUp() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Reusable gameplay scene for overlay testing
    // =====================================================

    private static final class TestContext
            implements AutoCloseable {

        private final Stage stage;

        private final Scene scene;

        private final StackPane board;

        private final Label boardContent;

        private final AtomicInteger selectedLevel =
                new AtomicInteger(-1);

        private final AtomicInteger selectionCalls =
                new AtomicInteger();

        private final AtomicInteger menuCalls =
                new AtomicInteger();

        private TestContext(boolean useBorderPane) {

            stage = new Stage();

            boardContent = new Label("Game Board");

            board = new StackPane(boardContent);

            if (useBorderPane) {

                BorderPane root = new BorderPane();

                root.setCenter(board);

                scene = new Scene(root, 500, 500);

            } else {

                scene = new Scene(board, 500, 500);
            }

            stage.setScene(scene);
        }

        private void showWin(int levelNumber) {

            LevelConfig level =
                    LevelRepository.getLevel(levelNumber);

            AdventureWinDialog.show(
                    stage,
                    level,
                    level.coinTarget(),
                    level.coinTarget() * 5,
                    selectedLevel::set,
                    selectionCalls::incrementAndGet,
                    menuCalls::incrementAndGet
            );

            scene.getRoot().applyCss();

            scene.getRoot().layout();
        }

        private StackPane getOverlay() {

            return board.getChildren()
                    .stream()
                    .filter(node ->
                            OVERLAY_ID.equals(node.getId()))
                    .map(node -> (StackPane) node)
                    .findFirst()
                    .orElse(null);
        }

        private Label findLabel(String styleClass) {

            Node node = getOverlay().lookup(
                    "." + styleClass
            );

            assertInstanceOf(Label.class, node);

            return (Label) node;
        }

        private Button findButton(String text) {

            return getOverlay()
                    .lookupAll(".adventure-win-button")
                    .stream()
                    .filter(node -> node instanceof Button)
                    .map(node -> (Button) node)
                    .filter(button ->
                            text.equals(button.getText()))
                    .findFirst()
                    .orElseThrow();
        }

        private Set<String> getButtonTexts() {

            return getOverlay()
                    .lookupAll(".adventure-win-button")
                    .stream()
                    .filter(node -> node instanceof Button)
                    .map(node -> (Button) node)
                    .map(Button::getText)
                    .collect(Collectors.toSet());
        }

        private Set<String> getStatisticValues() {

            return getOverlay()
                    .lookupAll(".adventure-win-stat-value")
                    .stream()
                    .map(node -> (Label) node)
                    .map(Label::getText)
                    .collect(Collectors.toSet());
        }

        @Override
        public void close() {

            stage.close();
        }
    }

    // =====================================================
    // Test 1 - Standard level victory
    // =====================================================

    @Test
    void shouldDisplayVictoryInsideExistingGameScene()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                context.showWin(1);

                assertNotNull(
                        context.getOverlay()
                );

                assertSame(
                        context.scene,
                        context.stage.getScene()
                );

                assertSame(
                        context.board,
                        context.getOverlay().getParent()
                );

                assertTrue(
                        context.board.getChildren()
                                .contains(context.boardContent)
                );

                assertEquals(
                        "YOU WIN!",
                        context.findLabel(
                                "adventure-win-title"
                        ).getText()
                );

                assertEquals(
                        "Level 1 - Beginner Completed!",
                        context.findLabel(
                                "adventure-win-subtitle"
                        ).getText()
                );

                assertEquals(
                        "Level 2 is unlocked!",
                        context.findLabel(
                                "adventure-win-message"
                        ).getText()
                );

                assertEquals(
                        Set.of("10 / 10", "50"),
                        context.getStatisticValues()
                );

                assertEquals(
                        Set.of(
                                "Next Level",
                                "Replay Level",
                                "Level Selection",
                                "Main Menu"
                        ),
                        context.getButtonTexts()
                );
            }
        });
    }

    // =====================================================
    // Test 2 - Final Adventure completion
    // =====================================================

    @Test
    void finalLevelShouldDisplayAdventureCompletion()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                context.showWin(5);

                assertEquals(
                        "ADVENTURE COMPLETE!",
                        context.findLabel(
                                "adventure-win-title"
                        ).getText()
                );

                assertEquals(
                        "Level 5 - Master Completed!",
                        context.findLabel(
                                "adventure-win-subtitle"
                        ).getText()
                );

                assertEquals(
                        "Congratulations! All levels completed.",
                        context.findLabel(
                                "adventure-win-message"
                        ).getText()
                );

                assertEquals(
                        Set.of("50 / 50", "250"),
                        context.getStatisticValues()
                );

                assertEquals(
                        Set.of(
                                "Replay Level",
                                "Level Selection",
                                "Main Menu"
                        ),
                        context.getButtonTexts()
                );

                assertTrue(
                        context.findButton("Replay Level")
                                .getStyleClass()
                                .contains(
                                        "adventure-win-primary-button"
                                )
                );
            }
        });
    }

    // =====================================================
    // Test 3 - Duplicate overlay prevention
    // =====================================================

    @Test
    void shouldPreventDuplicateVictoryOverlays()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                context.showWin(1);

                StackPane originalOverlay =
                        context.getOverlay();

                context.showWin(1);

                assertSame(
                        originalOverlay,
                        context.getOverlay()
                );

                long overlayCount =
                        context.board.getChildren()
                                .stream()
                                .filter(node ->
                                        OVERLAY_ID.equals(
                                                node.getId()
                                        ))
                                .count();

                assertEquals(1L, overlayCount);

                assertEquals(
                        2,
                        context.board.getChildren().size()
                );
            }
        });
    }

    // =====================================================
    // Test 4 - Next Level navigation
    // =====================================================

    @Test
    void nextLevelButtonShouldStartNextLevel()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                context.showWin(1);

                context.findButton("Next Level").fire();

                assertEquals(
                        2,
                        context.selectedLevel.get()
                );

                assertEquals(
                        0,
                        context.selectionCalls.get()
                );

                assertEquals(
                        0,
                        context.menuCalls.get()
                );

                assertNull(
                        context.getOverlay()
                );
            }
        });
    }

    // =====================================================
    // Test 5 - Replay Level navigation
    // =====================================================

    @Test
    void replayButtonShouldRestartSameLevel()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            for (int levelNumber : new int[]{1, 5}) {

                try (TestContext context =
                             new TestContext(true)) {

                    context.showWin(levelNumber);

                    context.findButton("Replay Level").fire();

                    assertEquals(
                            levelNumber,
                            context.selectedLevel.get()
                    );

                    assertEquals(
                            0,
                            context.selectionCalls.get()
                    );

                    assertEquals(
                            0,
                            context.menuCalls.get()
                    );

                    assertNull(
                            context.getOverlay()
                    );
                }
            }
        });
    }

    // =====================================================
    // Test 6 - Level Selection navigation
    // =====================================================

    @Test
    void levelSelectionButtonShouldRunSelectionAction()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                context.showWin(2);

                context.findButton(
                        "Level Selection"
                ).fire();

                assertEquals(
                        1,
                        context.selectionCalls.get()
                );

                assertEquals(
                        -1,
                        context.selectedLevel.get()
                );

                assertEquals(
                        0,
                        context.menuCalls.get()
                );

                assertNull(
                        context.getOverlay()
                );
            }
        });
    }

    // =====================================================
    // Test 7 - Main Menu navigation
    // =====================================================

    @Test
    void mainMenuButtonShouldRunMainMenuAction()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                context.showWin(3);

                context.findButton("Main Menu").fire();

                assertEquals(
                        1,
                        context.menuCalls.get()
                );

                assertEquals(
                        0,
                        context.selectionCalls.get()
                );

                assertEquals(
                        -1,
                        context.selectedLevel.get()
                );

                assertNull(
                        context.getOverlay()
                );
            }
        });
    }

    // =====================================================
    // Test 8 - Alternative StackPane root
    // =====================================================

    @Test
    void shouldSupportStackPaneSceneRoot()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(false)) {

                context.showWin(1);

                assertNotNull(
                        context.getOverlay()
                );

                assertSame(
                        context.board,
                        context.scene.getRoot()
                );

                assertSame(
                        context.board,
                        context.getOverlay().getParent()
                );
            }
        });
    }

    // =====================================================
    // Test 9 - Invalid gameplay layout
    // =====================================================

    @Test
    void shouldRejectUnsupportedGameplaySceneLayouts()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Stage stage = new Stage();

            try {

                LevelConfig level =
                        LevelRepository.getLevel(1);

                stage.setScene(
                        new Scene(new VBox())
                );

                assertThrows(
                        IllegalStateException.class,
                        () -> AdventureWinDialog.show(
                                stage,
                                level,
                                10,
                                50,
                                number -> {},
                                () -> {},
                                () -> {}
                        )
                );

                BorderPane root =
                        new BorderPane();

                root.setCenter(new Label("Invalid Board"));

                stage.setScene(new Scene(root));

                assertThrows(
                        IllegalStateException.class,
                        () -> AdventureWinDialog.show(
                                stage,
                                level,
                                10,
                                50,
                                number -> {},
                                () -> {},
                                () -> {}
                        )
                );

            } finally {

                stage.close();
            }
        });
    }

    // =====================================================
    // Test 10 - Stylesheet must not be duplicated
    // =====================================================

    @Test
    void shouldLoadVictoryStylesheetOnlyOnce()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                context.showWin(1);

                String stylesheet =
                        AdventureWinDialog.class
                                .getResource(
                                        "/css/adventure-win.css"
                                )
                                .toExternalForm();

                assertTrue(
                        context.scene.getStylesheets()
                                .contains(stylesheet)
                );

                context.findButton("Replay Level").fire();

                context.showWin(1);

                long stylesheetCount =
                        context.scene.getStylesheets()
                                .stream()
                                .filter(stylesheet::equals)
                                .count();

                assertEquals(
                        1L,
                        stylesheetCount
                );
            }
        });
    }

    // =====================================================
    // Test 11 - Keyboard input isolation
    // =====================================================

    @Test
    void victoryOverlayShouldBlockGameplayKeyboardInput()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                AtomicInteger receivedEvents =
                        new AtomicInteger();

                context.scene.addEventHandler(
                        KeyEvent.KEY_PRESSED,
                        event ->
                                receivedEvents.incrementAndGet()
                );

                context.showWin(1);

                KeyCode[] blockedKeys = {

                        KeyCode.P,
                        KeyCode.ESCAPE,
                        KeyCode.TAB,
                        KeyCode.UP,
                        KeyCode.DOWN,
                        KeyCode.LEFT,
                        KeyCode.RIGHT
                };

                for (KeyCode key : blockedKeys) {

                    fireKey(
                            context.board,
                            key,
                            false
                    );
                }

                // Shift + TAB navigation.
                fireKey(
                        context.board,
                        KeyCode.TAB,
                        true
                );

                assertEquals(
                        0,
                        receivedEvents.get()
                );

                // ENTER and SPACE must not be blocked
                // by the victory overlay filter.
                fireKey(
                        context.board,
                        KeyCode.ENTER,
                        false
                );

                fireKey(
                        context.board,
                        KeyCode.SPACE,
                        false
                );

                assertEquals(
                        2,
                        receivedEvents.get()
                );

                assertNotNull(
                        context.getOverlay()
                );

                context.findButton("Replay Level").fire();

                assertNull(
                        context.getOverlay()
                );

                // Gameplay input should be available again.
                fireKey(
                        context.board,
                        KeyCode.P,
                        false
                );

                assertEquals(
                        3,
                        receivedEvents.get()
                );
            }
        });
    }

    // =====================================================
    // Test 12 - Null argument validation
    // =====================================================

    @Test
    void shouldRejectMissingRequiredArguments()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (TestContext context =
                         new TestContext(true)) {

                LevelConfig level =
                        LevelRepository.getLevel(1);

                assertThrows(
                        NullPointerException.class,
                        () -> AdventureWinDialog.show(
                                null,
                                level,
                                10,
                                50,
                                number -> {},
                                () -> {},
                                () -> {}
                        )
                );

                assertThrows(
                        NullPointerException.class,
                        () -> AdventureWinDialog.show(
                                context.stage,
                                null,
                                10,
                                50,
                                number -> {},
                                () -> {},
                                () -> {}
                        )
                );

                assertThrows(
                        NullPointerException.class,
                        () -> AdventureWinDialog.show(
                                context.stage,
                                level,
                                10,
                                50,
                                null,
                                () -> {},
                                () -> {}
                        )
                );

                assertThrows(
                        NullPointerException.class,
                        () -> AdventureWinDialog.show(
                                context.stage,
                                level,
                                10,
                                50,
                                number -> {},
                                null,
                                () -> {}
                        )
                );

                assertThrows(
                        NullPointerException.class,
                        () -> AdventureWinDialog.show(
                                context.stage,
                                level,
                                10,
                                50,
                                number -> {},
                                () -> {},
                                null
                        )
                );
            }
        });
    }

    // =====================================================
    // Helper - Simulate keyboard input
    // =====================================================

    private static void fireKey(
            Node target,
            KeyCode key,
            boolean shiftDown) {

        KeyEvent event = new KeyEvent(
                KeyEvent.KEY_PRESSED,
                "",
                "",
                key,
                shiftDown,
                false,
                false,
                false
        );

        Event.fireEvent(target, event);
    }
}
