package com.comp2042.view;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;

import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;

import com.comp2042.util.FxTestSupport;
import com.comp2042.util.ResourceLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F14 - Tests the gameplay information sidebars
 * and dynamic objective presentation.
 */
class GameplayInformationTest {

    private static final double TOLERANCE = 0.01;

    // =====================================================
    // Test 1 - Display every supported coin
    // =====================================================

    @Test
    void shouldDisplayAllSupportedCoins()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            CoinGuideView guide =
                    new CoinGuideView(true);

            new Scene(guide);

            guide.applyCss();

            for (CoinType coin : CoinType.values()) {

                assertNotNull(
                        guide.lookup(
                                "#" + coinId(coin)
                        ),
                        "Missing coin: " + coin
                );
            }

            assertEquals(

                    CoinType.values().length + 1,

                    guide.getChildren().size()
            );
        });
    }

    // =====================================================
    // Test 2 - Display actual coin score values
    // =====================================================

    @Test
    void coinGuideShouldMatchExistingCoinScores()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            CoinGuideView guide =
                    new CoinGuideView(true);

            new Scene(guide);

            guide.applyCss();

            for (CoinType coin : CoinType.values()) {

                String title = text(
                        guide,
                        coinId(coin) + "-title"
                );

                assertTrue(

                        title.contains(
                                "+"
                                        + coin.getPoints()
                                        + " pts"
                        ),

                        "Incorrect score for " + coin
                );
            }
        });
    }

    // =====================================================
    // Test 3 - Reuse the original coin images
    // =====================================================

    @Test
    void shouldReuseOriginalCoinImageResources()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            CoinGuideView guide =
                    new CoinGuideView(true);

            new Scene(guide);

            guide.applyCss();

            for (CoinType coin : CoinType.values()) {

                ImageView image = assertInstanceOf(

                        ImageView.class,

                        guide.lookup(
                                "#"
                                        + coinId(coin)
                                        + "-image"
                        )
                );

                assertNotNull(image.getImage());

                assertFalse(
                        image.getImage().isError()
                );

                assertEquals(

                        ResourceLoader.requireUrl(
                                coin.getImagePath()
                        ).toExternalForm(),

                        image.getImage().getUrl()
                );

                assertTrue(image.isPreserveRatio());
            }
        });
    }

    // =====================================================
    // Test 4 - Use configured power-up durations
    // =====================================================

    @Test
    void shouldDisplayActualPowerUpDurations()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            CoinGuideView guide =
                    new CoinGuideView(true);

            new Scene(guide);

            guide.applyCss();

            assertEffectDuration(
                    guide,
                    CoinType.RAINBOW,
                    PowerUpType.RAINBOW
            );

            assertEffectDuration(
                    guide,
                    CoinType.BLUE,
                    PowerUpType.GHOST
            );

            assertEffectDuration(
                    guide,
                    CoinType.SHIELD,
                    PowerUpType.SHIELD
            );

            assertEffectDuration(
                    guide,
                    CoinType.SLOW_MOTION,
                    PowerUpType.SLOW_MOTION
            );

            long reduction = Math.round(

                    (1.0
                            - PowerUpType
                            .SLOW_MOTION_SPEED_MULTIPLIER)

                            * 100
            );

            assertTrue(

                    text(
                            guide,
                            coinId(CoinType.SLOW_MOTION)
                                    + "-effect"
                    ).contains(
                            reduction + "% slower"
                    )
            );
        });
    }

    // =====================================================
    // Test 5 - Disabled power-ups
    // =====================================================

    @Test
    void shouldOnlyDisplayNormalCoinWhenPowerUpsDisabled()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            CoinGuideView guide =
                    new CoinGuideView(false);

            new Scene(guide);

            guide.applyCss();

            assertNotNull(

                    guide.lookup(
                            "#"
                                    + coinId(CoinType.NORMAL)
                    )
            );

            for (CoinType coin : CoinType.values()) {

                if (coin != CoinType.NORMAL) {

                    assertNull(
                            guide.lookup(
                                    "#" + coinId(coin)
                            )
                    );
                }
            }
        });
    }

    // =====================================================
    // Test 6 - Adventure level objective
    // =====================================================

    @Test
    void shouldDisplayCorrectAdventureObjective()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = adventureGame();

            ObjectiveGuideView objective =
                    new ObjectiveGuideView(game);

            assertEquals(
                    "Level 1",
                    text(objective, "objective-mode")
            );

            assertEquals(

                    "Collect "
                            + game.getObjectiveTarget()
                            + " coins.",

                    text(
                            objective,
                            "objective-description"
                    )
            );

            assertEquals(

                    "Remaining: "
                            + game.getObjectiveTarget(),

                    text(
                            objective,
                            "objective-progress"
                    )
            );
        });
    }

    // =====================================================
    // Test 7 - Coin collection updates objective
    // =====================================================

    @Test
    void shouldUpdateRemainingCoinsAfterCollection()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = adventureGame();

            ObjectiveGuideView objective =
                    new ObjectiveGuideView(game);

            game.incScore();

            game.incScore();

            game.incScore();

            assertTrue(objective.refresh());

            assertEquals(

                    "Remaining: "
                            + (game.getObjectiveTarget() - 3),

                    text(
                            objective,
                            "objective-progress"
                    )
            );

            // No state change means no text update.

            assertFalse(objective.refresh());
        });
    }

    // =====================================================
    // Test 8 - Objective completion
    // =====================================================

    @Test
    void shouldDisplayCompletedObjective()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = adventureGame();

            ObjectiveGuideView objective =
                    new ObjectiveGuideView(game);

            int target =
                    game.getObjectiveTarget();

            for (int index = 0;
                 index < target;
                 index++) {

                game.incScore();
            }

            objective.refresh();

            assertEquals(

                    "Objective complete!",

                    text(
                            objective,
                            "objective-progress"
                    )
            );
        });
    }

    // =====================================================
    // Test 9 - Restart resets the objective
    // =====================================================

    @Test
    void restartShouldRestoreOriginalObjective()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = adventureGame();

            ObjectiveGuideView objective =
                    new ObjectiveGuideView(game);

            game.incScore();

            game.incScore();

            objective.refresh();

            game.resetScore();

            assertTrue(objective.refresh());

            assertEquals(

                    "Remaining: "
                            + game.getObjectiveTarget(),

                    text(
                            objective,
                            "objective-progress"
                    )
            );
        });
    }

    // =====================================================
    // Test 10 - Endless Mode difficulty and objective
    // =====================================================

    @Test
    void shouldDisplayEndlessDifficultyAndSurvivalObjective()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = new Game(

                    GameConfig.forEndlessDifficulty(
                            Difficulty.HARD
                    )
            );

            ObjectiveGuideView objective =
                    new ObjectiveGuideView(game);

            assertEquals(

                    "Endless — Hard",

                    text(
                            objective,
                            "objective-mode"
                    )
            );

            assertTrue(

                    text(
                            objective,
                            "objective-description"
                    ).contains("Survive")
            );

            assertEquals(

                    "Coins: 0",

                    text(
                            objective,
                            "objective-progress"
                    )
            );

            game.incScore();

            objective.refresh();

            assertEquals(

                    "Coins: 1",

                    text(
                            objective,
                            "objective-progress"
                    )
            );
        });
    }

    // =====================================================
    // Test 11 - Effective target changes
    // =====================================================

    @Test
    void shouldReflectEffectiveAdventureTarget()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = new Game(

                    new GameConfig(
                            4,
                            4,
                            true,
                            Difficulty.NORMAL,
                            GameMode.ADVENTURE,
                            10
                    )
            );

            ObjectiveGuideView objective =
                    new ObjectiveGuideView(game);

            // Reduce available board capacity.

            game.decMaxScore(7);

            objective.refresh();

            assertEquals(
                    7,
                    game.getObjectiveTarget()
            );

            assertEquals(

                    "Collect 7 coins.",

                    text(
                            objective,
                            "objective-description"
                    )
            );

            assertEquals(

                    "Remaining: 7",

                    text(
                            objective,
                            "objective-progress"
                    )
            );
        });
    }

    // =====================================================
    // Test 12 - Both sidebars fit without overlapping
    // =====================================================

    @Test
    void shouldDisplayBothGuidesWithoutOverlappingBoard()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(
                            canvas,
                            adventureGame()
                    );

            layout(pane, 720, 500);

            ControlsGuideView controls =
                    controlsGuide(pane);

            CoinGuideView coins =
                    coinGuide(pane);

            assertTrue(controls.isVisible());

            assertTrue(coins.isVisible());

            assertTrue(

                    controls.getBoundsInParent()
                            .getMaxX()

                            < canvas.getBoundsInParent()
                            .getMinX()
            );

            assertTrue(

                    coins.getBoundsInParent()
                            .getMinX()

                            > canvas.getBoundsInParent()
                            .getMaxX()
            );

            assertTrue(

                    coins.getBoundsInParent()
                            .getMaxX()

                            <= pane.getWidth()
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
    // Test 13 - Maintain original preferred dimensions
    // =====================================================

    @Test
    void sidebarsShouldNotIncreaseBoardPreferredSize()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(
                            canvas,
                            adventureGame()
                    );

            layout(pane, 720, 500);

            assertFalse(
                    controlsGuide(pane).isManaged()
            );

            assertFalse(
                    coinGuide(pane).isManaged()
            );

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

            assertEquals(

                    160.0,

                    canvas.getBoundsInParent()
                            .getMinX(),

                    TOLERANCE
            );
        });
    }

    // =====================================================
    // Test 14 - Hide sidebars when space is insufficient
    // =====================================================

    @Test
    void shouldHideBothGuidesWhenSpaceIsInsufficient()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(
                            canvas,
                            adventureGame()
                    );

            layout(pane, 500, 500);

            assertFalse(
                    controlsGuide(pane).isVisible()
            );

            assertFalse(
                    coinGuide(pane).isVisible()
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
    // Test 15 - Restore sidebars when space is available
    // =====================================================

    @Test
    void shouldRestoreBothGuidesWhenSpaceBecomesAvailable()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Canvas canvas = new Canvas(400, 400);

            GameplayBoardPane pane =
                    new GameplayBoardPane(
                            canvas,
                            adventureGame()
                    );

            layout(pane, 500, 500);

            assertFalse(
                    controlsGuide(pane).isVisible()
            );

            assertFalse(
                    coinGuide(pane).isVisible()
            );

            pane.resize(720, 500);

            pane.requestLayout();

            pane.layout();

            assertTrue(
                    controlsGuide(pane).isVisible()
            );

            assertTrue(
                    coinGuide(pane).isVisible()
            );
        });
    }

    // =====================================================
    // Test 16 - Objective refresh through board container
    // =====================================================

    @Test
    void boardPaneShouldRefreshDynamicObjective()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = adventureGame();

            GameplayBoardPane pane =
                    new GameplayBoardPane(
                            new Canvas(400, 400),
                            game
                    );

            layout(pane, 720, 500);

            game.incScore();

            game.incScore();

            pane.refreshObjective();

            assertEquals(

                    "Remaining: "
                            + (game.getObjectiveTarget() - 2),

                    text(
                            pane,
                            "objective-progress"
                    )
            );
        });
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

    private String coinId(CoinType coin) {

        return "coin-guide-"
                + coin.name()
                .toLowerCase(Locale.ROOT);
    }

    private String text(
            Parent parent,
            String id) {

        Label label = assertInstanceOf(

                Label.class,

                parent.lookup("#" + id)
        );

        return label.getText();
    }

    private void assertEffectDuration(
            CoinGuideView guide,
            CoinType coin,
            PowerUpType type) {

        assertTrue(

                text(
                        guide,
                        coinId(coin) + "-effect"
                ).contains(

                        type.getDuration()
                                .toSeconds()
                                + "s"
                )
        );
    }

    private void layout(
            GameplayBoardPane pane,
            double width,
            double height) {

        new Scene(
                pane,
                width,
                height
        );

        pane.applyCss();

        pane.resize(width, height);

        pane.requestLayout();

        pane.layout();
    }

    private ControlsGuideView controlsGuide(
            GameplayBoardPane pane) {

        return pane.getChildren()

                .stream()

                .filter(
                        ControlsGuideView.class::isInstance
                )

                .map(
                        ControlsGuideView.class::cast
                )

                .findFirst()

                .orElseThrow();
    }

    private CoinGuideView coinGuide(
            GameplayBoardPane pane) {

        return pane.getChildren()

                .stream()

                .filter(
                        CoinGuideView.class::isInstance
                )

                .map(
                        CoinGuideView.class::cast
                )

                .findFirst()

                .orElseThrow();
    }
}