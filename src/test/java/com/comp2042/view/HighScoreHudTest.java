
package com.comp2042.view;

import com.comp2042.model.AdventureBoardSetup;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.powerup.Coin;

import com.comp2042.persistence.FileLeaderboardRepository;
import com.comp2042.persistence.LeaderboardRepository;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.FxTestSupport;
import com.comp2042.util.RandomSource;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreHudTest {

    private static final Instant TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    private static final LeaderboardCategory NORMAL =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    private static final LeaderboardCategory EASY =
            LeaderboardCategory.endless(
                    Difficulty.EASY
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

        filePath =
                temporaryDirectory.resolve(
                        "leaderboard.tsv"
                );

        service =
                new LeaderboardService(
                        new FileLeaderboardRepository(
                                filePath
                        )
                );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private HighScoreHud createHud() {

        return new HighScoreHud(
                service,
                NORMAL
        );
    }

    private void submit(
            LeaderboardCategory category,
            int score,
            int coins) throws IOException {

        assertTrue(
                service.submit(
                        new CompletedScore(
                                category,
                                score,
                                coins,
                                TIME
                        ),
                        "Player"
                )
        );
    }

    private HBox createScoreContainer() {

        Label scoreLabel =
                new Label("Score: 0");

        scoreLabel.setId("scoreLabel");

        return new HBox(
                15,
                scoreLabel
        );
    }

    // =====================================================
    // Initial high score display
    // =====================================================

    // Test 1

    @Test
    void emptyLeaderboardShouldDisplayZero()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            assertEquals(
                    "Best: 0",
                    hud.getLabel().getText()
            );

            assertFalse(
                    Files.exists(filePath)
            );
        });
    }

    // Test 2

    @Test
    void shouldDisplayPreviouslySavedHighScore()
            throws Exception {

        submit(NORMAL, 150, 20);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            assertEquals(
                    "Best: 150",
                    hud.getLabel().getText()
            );
        });
    }

    // Test 3

    @Test
    void lowerCurrentScoreShouldPreserveSavedBest()
            throws Exception {

        submit(NORMAL, 150, 20);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            hud.update(85);

            assertEquals(
                    "Best: 150",
                    hud.getLabel().getText()
            );
        });
    }

    // Test 4

    @Test
    void equalScoreShouldNotDisplayNewRecordStar()
            throws Exception {

        submit(NORMAL, 150, 20);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            hud.update(150);

            assertEquals(
                    "Best: 150",
                    hud.getLabel().getText()
            );
        });
    }

    // =====================================================
    // New high score
    // =====================================================

    // Test 5

    @Test
    void exceedingSavedBestShouldDisplayStar()
            throws Exception {

        submit(NORMAL, 150, 20);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            hud.update(155);

            assertEquals(
                    "Best: 155 ★",
                    hud.getLabel().getText()
            );

            assertTrue(
                    hud.getLabel()
                            .getTooltip()
                            .getText()
                            .contains("New best score")
            );
        });
    }

    // Test 6

    @Test
    void furtherCollectionsShouldIncreaseDisplayedBest()
            throws Exception {

        submit(NORMAL, 100, 10);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            hud.update(105);

            assertEquals(
                    "Best: 105 ★",
                    hud.getLabel().getText()
            );

            // Gold Coin adds 15 points.

            hud.update(120);

            assertEquals(
                    "Best: 120 ★",
                    hud.getLabel().getText()
            );
        });
    }

    // Test 7

    @Test
    void firstPositiveScoreShouldDisplayNewBest()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            hud.update(5);

            assertEquals(
                    "Best: 5 ★",
                    hud.getLabel().getText()
            );

            assertFalse(
                    Files.exists(filePath)
            );
        });
    }

    // Test 8

    @Test
    void displayingNewBestShouldNotSaveScore()
            throws Exception {

        submit(NORMAL, 100, 10);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            hud.update(200);

            assertEquals(
                    "Best: 200 ★",
                    hud.getLabel().getText()
            );
        });

        assertEquals(
                100,
                service.getHighScore(NORMAL)
        );

        assertEquals(
                1,
                service.getEntries(NORMAL).size()
        );
    }

    // =====================================================
    // Restart behaviour
    // =====================================================

    // Test 9

    @Test
    void restartingWithoutSavingShouldRestoreSavedBest()
            throws Exception {

        submit(NORMAL, 150, 20);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            hud.reload(0);

            hud.update(200);

            assertEquals(
                    "Best: 200 ★",
                    hud.getLabel().getText()
            );

            hud.reload(0);

            assertEquals(
                    "Best: 150",
                    hud.getLabel().getText()
            );
        });
    }

    // Test 10

    @Test
    void restartingAfterSavingShouldLoadNewHighScore()
            throws Exception {

        submit(NORMAL, 150, 20);

        HighScoreHud[] holder =
                new HighScoreHud[1];

        FxTestSupport.runAndWait(() -> {

            holder[0] = createHud();

            holder[0].reload(0);

            holder[0].update(250);

            assertEquals(
                    "Best: 250 ★",
                    holder[0].getLabel().getText()
            );
        });

        submit(NORMAL, 250, 30);

        FxTestSupport.runAndWait(() -> {

            holder[0].reload(0);

            assertEquals(
                    "Best: 250",
                    holder[0].getLabel().getText()
            );
        });
    }

    // =====================================================
    // Category isolation
    // =====================================================

    // Test 11

    @Test
    void endlessDifficultiesShouldUseSeparateHighScores()
            throws Exception {

        submit(NORMAL, 150, 20);

        submit(EASY, 300, 40);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud normalHud =
                    new HighScoreHud(
                            service,
                            NORMAL
                    );

            HighScoreHud easyHud =
                    new HighScoreHud(
                            service,
                            EASY
                    );

            normalHud.reload(0);

            easyHud.reload(0);

            assertEquals(
                    "Best: 150",
                    normalHud.getLabel().getText()
            );

            assertEquals(
                    "Best: 300",
                    easyHud.getLabel().getText()
            );
        });
    }

    // Test 12

    @Test
    void adventureLevelsShouldUseSeparateHighScores()
            throws Exception {

        LeaderboardCategory levelTwo =
                LeaderboardCategory.adventure(2);

        submit(LEVEL_ONE, 100, 10);

        submit(levelTwo, 200, 20);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud first =
                    new HighScoreHud(
                            service,
                            LEVEL_ONE
                    );

            HighScoreHud second =
                    new HighScoreHud(
                            service,
                            levelTwo
                    );

            first.reload(0);

            second.reload(0);

            assertEquals(
                    "Best: 100",
                    first.getLabel().getText()
            );

            assertEquals(
                    "Best: 200",
                    second.getLabel().getText()
            );
        });
    }

    // Test 13

    @Test
    void adventureAndEndlessShouldRemainIndependent()
            throws Exception {

        submit(NORMAL, 500, 50);

        submit(LEVEL_ONE, 100, 10);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud endlessHud =
                    createHud();

            HighScoreHud adventureHud =
                    new HighScoreHud(
                            service,
                            LEVEL_ONE
                    );

            endlessHud.reload(0);

            adventureHud.reload(0);

            assertEquals(
                    "Best: 500",
                    endlessHud.getLabel().getText()
            );

            assertEquals(
                    "Best: 100",
                    adventureHud.getLabel().getText()
            );
        });
    }

    // =====================================================
    // Persistence error handling
    // =====================================================

    // Test 14

    @Test
    void corruptedLeaderboardShouldNotPreventGameplay()
            throws Exception {

        Files.writeString(
                filePath,
                "INVALID_LEADERBOARD\n"
        );

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            assertDoesNotThrow(
                    () -> hud.reload(0)
            );

            assertEquals(
                    "Best: —",
                    hud.getLabel().getText()
            );

            hud.update(50);

            assertEquals(
                    "Best: —",
                    hud.getLabel().getText()
            );
        });

        assertEquals(
                "INVALID_LEADERBOARD\n",
                Files.readString(filePath)
        );
    }

    // Test 15

    @Test
    void reloadingShouldRecoverAfterFileRepair()
            throws Exception {

        Files.writeString(
                filePath,
                "INVALID_LEADERBOARD\n"
        );

        HighScoreHud[] holder =
                new HighScoreHud[1];

        FxTestSupport.runAndWait(() -> {

            holder[0] = createHud();

            holder[0].reload(0);

            assertEquals(
                    "Best: —",
                    holder[0].getLabel().getText()
            );
        });

        Files.delete(filePath);

        submit(NORMAL, 150, 20);

        FxTestSupport.runAndWait(() -> {

            holder[0].reload(0);

            assertEquals(
                    "Best: 150",
                    holder[0].getLabel().getText()
            );
        });
    }

    // =====================================================
    // Performance
    // =====================================================

    // Test 16

    @Test
    void updatingScoreShouldNotRepeatedlyAccessStorage()
            throws Exception {

        AtomicInteger loadCalls =
                new AtomicInteger();

        AtomicInteger saveCalls =
                new AtomicInteger();

        LeaderboardRepository repository =
                new LeaderboardRepository() {

                    @Override
                    public Leaderboard load() {

                        loadCalls.incrementAndGet();

                        return new Leaderboard();
                    }

                    @Override
                    public void save(
                            Leaderboard leaderboard) {

                        saveCalls.incrementAndGet();
                    }
                };

        LeaderboardService testService =
                new LeaderboardService(repository);

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    new HighScoreHud(
                            testService,
                            NORMAL
                    );

            hud.reload(0);

            assertEquals(
                    1,
                    loadCalls.get()
            );

            for (int score = 5;
                 score <= 100;
                 score += 5) {

                hud.update(score);
            }

            assertEquals(
                    1,
                    loadCalls.get()
            );

            assertEquals(
                    0,
                    saveCalls.get()
            );

            assertEquals(
                    "Best: 100 ★",
                    hud.getLabel().getText()
            );

            hud.reload(0);

            assertEquals(
                    2,
                    loadCalls.get()
            );
        });
    }

    // =====================================================
    // HUD layout
    // =====================================================

    // Test 17

    @Test
    void shouldAttachBesideExistingScoreLabel()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HBox container =
                    createScoreContainer();

            Scene scene =
                    new Scene(container);

            HighScoreHud hud =
                    createHud();

            hud.attachTo(scene);

            hud.reload(0);

            assertEquals(
                    2,
                    container.getChildren().size()
            );

            assertEquals(
                    "scoreLabel",
                    container.getChildren()
                            .getFirst()
                            .getId()
            );

            assertSame(
                    hud.getLabel(),
                    container.getChildren()
                            .getLast()
            );

            assertEquals(
                    "highScoreLabel",
                    hud.getLabel().getId()
            );
        });
    }

    // Test 18

    @Test
    void repeatedAttachmentShouldNotDuplicateLabel()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HBox container =
                    createScoreContainer();

            Scene scene =
                    new Scene(container);

            HighScoreHud hud =
                    createHud();

            hud.attachTo(scene);

            hud.attachTo(scene);

            assertEquals(
                    2,
                    container.getChildren().size()
            );
        });
    }

    // Test 19

    @Test
    void highScoreLabelShouldNotInterceptKeyboardFocus()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            assertFalse(
                    hud.getLabel()
                            .isFocusTraversable()
            );
        });
    }

    // Test 20

    @Test
    void missingScoreHudShouldReportInvalidLayout()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Scene scene =
                    new Scene(new StackPane());

            HighScoreHud hud =
                    createHud();

            assertThrows(
                    IllegalStateException.class,
                    () -> hud.attachTo(scene)
            );
        });
    }

    // =====================================================
    // Existing gameplay layout compatibility
    // =====================================================

    // Test 21

    @Test
    void shouldAttachToRealAdventureAndEndlessGameViews()
            throws Exception {

        List<GameConfig> configurations =
                List.of(

                        GameConfig.forEndlessDifficulty(
                                Difficulty.NORMAL
                        ),

                        GameConfig.forAdventureLevel(
                                LevelRepository.getLevel(1)
                        )
                );

        FxTestSupport.runAndWait(() -> {

            for (GameConfig config : configurations) {

                Game game =
                        new Game(config);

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

                Scene scene =
                        gameView.createScene(
                                snake,
                                coin
                        );

                LeaderboardCategory category =
                        config.getLevelConfig()
                                .map(level ->
                                        LeaderboardCategory.adventure(
                                                level.levelNumber()
                                        )
                                )
                                .orElse(NORMAL);

                HighScoreHud hud =
                        new HighScoreHud(
                                service,
                                category
                        );

                hud.attachTo(scene);

                hud.reload(
                        game.getScorePoints()
                );

                if (config.getLevelConfig().isPresent()) {

                    AdventureHud adventureHud =
                            new AdventureHud(game);

                    adventureHud.attachTo(scene);
                }

                assertNotNull(
                        scene.getRoot()
                                .lookup("#scoreLabel")
                );

                assertSame(
                        hud.getLabel(),
                        scene.getRoot()
                                .lookup("#highScoreLabel")
                );

                assertNotNull(
                        scene.getRoot()
                                .lookup("#power-up-hud")
                );

                assertEquals(
                        "Best: 0",
                        hud.getLabel().getText()
                );
            }
        });
    }

    // =====================================================
    // Validation
    // =====================================================

    // Test 22

    @Test
    void shouldRejectNegativeScore()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            assertThrows(
                    IllegalArgumentException.class,
                    () -> hud.reload(-1)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> hud.update(-5)
            );
        });
    }

    // Test 23

    @Test
    void shouldRejectNullDependencies()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new HighScoreHud(
                            null,
                            NORMAL
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new HighScoreHud(
                            service,
                            null
                    )
            );
        });
    }

    // Test 24

    @Test
    void shouldRejectNullScene()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            HighScoreHud hud =
                    createHud();

            assertThrows(
                    NullPointerException.class,
                    () -> hud.attachTo(null)
            );
        });
    }
}
