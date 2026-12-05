package com.comp2042.view;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;

import com.comp2042.util.FxTestSupport;

import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F14 - Responsive gameplay layout regression tests.
 *
 * Ensures that information guides do not change
 * the original board or scene dimensions.
 */
class ResponsiveGameplayLayoutTest {

    private static final double TOLERANCE = 0.01;

    private static final double BOARD_SIZE = 400.0;

    private static final double WINDOW_WIDTH = 760.0;

    private static final double WINDOW_HEIGHT = 700.0;

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Test 1 - Preserve original scene dimensions
    // =====================================================

    @Test
    void shouldPreserveOriginalSceneDimensions()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            assertEquals(
                    WINDOW_WIDTH,
                    fixture.scene.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    WINDOW_HEIGHT,
                    fixture.scene.getHeight(),
                    TOLERANCE
            );

            assertEquals(
                    BOARD_SIZE,
                    fixture.canvas.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    BOARD_SIZE,
                    fixture.canvas.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 2 - Compare original and new board positions
    // =====================================================

    @Test
    void shouldPreserveOriginalBoardPosition()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            // Original StackPane layout.

            Canvas originalCanvas =
                    new Canvas(
                            BOARD_SIZE,
                            BOARD_SIZE
                    );

            StackPane originalPane =
                    new StackPane(originalCanvas);

            BorderPane originalRoot =
                    createRoot(originalPane);

            new Scene(
                    originalRoot,
                    WINDOW_WIDTH,
                    WINDOW_HEIGHT
            );

            originalRoot.applyCss();

            originalRoot.resize(
                    WINDOW_WIDTH,
                    WINDOW_HEIGHT
            );

            originalRoot.layout();

            Bounds originalBounds =
                    originalCanvas.localToScene(
                            originalCanvas.getBoundsInLocal()
                    );

            // F14 gameplay layout.

            LayoutFixture fixture =
                    createFixture();

            Bounds updatedBounds =
                    fixture.canvas.localToScene(
                            fixture.canvas.getBoundsInLocal()
                    );

            assertEquals(
                    originalBounds.getMinX(),
                    updatedBounds.getMinX(),
                    TOLERANCE
            );

            assertEquals(
                    originalBounds.getMinY(),
                    updatedBounds.getMinY(),
                    TOLERANCE
            );

            assertEquals(
                    originalBounds.getWidth(),
                    updatedBounds.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    originalBounds.getHeight(),
                    updatedBounds.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 3 - Both guides fit inside the normal layout
    // =====================================================

    @Test
    void guidesShouldFitWithoutOverlappingBoard()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            ControlsGuideView controls =
                    findControlsGuide(fixture.pane);

            CoinGuideView coins =
                    findCoinGuide(fixture.pane);

            Bounds boardBounds =
                    fixture.canvas.getBoundsInParent();

            assertTrue(controls.isVisible());

            assertTrue(coins.isVisible());

            assertTrue(
                    controls.getBoundsInParent().getMaxX()
                            < boardBounds.getMinX()
            );

            assertTrue(
                    coins.getBoundsInParent().getMinX()
                            > boardBounds.getMaxX()
            );

            assertInsidePane(
                    controls,
                    fixture.pane
            );

            assertInsidePane(
                    coins,
                    fixture.pane
            );
        });
    }

    // =====================================================
    // Test 4 - Canvas expansion hides guides automatically
    // =====================================================

    @Test
    void shouldHideGuidesWhenCanvasExpands()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            ControlsGuideView controls =
                    findControlsGuide(fixture.pane);

            CoinGuideView coins =
                    findCoinGuide(fixture.pane);

            assertTrue(controls.isVisible());

            assertTrue(coins.isVisible());

            // Simulate canvas scaling performed by
            // the existing fullscreen renderer.

            fixture.canvas.setWidth(620);

            fixture.canvas.setHeight(480);

            // No explicit requestLayout() is needed.
            // The canvas listeners request it.

            fixture.pane.layout();

            assertFalse(controls.isVisible());

            assertFalse(coins.isVisible());

            assertEquals(
                    620.0,
                    fixture.canvas.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    480.0,
                    fixture.canvas.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 5 - Restore guides after canvas size restoration
    // =====================================================

    @Test
    void shouldRestoreGuidesWhenCanvasReturnsToOriginalSize()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            ControlsGuideView controls =
                    findControlsGuide(fixture.pane);

            CoinGuideView coins =
                    findCoinGuide(fixture.pane);

            fixture.canvas.setWidth(620);

            fixture.canvas.setHeight(480);

            fixture.pane.layout();

            assertFalse(controls.isVisible());

            assertFalse(coins.isVisible());

            // Simulate returning to windowed mode.

            fixture.canvas.setWidth(BOARD_SIZE);

            fixture.canvas.setHeight(BOARD_SIZE);

            fixture.pane.layout();

            assertTrue(controls.isVisible());

            assertTrue(coins.isVisible());

            assertEquals(
                    BOARD_SIZE,
                    fixture.canvas.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    BOARD_SIZE,
                    fixture.canvas.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 6 - Repeated fullscreen layout transitions
    // =====================================================

    @Test
    void shouldHandleRepeatedCanvasScaling()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            ControlsGuideView controls =
                    findControlsGuide(fixture.pane);

            CoinGuideView coins =
                    findCoinGuide(fixture.pane);

            for (int index = 0; index < 5; index++) {

                fixture.canvas.setWidth(620);

                fixture.canvas.setHeight(480);

                fixture.pane.layout();

                assertFalse(controls.isVisible());

                assertFalse(coins.isVisible());

                fixture.canvas.setWidth(BOARD_SIZE);

                fixture.canvas.setHeight(BOARD_SIZE);

                fixture.pane.layout();

                assertTrue(controls.isVisible());

                assertTrue(coins.isVisible());
            }

            // The canvas and guides must not be
            // duplicated during layout transitions.

            assertEquals(
                    3,
                    fixture.pane.getChildren().size()
            );

            assertEquals(
                    WINDOW_WIDTH,
                    fixture.scene.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    WINDOW_HEIGHT,
                    fixture.scene.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 7 - Insufficient vertical space
    // =====================================================

    @Test
    void shouldHideGuidesWhenVerticalSpaceIsInsufficient()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas =
                    new Canvas(
                            BOARD_SIZE,
                            BOARD_SIZE
                    );

            GameplayBoardPane pane =
                    new GameplayBoardPane(
                            canvas,
                            createGame()
                    );

            new Scene(
                    pane,
                    720,
                    500
            );

            pane.applyCss();

            pane.resize(
                    720,
                    80
            );

            pane.requestLayout();

            pane.layout();

            assertFalse(
                    findControlsGuide(pane).isVisible()
            );

            assertFalse(
                    findCoinGuide(pane).isVisible()
            );

            // Guide visibility must not affect
            // the canvas dimensions.

            assertEquals(
                    BOARD_SIZE,
                    canvas.getWidth(),
                    TOLERANCE
            );

            assertEquals(
                    BOARD_SIZE,
                    canvas.getHeight(),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 8 - Preserve preferred layout dimensions
    // =====================================================

    @Test
    void guidesShouldNotIncreasePreferredBoardSize()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            ControlsGuideView controls =
                    findControlsGuide(fixture.pane);

            CoinGuideView coins =
                    findCoinGuide(fixture.pane);

            assertFalse(controls.isManaged());

            assertFalse(coins.isManaged());

            assertEquals(
                    BOARD_SIZE,
                    fixture.pane.prefWidth(-1),
                    TOLERANCE
            );

            assertEquals(
                    BOARD_SIZE,
                    fixture.pane.prefHeight(-1),
                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 9 - Preserve gameplay overlay compatibility
    // =====================================================

    @Test
    void shouldPreserveOverlayLayerOrder()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            StackPane overlay =
                    new StackPane(
                            new Label("GAME PAUSED")
                    );

            fixture.pane.getChildren().add(
                    overlay
            );

            fixture.pane.layout();

            assertSame(
                    overlay,
                    fixture.pane.getChildren().getLast()
            );

            fixture.canvas.setWidth(620);

            fixture.pane.layout();

            assertSame(
                    overlay,
                    fixture.pane.getChildren().getLast()
            );

            fixture.canvas.setWidth(BOARD_SIZE);

            fixture.pane.layout();

            assertSame(
                    overlay,
                    fixture.pane.getChildren().getLast()
            );

            fixture.pane.getChildren().remove(
                    overlay
            );

            assertEquals(
                    3,
                    fixture.pane.getChildren().size()
            );
        });
    }

    // =====================================================
    // Test 10 - Prevent interference with gameplay input
    // =====================================================

    @Test
    void guidesShouldNotInterceptGameplayInput()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            ControlsGuideView controls =
                    findControlsGuide(fixture.pane);

            CoinGuideView coins =
                    findCoinGuide(fixture.pane);

            assertTrue(
                    controls.isMouseTransparent()
            );

            assertTrue(
                    coins.isMouseTransparent()
            );

            assertFalse(
                    controls.isFocusTraversable()
            );

            assertFalse(
                    coins.isFocusTraversable()
            );
        });
    }

    // =====================================================
    // Test 11 - Preserve HUD positions
    // =====================================================

    @Test
    void shouldPreserveExistingHudLayout()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LayoutFixture fixture =
                    createFixture();

            Region topHud =
                    (Region) fixture.root.getTop();

            Region bottomHud =
                    (Region) fixture.root.getBottom();

            Bounds originalTopBounds =
                    topHud.getBoundsInParent();

            Bounds originalBottomBounds =
                    bottomHud.getBoundsInParent();

            fixture.canvas.setWidth(620);

            fixture.canvas.setHeight(480);

            fixture.pane.layout();

            fixture.canvas.setWidth(BOARD_SIZE);

            fixture.canvas.setHeight(BOARD_SIZE);

            fixture.pane.layout();

            assertEquals(
                    originalTopBounds,
                    topHud.getBoundsInParent()
            );

            assertEquals(
                    originalBottomBounds,
                    bottomHud.getBoundsInParent()
            );
        });
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private Game createGame() {

        return new Game(
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                )
        );
    }

    private BorderPane createRoot(
            Region centre) {

        BorderPane root =
                new BorderPane();

        root.setPadding(
                new Insets(20)
        );

        Region topHud = new Region();

        topHud.setPrefHeight(70);

        Region bottomHud = new Region();

        bottomHud.setPrefHeight(76);

        root.setTop(topHud);

        root.setCenter(centre);

        root.setBottom(bottomHud);

        return root;
    }

    private LayoutFixture createFixture() {

        Canvas canvas =
                new Canvas(
                        BOARD_SIZE,
                        BOARD_SIZE
                );

        GameplayBoardPane pane =
                new GameplayBoardPane(
                        canvas,
                        createGame()
                );

        BorderPane root =
                createRoot(pane);

        Scene scene = new Scene(
                root,
                WINDOW_WIDTH,
                WINDOW_HEIGHT
        );

        root.applyCss();

        root.resize(
                WINDOW_WIDTH,
                WINDOW_HEIGHT
        );

        root.layout();

        return new LayoutFixture(
                scene,
                root,
                pane,
                canvas
        );
    }

    private ControlsGuideView findControlsGuide(
            GameplayBoardPane pane) {

        return pane.getChildren()
                .stream()
                .filter(ControlsGuideView.class::isInstance)
                .map(ControlsGuideView.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private CoinGuideView findCoinGuide(
            GameplayBoardPane pane) {

        return pane.getChildren()
                .stream()
                .filter(CoinGuideView.class::isInstance)
                .map(CoinGuideView.class::cast)
                .findFirst()
                .orElseThrow();
    }

    private void assertInsidePane(
            Region guide,
            GameplayBoardPane pane) {

        Bounds bounds =
                guide.getBoundsInParent();

        assertTrue(
                bounds.getMinX() >= -TOLERANCE
        );

        assertTrue(
                bounds.getMinY() >= -TOLERANCE
        );

        assertTrue(
                bounds.getMaxX()
                        <= pane.getWidth() + TOLERANCE
        );

        assertTrue(
                bounds.getMaxY()
                        <= pane.getHeight() + TOLERANCE
        );
    }

    private record LayoutFixture(
            Scene scene,
            BorderPane root,
            GameplayBoardPane pane,
            Canvas canvas) {
    }
}