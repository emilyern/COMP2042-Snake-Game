package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.powerup.Coin;
import com.comp2042.util.FxTestSupport;

import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F14 - Verifies the gameplay information layout
 * without changing the original board dimensions.
 */
class GameplayBoardPaneTest {

    private static final double TOLERANCE = 0.01;

    // =====================================================
    // Test 1 - Preserve the original canvas dimensions
    // =====================================================

    @Test
    void shouldPreserveOriginalBoardDimensions()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            assertEquals(
                    400.0,
                    canvas.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    400.0,
                    canvas.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 2 - Preserve the original board position
    // =====================================================

    @Test
    void shouldKeepBoardCentred()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            Bounds bounds =
                    canvas.getBoundsInParent();

            assertEquals(
                    160.0,
                    bounds.getMinX(),
                    TOLERANCE
            );

            assertEquals(
                    50.0,
                    bounds.getMinY(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 3 - Place the guide beside the board
    // =====================================================

    @Test
    void shouldDisplayGuideWithoutOverlappingBoard()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            ControlsGuideView guide =
                    findGuide(pane);

            assertTrue(guide.isVisible());

            assertTrue(
                    guide.getBoundsInParent().getMaxX()
                            < canvas.getBoundsInParent().getMinX()
            );

            assertTrue(
                    guide.getBoundsInParent().getMinX()
                            >= 0
            );

            assertEquals(
                    400.0,
                    canvas.getWidth(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 4 - Prevent the guide from increasing pane size
    // =====================================================

    @Test
    void guideShouldNotIncreasePreferredDimensions()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            ControlsGuideView guide =
                    findGuide(pane);

            assertFalse(guide.isManaged());

            assertEquals(
                    400.0,
                    pane.prefWidth(-1),
                    TOLERANCE
            );

            assertEquals(
                    400.0,
                    pane.prefHeight(-1),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 5 - Insufficient horizontal space
    // =====================================================

    @Test
    void shouldHideGuideWhenHorizontalSpaceIsInsufficient()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 500, 500);

            ControlsGuideView guide =
                    findGuide(pane);

            assertFalse(guide.isVisible());

            assertEquals(
                    400.0,
                    canvas.getWidth(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 6 - Restore guide when space becomes available
    // =====================================================

    @Test
    void shouldRestoreGuideWhenAvailableSpaceIncreases()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            ControlsGuideView guide =
                    findGuide(pane);

            assertTrue(guide.isVisible());

            resizeAndLayout(
                    pane,
                    500,
                    500
            );

            assertFalse(guide.isVisible());

            resizeAndLayout(
                    pane,
                    720,
                    500
            );

            assertTrue(guide.isVisible());
        });
    }

    // =====================================================
    // Test 7 - Insufficient vertical space
    // =====================================================

    @Test
    void shouldHideGuideWhenVerticalSpaceIsInsufficient()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 80);

            assertFalse(
                    findGuide(pane).isVisible()
            );

            assertEquals(
                    400.0,
                    canvas.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 8 - Prevent keyboard interference
    // =====================================================

    @Test
    void guideShouldNotInterceptGameplayInput()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            ControlsGuideView guide =
                    new ControlsGuideView();

            assertTrue(
                    guide.isMouseTransparent()
            );

            assertFalse(
                    guide.isFocusTraversable()
            );
        });
    }

    // =====================================================
    // Test 9 - Verify keyboard instructions
    // =====================================================

    @Test
    void shouldDisplayAllRequiredKeyboardControls()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            ControlsGuideView guide =
                    findGuide(pane);

            Set<String> labels =
                    guide.lookupAll(
                                    ".gameplay-guide-title"
                            )
                            .stream()
                            .filter(Label.class::isInstance)
                            .map(Label.class::cast)
                            .map(Label::getText)
                            .collect(Collectors.toSet());

            assertEquals(
                    Set.of(
                            "CONTROLS",
                            "Arrow Keys",
                            "W A S D",
                            "P",
                            "TAB",
                            "F11",
                            "ESC"
                    ),
                    labels
            );
        });
    }

    // =====================================================
    // Test 10 - Preserve overlay compatibility
    // =====================================================

    @Test
    void shouldRemainCompatibleWithStackPaneOverlays()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            Label overlay =
                    new Label("GAME PAUSED");

            pane.getChildren().add(overlay);

            pane.layout();

            assertInstanceOf(
                    StackPane.class,
                    pane
            );

            assertSame(
                    overlay,
                    pane.getChildren().getLast()
            );

            assertEquals(
                    400.0,
                    canvas.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    400.0,
                    canvas.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 11 - Guide responds to canvas scaling
    // =====================================================

    @Test
    void shouldHideGuideWhenBoardExpands()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(canvas);

            layout(pane, 720, 500);

            ControlsGuideView guide =
                    findGuide(pane);

            assertTrue(guide.isVisible());

            // Simulate the existing fullscreen
            // renderer increasing the canvas size.

            canvas.setWidth(600);

            pane.requestLayout();

            pane.layout();

            assertFalse(guide.isVisible());

            assertEquals(
                    600.0,
                    canvas.getWidth(),
                    TOLERANCE
            );

            // Simulate returning to windowed mode.

            canvas.setWidth(400);

            pane.requestLayout();

            pane.layout();

            assertTrue(guide.isVisible());
        });
    }

    // =====================================================
    // Test 12 - Existing GameView scene integration
    // =====================================================

    @Test
    void gameViewShouldRetainOriginalSceneAndBoardSize()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = new Game(
                    GameConfig.defaults()
            );

            Obstacle obstacle =
                    new Obstacle(
                            game.getWidth(),
                            game.getHeight()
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
                    obstacle
            );

            GameView view = new GameView(game);

            Scene scene =
                    view.createScene(snake, coin);

            BorderPane root =
                    assertInstanceOf(
                            BorderPane.class,
                            scene.getRoot()
                    );

            GameplayBoardPane pane =
                    assertInstanceOf(
                            GameplayBoardPane.class,
                            root.getCenter()
                    );

            Canvas canvas =
                    assertInstanceOf(
                            Canvas.class,
                            pane.getChildren().getFirst()
                    );

            double expectedWidth =
                    game.getWidth()
                            * game.getMultiplier();

            double expectedHeight =
                    game.getHeight()
                            * game.getMultiplier();

            assertEquals(
                    expectedWidth,
                    canvas.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    expectedHeight,
                    canvas.getHeight(),
                    TOLERANCE
            );

            assertEquals(
                    expectedWidth
                            + 2 * HudLayoutCalculator.PADDING,
                    scene.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    expectedHeight
                            + HudLayoutCalculator.HUD_HEIGHT
                            + PowerUpHud.HEIGHT
                            + 2 * HudLayoutCalculator.PADDING,
                    scene.getHeight(),
                    TOLERANCE
            );

            // Existing HUD sections remain present.

            assertNotNull(root.getTop());

            assertNotNull(root.getBottom());
        });
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private static void layout(
            GameplayBoardPane pane,
            double width,
            double height) {

        new Scene(pane, width, height);

        pane.applyCss();

        resizeAndLayout(
                pane,
                width,
                height
        );
    }

    private static void resizeAndLayout(
            GameplayBoardPane pane,
            double width,
            double height) {

        pane.resize(width, height);

        pane.requestLayout();

        pane.layout();
    }

    private static ControlsGuideView findGuide(
            GameplayBoardPane pane) {

        return pane.getChildren()
                .stream()
                .filter(ControlsGuideView.class::isInstance)
                .map(ControlsGuideView.class::cast)
                .findFirst()
                .orElseThrow();
    }
}