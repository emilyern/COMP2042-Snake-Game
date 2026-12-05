
package com.comp2042.view;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.level.LevelRepository;
import com.comp2042.util.FxTestSupport;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class AdventureHudTest {

    private static final double DELTA = 0.0001;

    @BeforeAll
    static void setUp() throws Exception {

        FxTestSupport.startToolkit();
    }

    private Game createGame(int levelNumber) {

        return new Game(
                GameConfig.forAdventureLevel(
                        LevelRepository.getLevel(levelNumber)
                )
        );
    }

    private Label getLevelLabel(AdventureHud hud) {

        return (Label) hud.getChildren().get(0);
    }

    private Label getObjectiveLabel(AdventureHud hud) {

        return (Label) hud.getChildren().get(1);
    }

    private ProgressBar getProgressBar(AdventureHud hud) {

        return (ProgressBar) hud.getChildren().get(2);
    }

    private void collectCoins(Game game, int count) {

        for (int index = 0; index < count; index++) {

            game.incScore();
        }
    }

    // =====================================================
    // Test 1 - Initial HUD for all five levels
    // =====================================================

    @Test
    void shouldDisplayCorrectInitialLevelInformation()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            for (int levelNumber = 1;
                 levelNumber <= LevelRepository.getLevelCount();
                 levelNumber++) {

                Game game = createGame(levelNumber);

                AdventureHud hud = new AdventureHud(game);

                int target =
                        LevelRepository.getLevel(levelNumber)
                                .coinTarget();

                assertEquals(
                        "LEVEL " + levelNumber,
                        getLevelLabel(hud).getText()
                );

                assertEquals(
                        "Coins: 0 / " + target,
                        getObjectiveLabel(hud).getText()
                );

                assertEquals(
                        0.0,
                        getProgressBar(hud).getProgress(),
                        DELTA
                );

                assertEquals(
                        3,
                        hud.getChildren().size()
                );

                assertTrue(
                        hud.getStyleClass().contains(
                                "adventure-hud"
                        )
                );
            }
        });
    }

    // =====================================================
    // Test 2 - Objective progress updates
    // =====================================================

    @Test
    void shouldUpdateCoinCountAndProgressBar()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = createGame(1);

            AdventureHud hud = new AdventureHud(game);

            for (int count = 1; count <= 10; count++) {

                game.incScore();

                hud.update();

                assertEquals(
                        "Coins: " + count + " / 10",
                        getObjectiveLabel(hud).getText()
                );

                assertEquals(
                        count / 10.0,
                        getProgressBar(hud).getProgress(),
                        DELTA
                );
            }

            assertEquals(
                    1.0,
                    getProgressBar(hud).getProgress(),
                    DELTA
            );

            assertTrue(game.gameWon());
        });
    }

    // =====================================================
    // Test 3 - Restart resets HUD
    // =====================================================

    @Test
    void restartingLevelShouldResetHudProgress()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = createGame(2);

            AdventureHud hud = new AdventureHud(game);

            collectCoins(game, 10);

            hud.update();

            assertEquals(
                    "Coins: 10 / 20",
                    getObjectiveLabel(hud).getText()
            );

            assertEquals(
                    0.5,
                    getProgressBar(hud).getProgress(),
                    DELTA
            );

            game.resetScore();

            hud.update();

            assertEquals(
                    "LEVEL 2",
                    getLevelLabel(hud).getText()
            );

            assertEquals(
                    "Coins: 0 / 20",
                    getObjectiveLabel(hud).getText()
            );

            assertEquals(
                    0.0,
                    getProgressBar(hud).getProgress(),
                    DELTA
            );
        });
    }

    // =====================================================
    // Test 4 - Effective objective and progress limits
    // =====================================================

    @Test
    void shouldDisplayEffectiveObjectiveAndLimitProgress()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game game = createGame(1);

            AdventureHud hud = new AdventureHud(game);

            int boardCapacity =
                    game.getWidth()
                            * game.getHeight()
                            - 2;

            // Simulate reduced board capacity.
            game.decMaxScore(boardCapacity - 5);

            collectCoins(game, 3);

            hud.update();

            assertEquals(
                    "Coins: 3 / 5",
                    getObjectiveLabel(hud).getText()
            );

            assertEquals(
                    0.6,
                    getProgressBar(hud).getProgress(),
                    DELTA
            );

            collectCoins(game, 4);

            hud.update();

            assertEquals(
                    1.0,
                    getProgressBar(hud).getProgress(),
                    DELTA
            );

            // No additional growth space remains.
            game.decMaxScore(boardCapacity);

            hud.update();

            assertEquals(
                    1.0,
                    getProgressBar(hud).getProgress(),
                    DELTA
            );
        });
    }

    // =====================================================
    // Test 5 - Attach to existing gameplay HUD
    // =====================================================

    @Test
    void shouldAttachToExistingGameHud()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            BorderPane root = new BorderPane();

            Label existingScore = new Label("Score: 0");

            HBox gameHud = new HBox(existingScore);

            root.setTop(gameHud);

            Scene scene = new Scene(root);

            AdventureHud adventureHud =
                    new AdventureHud(createGame(1));

            adventureHud.attachTo(scene);

            assertSame(
                    gameHud,
                    adventureHud.getParent()
            );

            assertSame(
                    adventureHud,
                    gameHud.getChildren().getFirst()
            );

            assertSame(
                    existingScore,
                    gameHud.getChildren().get(1)
            );

            assertEquals(
                    2,
                    gameHud.getChildren().size()
            );
        });
    }

    // =====================================================
    // Test 6 - Invalid scene layouts
    // =====================================================

    @Test
    void shouldRejectInvalidGameHudLayouts()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            AdventureHud hud =
                    new AdventureHud(createGame(1));

            Scene invalidRootScene =
                    new Scene(new StackPane());

            assertThrows(
                    IllegalStateException.class,
                    () -> hud.attachTo(invalidRootScene)
            );

            BorderPane rootWithoutHud =
                    new BorderPane();

            Scene missingHudScene =
                    new Scene(rootWithoutHud);

            assertThrows(
                    IllegalStateException.class,
                    () -> hud.attachTo(missingHudScene)
            );

            BorderPane rootWithWrongHud =
                    new BorderPane();

            rootWithWrongHud.setTop(
                    new Label("Invalid HUD")
            );

            Scene invalidHudScene =
                    new Scene(rootWithWrongHud);

            assertThrows(
                    IllegalStateException.class,
                    () -> hud.attachTo(invalidHudScene)
            );
        });
    }

    // =====================================================
    // Test 7 - Prevent duplicate attachment
    // =====================================================

    @Test
    void shouldRejectDuplicateHudAttachment()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            BorderPane root = new BorderPane();

            HBox gameHud = new HBox();

            root.setTop(gameHud);

            Scene scene = new Scene(root);

            AdventureHud adventureHud =
                    new AdventureHud(createGame(1));

            adventureHud.attachTo(scene);

            IllegalStateException exception =
                    assertThrows(
                            IllegalStateException.class,
                            () -> adventureHud.attachTo(scene)
                    );

            assertEquals(
                    "Adventure HUD is already attached",
                    exception.getMessage()
            );

            assertEquals(
                    1,
                    gameHud.getChildren().size()
            );
        });
    }

    // =====================================================
    // Test 8 - Null argument validation
    // =====================================================

    @Test
    void shouldRejectNullArguments()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new AdventureHud(null)
            );

            AdventureHud hud =
                    new AdventureHud(createGame(1));

            assertThrows(
                    NullPointerException.class,
                    () -> hud.attachTo(null)
            );
        });
    }

    // =====================================================
    // Test 9 - Endless Mode must not use Adventure HUD
    // =====================================================

    @Test
    void shouldRejectGameWithoutAdventureLevel()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Game endlessGame = new Game(
                    GameConfig.forEndlessDifficulty(
                            Difficulty.NORMAL
                    )
            );

            assertThrows(
                    NoSuchElementException.class,
                    () -> new AdventureHud(endlessGame)
            );
        });
    }
}
