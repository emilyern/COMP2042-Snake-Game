
package com.comp2042.controller;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinFactory;
import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpSnapshot;
import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.model.powerup.TimedPowerUpContext;

import com.comp2042.util.FxTestSupport;
import com.comp2042.util.RandomSource;

import com.comp2042.view.GameView;
import com.comp2042.view.PowerUpHud;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpGameplayIntegrationTest {

    private static final double EPSILON = 0.000001;

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Game configuration helpers
    // =====================================================

    private static GameConfig adventureConfig() {

        int levelNumber = 1;

        while (true) {

            GameConfig config =
                    GameConfig.forAdventureLevel(
                            LevelRepository.getLevel(
                                    levelNumber
                            )
                    );

            if (new Game(config).isPowerUp()) {

                return config;
            }

            if (LevelRepository.isFinalLevel(
                    levelNumber)) {

                break;
            }

            levelNumber++;
        }

        throw new AssertionError(
                "Adventure must contain a power-up enabled level"
        );
    }

    private static GameConfig endlessConfig() {

        GameConfig normal =
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                );

        if (new Game(normal).isPowerUp()) {

            return normal;
        }

        for (Difficulty difficulty
                : Difficulty.values()) {

            GameConfig config =
                    GameConfig.forEndlessDifficulty(
                            difficulty
                    );

            if (new Game(config).isPowerUp()) {

                return config;
            }
        }

        throw new AssertionError(
                "Endless must contain a power-up enabled difficulty"
        );
    }

    // =====================================================
    // Component integration fixture
    // =====================================================

    private static final class TestSession {

        private final Game game;

        private final Obstacle obstacle;

        private final Snake snake;

        private final Coin coin;

        private final GameView view;

        private final Scene scene;

        private final TimedPowerUpContext context;

        private final PowerUpLifecycle lifecycle;

        private final GameLoop loop;

        private final AtomicLong clock =
                new AtomicLong();

        private Direction direction =
                Direction.LEFT;

        private double effectiveSpeed;

        private int spawnRequests;

        private int completedTicks;

        private TestSession(
                GameConfig config,
                int selectionRoll) {

            game = new Game(config);

            assertTrue(
                    game.isPowerUp()
            );

            obstacle = new Obstacle(
                    game.getWidth(),
                    game.getHeight()
            );

            snake = new Snake(
                    game.getWidth(),
                    game.getHeight(),
                    game.isNoBorder(),
                    obstacle
            );

            // First random request selects the coin type.
            // Subsequent requests select a valid placement.

            AtomicBoolean selectingType =
                    new AtomicBoolean(true);

            RandomSource randomSource = bound -> {

                if (selectingType.getAndSet(false)) {

                    assertEquals(100, bound);

                    return selectionRoll;
                }

                return 0;
            };

            CoinFactory factory =
                    new CoinFactory(randomSource);

            coin = factory.createCoin(
                    game.getWidth(),
                    game.getHeight(),
                    snake,
                    obstacle,
                    game.isPowerUp()
            );

            effectiveSpeed =
                    game.getSpeed();

            context = new TimedPowerUpContext(
                    game::getSpeed,
                    game::isNoBorder,
                    speed -> effectiveSpeed = speed,
                    snake::ignoreBorders,
                    () -> {}
            );

            lifecycle = new PowerUpLifecycle(
                    context,
                    clock::get
            );

            view = new GameView(game);

            scene = view.createScene(
                    snake,
                    coin
            );

            // Integrate the actual gameplay loop,
            // snake, coin effects, score and HUD.

            loop = new GameLoop(

                    () -> snake.getDead()
                            || game.gameWon(),

                    () -> snake.move(
                            direction,
                            coin.getPos(),
                            context::consumeShield
                    ),

                    () -> {

                        lifecycle.advance();

                        coin.applyEffect(context);

                        game.addPoints(
                                coin.getPoints()
                        );
                    },

                    game::incScore,

                    game::gameWon,

                    () -> spawnRequests++,

                    won -> {

                        completedTicks++;

                        if (won || snake.getDead()) {

                            lifecycle.stop();
                        }

                        updatePresentation();
                    }
            );

            lifecycle.resume();

            updatePresentation();
        }

        private void updatePresentation() {

            view.updateScoreLabel();

            view.updatePowerUps(
                    context.snapshot()
            );
        }

        private void advance(Duration duration) {

            clock.addAndGet(
                    duration.toNanos()
            );

            lifecycle.advance();

            updatePresentation();
        }

        private void pause() {

            lifecycle.pause();

            updatePresentation();
        }

        private void resume() {

            lifecycle.resume();

            updatePresentation();
        }

        private void stop() {

            lifecycle.stop();

            updatePresentation();
        }

        private Node card(String identifier) {

            return scene.getRoot().lookup(
                    "#power-up-" + identifier
            );
        }

        private Label countdown(String identifier) {

            return (Label) scene.getRoot().lookup(
                    "#power-up-"
                            + identifier
                            + "-time"
            );
        }

        private ProgressBar progress(
                String identifier) {

            return (ProgressBar) scene.getRoot().lookup(
                    "#power-up-"
                            + identifier
                            + "-progress"
            );
        }

        private Label emptyLabel() {

            return (Label) scene.getRoot().lookup(
                    "#power-up-empty"
            );
        }

        private Label scoreLabel() {

            return (Label) scene.getRoot().lookup(
                    "#scoreLabel"
            );
        }

        private Duration remaining(
                PowerUpType type) {

            return context.snapshot()
                    .find(type)
                    .orElseThrow()
                    .remainingDuration();
        }

        private void step(
                Direction nextDirection) {

            direction = nextDirection;

            int previousTicks =
                    completedTicks;

            loop.tick();

            assertEquals(
                    previousTicks + 1,
                    completedTicks,
                    "Movement tick must complete"
            );

            assertFalse(
                    snake.getDead(),
                    "Test movement must remain collision-free"
            );
        }

        private void moveVerticallyTo(int targetY) {

            while (snake.getHead().y() > targetY) {

                step(Direction.UP);
            }

            while (snake.getHead().y() < targetY) {

                step(Direction.DOWN);
            }
        }

        private void moveHorizontallyTo(int targetX) {

            while (snake.getHead().x() > targetX) {

                step(Direction.LEFT);
            }

            while (snake.getHead().x() < targetX) {

                step(Direction.RIGHT);
            }
        }

        private void collectCoin() {

            GridPoint target =
                    coin.getPos();

            int previousCount =
                    game.getCollectedCoinCount();

            // Avoid reversing directly into the
            // starting snake's body.

            if (target.y() == snake.getHead().y()
                    && target.x() > snake.getHead().x()) {

                if (snake.getHead().y() > 0) {

                    step(Direction.UP);

                } else {

                    step(Direction.DOWN);
                }

                moveHorizontallyTo(
                        target.x()
                );

                moveVerticallyTo(
                        target.y()
                );

            } else {

                moveVerticallyTo(
                        target.y()
                );

                moveHorizontallyTo(
                        target.x()
                );
            }

            assertEquals(
                    target,
                    snake.getHead()
            );

            assertEquals(
                    previousCount + 1,
                    game.getCollectedCoinCount()
            );
        }
    }

    // =====================================================
    // Adventure Mode integration
    // =====================================================

    @Test
    void adventureShieldCollectionShouldUpdateObjectiveAndHud()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            adventureConfig(),
                            88
                    );

            assertEquals(
                    GameMode.ADVENTURE,
                    session.game.getGameMode()
            );

            assertEquals(
                    CoinType.SHIELD,
                    session.coin.getType()
            );

            int initialLength =
                    session.snake.getBody().size();

            session.collectCoin();

            assertEquals(
                    1,
                    session.game.getCollectedCoinCount()
            );

            assertEquals(
                    5,
                    session.game.getScorePoints()
            );

            assertEquals(
                    initialLength + 1,
                    session.snake.getBody().size()
            );

            assertTrue(
                    session.context.isShieldActive()
            );

            assertEquals(
                    Duration.ofSeconds(10),
                    session.remaining(
                            PowerUpType.SHIELD
                    )
            );

            assertEquals(
                    "Score: 5",
                    session.scoreLabel().getText()
            );

            assertEquals(
                    "10.0s",
                    session.countdown("shield").getText()
            );

            assertEquals(
                    1.0,
                    session.progress("shield").getProgress(),
                    EPSILON
            );

            assertEquals(
                    1,
                    session.spawnRequests
            );
        });
    }

    // =====================================================
    // Endless Mode integration
    // =====================================================

    @Test
    void endlessSlowMotionCollectionShouldUpdateSpeedAndHud()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            endlessConfig(),
                            94
                    );

            assertEquals(
                    GameMode.ENDLESS,
                    session.game.getGameMode()
            );

            assertEquals(
                    CoinType.SLOW_MOTION,
                    session.coin.getType()
            );

            session.collectCoin();

            assertEquals(
                    1,
                    session.game.getCollectedCoinCount()
            );

            assertEquals(
                    5,
                    session.game.getScorePoints()
            );

            assertEquals(
                    session.game.getSpeed() * 0.65,
                    session.effectiveSpeed,
                    EPSILON
            );

            assertTrue(
                    session.context.snapshot().isActive(
                            PowerUpType.SLOW_MOTION
                    )
            );

            assertEquals(
                    "8.0s",
                    session.countdown(
                            "slow-motion"
                    ).getText()
            );

            assertNotNull(
                    session.card("slow-motion")
            );
        });
    }

    // =====================================================
    // Original coin behaviour
    // =====================================================

    @Test
    void goldCollectionShouldPreserveShieldAndAwardBonusPoints()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            adventureConfig(),
                            60
                    );

            assertEquals(
                    CoinType.GOLD,
                    session.coin.getType()
            );

            session.context.enableShield();

            session.advance(
                    Duration.ofSeconds(2)
            );

            PowerUpSnapshot before =
                    session.context.snapshot();

            session.collectCoin();

            assertEquals(
                    15,
                    session.game.getScorePoints()
            );

            assertEquals(
                    1,
                    session.game.getCollectedCoinCount()
            );

            assertEquals(
                    before,
                    session.context.snapshot()
            );

            assertEquals(
                    "8.0s",
                    session.countdown("shield").getText()
            );
        });
    }

    @Test
    void normalCollectionShouldPreserveGhost()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            endlessConfig(),
                            0
                    );

            assertEquals(
                    CoinType.NORMAL,
                    session.coin.getType()
            );

            session.context.enableBorderWrapping();

            session.advance(
                    Duration.ofSeconds(2)
            );

            PowerUpSnapshot before =
                    session.context.snapshot();

            session.collectCoin();

            assertEquals(
                    5,
                    session.game.getScorePoints()
            );

            assertEquals(
                    before,
                    session.context.snapshot()
            );

            assertEquals(
                    "6.0s",
                    session.countdown("ghost").getText()
            );

            assertEquals(
                    0.75,
                    session.progress("ghost").getProgress(),
                    EPSILON
            );
        });
    }

    // =====================================================
    // Speed effect replacement
    // =====================================================

    @Test
    void rainbowCollectionShouldReplaceSlowMotion()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            endlessConfig(),
                            70
                    );

            session.context.enableSlowMotion();

            session.updatePresentation();

            assertNotNull(
                    session.card("slow-motion")
            );

            session.collectCoin();

            assertFalse(
                    session.context.snapshot().isActive(
                            PowerUpType.SLOW_MOTION
                    )
            );

            assertTrue(
                    session.context.snapshot().isActive(
                            PowerUpType.RAINBOW
                    )
            );

            assertEquals(
                    session.game.getSpeed()
                            + CoinType.RAINBOW_SPEED_BONUS,
                    session.effectiveSpeed,
                    EPSILON
            );

            assertNull(
                    session.card("slow-motion")
            );

            assertEquals(
                    "6.0s",
                    session.countdown("rainbow").getText()
            );
        });
    }

    @Test
    void slowMotionCollectionShouldReplaceRainbow()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            adventureConfig(),
                            94
                    );

            session.context.addSpeedBonus(
                    CoinType.RAINBOW_SPEED_BONUS
            );

            session.updatePresentation();

            assertNotNull(
                    session.card("rainbow")
            );

            session.collectCoin();

            assertFalse(
                    session.context.snapshot().isActive(
                            PowerUpType.RAINBOW
                    )
            );

            assertTrue(
                    session.context.snapshot().isActive(
                            PowerUpType.SLOW_MOTION
                    )
            );

            assertEquals(
                    session.game.getSpeed() * 0.65,
                    session.effectiveSpeed,
                    EPSILON
            );

            assertNull(
                    session.card("rainbow")
            );

            assertEquals(
                    "8.0s",
                    session.countdown(
                            "slow-motion"
                    ).getText()
            );
        });
    }

    // =====================================================
    // Compatible effects
    // =====================================================

    @Test
    void shieldCollectionShouldPreserveCompatibleEffects()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            adventureConfig(),
                            88
                    );

            session.context.enableBorderWrapping();

            session.context.enableSlowMotion();

            session.advance(
                    Duration.ofSeconds(2)
            );

            session.collectCoin();

            assertEquals(
                    3,
                    session.context.snapshot()
                            .effects().size()
            );

            assertEquals(
                    Duration.ofSeconds(6),
                    session.remaining(
                            PowerUpType.GHOST
                    )
            );

            assertEquals(
                    Duration.ofSeconds(6),
                    session.remaining(
                            PowerUpType.SLOW_MOTION
                    )
            );

            assertEquals(
                    Duration.ofSeconds(10),
                    session.remaining(
                            PowerUpType.SHIELD
                    )
            );

            assertNotNull(
                    session.card("ghost")
            );

            assertNotNull(
                    session.card("slow-motion")
            );

            assertNotNull(
                    session.card("shield")
            );

            assertEquals(
                    "10.0s",
                    session.countdown("shield").getText()
            );
        });
    }

    // =====================================================
    // Effect expiration
    // =====================================================

    @Test
    void expiredSlowMotionShouldRestoreSpeedAndRemoveHudCard()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            endlessConfig(),
                            94
                    );

            session.collectCoin();

            session.advance(
                    Duration.ofSeconds(4)
            );

            assertEquals(
                    "4.0s",
                    session.countdown(
                            "slow-motion"
                    ).getText()
            );

            assertEquals(
                    0.5,
                    session.progress(
                            "slow-motion"
                    ).getProgress(),
                    EPSILON
            );

            session.advance(
                    Duration.ofSeconds(4)
            );

            assertTrue(
                    session.context.snapshot().isEmpty()
            );

            assertEquals(
                    session.game.getSpeed(),
                    session.effectiveSpeed,
                    EPSILON
            );

            assertNull(
                    session.card("slow-motion")
            );

            assertTrue(
                    session.emptyLabel().isVisible()
            );
        });
    }

    @Test
    void expiredShieldShouldDisappearFromHud()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            adventureConfig(),
                            88
                    );

            session.collectCoin();

            session.advance(
                    Duration.ofSeconds(9)
            );

            assertTrue(
                    session.context.isShieldActive()
            );

            assertEquals(
                    "1.0s",
                    session.countdown("shield").getText()
            );

            session.advance(
                    Duration.ofSeconds(1)
            );

            assertFalse(
                    session.context.isShieldActive()
            );

            assertFalse(
                    session.context.consumeShield()
            );

            assertNull(
                    session.card("shield")
            );

            assertTrue(
                    session.emptyLabel().isVisible()
            );
        });
    }

    // =====================================================
    // Pause and resume
    // =====================================================

    @Test
    void pausedGameplayShouldFreezeEffectAndHud()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            endlessConfig(),
                            94
                    );

            session.collectCoin();

            session.advance(
                    Duration.ofSeconds(3)
            );

            session.pause();

            PowerUpSnapshot before =
                    session.context.snapshot();

            assertEquals(
                    "5.0s",
                    session.countdown(
                            "slow-motion"
                    ).getText()
            );

            session.advance(
                    Duration.ofSeconds(30)
            );

            assertEquals(
                    before,
                    session.context.snapshot()
            );

            assertEquals(
                    "5.0s",
                    session.countdown(
                            "slow-motion"
                    ).getText()
            );

            assertEquals(
                    0.625,
                    session.progress(
                            "slow-motion"
                    ).getProgress(),
                    EPSILON
            );

            session.resume();

            session.advance(
                    Duration.ofSeconds(2)
            );

            assertEquals(
                    "3.0s",
                    session.countdown(
                            "slow-motion"
                    ).getText()
            );

            session.advance(
                    Duration.ofSeconds(3)
            );

            assertNull(
                    session.card("slow-motion")
            );

            assertEquals(
                    session.game.getSpeed(),
                    session.effectiveSpeed,
                    EPSILON
            );
        });
    }

    // =====================================================
    // Shield consumption
    // =====================================================

    @Test
    void consumingShieldShouldRemoveOnlyShieldCard()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            adventureConfig(),
                            88
                    );

            session.context.enableBorderWrapping();

            session.context.enableSlowMotion();

            session.collectCoin();

            assertTrue(
                    session.context.consumeShield()
            );

            session.lifecycle.beginShieldRecovery();

            session.updatePresentation();

            assertNull(
                    session.card("shield")
            );

            assertNotNull(
                    session.card("ghost")
            );

            assertNotNull(
                    session.card("slow-motion")
            );

            assertTrue(
                    session.lifecycle.isRecovering()
            );

            assertEquals(
                    Duration.ofMillis(750),
                    session.lifecycle.remainingRecovery()
            );

            session.advance(
                    Duration.ofMillis(750)
            );

            assertFalse(
                    session.lifecycle.isRecovering()
            );

            assertFalse(
                    session.context.isShieldActive()
            );

            assertNotNull(
                    session.card("ghost")
            );

            assertNotNull(
                    session.card("slow-motion")
            );
        });
    }

    // =====================================================
    // Game completion
    // =====================================================

    @Test
    void winningAdventureCollectionShouldClearActiveEffects()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            adventureConfig(),
                            88
                    );

            int target =
                    session.game.getObjectiveTarget();

            // Arrange one remaining coin objective.

            for (int count = 0;
                 count < target - 1;
                 count++) {

                session.game.incScore();
            }

            assertFalse(
                    session.game.gameWon()
            );

            session.context.enableSlowMotion();

            session.context.enableBorderWrapping();

            session.updatePresentation();

            assertNotNull(
                    session.card("slow-motion")
            );

            assertNotNull(
                    session.card("ghost")
            );

            session.collectCoin();

            assertTrue(
                    session.game.gameWon()
            );

            assertEquals(
                    target,
                    session.game.getCollectedCoinCount()
            );

            assertEquals(
                    5,
                    session.game.getScorePoints()
            );

            assertEquals(
                    0,
                    session.spawnRequests
            );

            assertTrue(
                    session.context.snapshot().isEmpty()
            );

            assertFalse(
                    session.lifecycle.isRunning()
            );

            assertNull(
                    session.card("shield")
            );

            assertNull(
                    session.card("slow-motion")
            );

            assertNull(
                    session.card("ghost")
            );

            assertTrue(
                    session.emptyLabel().isVisible()
            );
        });
    }

    // =====================================================
    // Session cleanup
    // =====================================================

    @Test
    void stoppingSessionShouldClearEffectsAndRecovery()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            endlessConfig(),
                            88
                    );

            session.collectCoin();

            session.context.enableSlowMotion();

            session.context.enableBorderWrapping();

            assertTrue(
                    session.context.consumeShield()
            );

            session.lifecycle.beginShieldRecovery();

            session.updatePresentation();

            session.stop();

            assertTrue(
                    session.context.snapshot().isEmpty()
            );

            assertFalse(
                    session.lifecycle.isRunning()
            );

            assertFalse(
                    session.lifecycle.isRecovering()
            );

            assertEquals(
                    Duration.ZERO,
                    session.lifecycle.remainingRecovery()
            );

            assertEquals(
                    session.game.getSpeed(),
                    session.effectiveSpeed,
                    EPSILON
            );

            assertTrue(
                    session.emptyLabel().isVisible()
            );

            assertNull(
                    session.card("shield")
            );

            assertNull(
                    session.card("ghost")
            );

            assertNull(
                    session.card("slow-motion")
            );
        });
    }

    @Test
    void newSessionShouldNotInheritPreviousPowerUps()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession previous =
                    new TestSession(
                            adventureConfig(),
                            88
                    );

            previous.collectCoin();

            previous.context.enableSlowMotion();

            previous.context.enableBorderWrapping();

            previous.updatePresentation();

            previous.stop();

            TestSession next =
                    new TestSession(
                            adventureConfig(),
                            0
                    );

            assertTrue(
                    next.context.snapshot().isEmpty()
            );

            assertFalse(
                    next.lifecycle.isRecovering()
            );

            assertEquals(
                    next.game.getSpeed(),
                    next.effectiveSpeed,
                    EPSILON
            );

            assertEquals(
                    0,
                    next.game.getCollectedCoinCount()
            );

            assertEquals(
                    0,
                    next.game.getScorePoints()
            );

            assertTrue(
                    next.emptyLabel().isVisible()
            );

            assertNull(
                    next.card("shield")
            );

            assertNull(
                    next.card("ghost")
            );

            assertNull(
                    next.card("slow-motion")
            );

            assertNull(
                    next.card("rainbow")
            );
        });
    }

    // =====================================================
    // Gameplay layout integration
    // =====================================================

    @Test
    void gameViewShouldReserveSpaceForPowerUpHud()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            TestSession session =
                    new TestSession(
                            endlessConfig(),
                            88
                    );

            BorderPane root =
                    (BorderPane) session.scene.getRoot();

            assertNotNull(
                    root.getTop()
            );

            assertNotNull(
                    root.getCenter()
            );

            assertNotNull(
                    root.getBottom()
            );

            assertEquals(
                    "power-up-hud",
                    root.getBottom().getId()
            );

            assertEquals(
                    PowerUpHud.HEIGHT,
                    root.getBottom()
                            .prefHeight(-1),
                    EPSILON
            );

            session.collectCoin();

            assertNotNull(
                    session.card("shield")
            );

            assertEquals(
                    PowerUpHud.HEIGHT,
                    root.getBottom()
                            .prefHeight(-1),
                    EPSILON
            );

            session.stop();

            assertEquals(
                    PowerUpHud.HEIGHT,
                    root.getBottom()
                            .prefHeight(-1),
                    EPSILON
            );
        });
    }
}
