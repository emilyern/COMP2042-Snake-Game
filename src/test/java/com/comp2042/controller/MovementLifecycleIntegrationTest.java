package com.comp2042.controller;

import com.comp2042.model.BoardStateRestorer;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;

import com.comp2042.model.save.CoinSnapshot;
import com.comp2042.model.save.GameConfigurationSnapshot;
import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.PowerUpSaveState;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SnakeSnapshot;

import com.comp2042.persistence.FileLeaderboardRepository;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.FxTestSupport;

import com.comp2042.view.GameView;

import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F13 - Integration tests for buffered movement
 * across gameplay lifecycle transitions.
 */
class MovementLifecycleIntegrationTest {

    @TempDir
    Path directory;

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Test fixture construction
    // =====================================================

    private GameSnapshot createSnapshot(
            SnakeSnapshot snake,
            List<GridPoint> obstacles,
            List<PowerUpSaveState> effects,
            long recoveryNanos) {

        GameConfig config =
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                );

        GameConfigurationSnapshot configuration =
                new GameConfigurationSnapshot(
                        GameMode.ENDLESS,
                        config.getWidth(),
                        config.getHeight(),
                        config.isPowerUp(),
                        config.isBorderWrapping(),
                        config.getMovementRate(),
                        config.getDifficultyProfile(),
                        0
                );

        double movementRate =
                config.getMovementRate();

        for (PowerUpSaveState effect : effects) {

            if (effect.type() == PowerUpType.RAINBOW) {

                movementRate +=
                        CoinType.RAINBOW_SPEED_BONUS;

            } else if (effect.type()
                    == PowerUpType.SLOW_MOTION) {

                movementRate *=
                        PowerUpType.SLOW_MOTION_SPEED_MULTIPLIER;
            }
        }

        int target =
                config.getWidth()
                        * config.getHeight()
                        - 2
                        - obstacles.size();

        return new GameSnapshot(

                configuration,

                snake,

                new CoinSnapshot(
                        new GridPoint(10, 10),
                        CoinType.NORMAL
                ),

                obstacles,

                0,

                0,

                target,

                movementRate,

                effects,

                recoveryNanos
        );
    }

    private SnakeSnapshot initialSnake() {

        return new SnakeSnapshot(
                List.of(
                        new GridPoint(5, 5),
                        new GridPoint(6, 5)
                ),
                Direction.LEFT,
                Direction.LEFT,
                false
        );
    }

    private SnakeSnapshot bufferedSnake() {

        return new SnakeSnapshot(
                List.of(
                        new GridPoint(5, 5),
                        new GridPoint(6, 5)
                ),
                Direction.UP,
                Direction.LEFT,
                true,
                Direction.RIGHT
        );
    }

    private PowerUpSaveState activeEffect(
            PowerUpType type) {

        return new PowerUpSaveState(
                type,
                type.getDuration().toNanos()
        );
    }

    // =====================================================
    // Test 1 - Pause preserves buffered movement
    // =====================================================

    @Test
    void pauseShouldPreserveBothBufferedDirections()
            throws Exception {

        GameSnapshot initial =
                createSnapshot(
                        initialSnake(),
                        List.of(),
                        List.of(),
                        0L
                );

        FxTestSupport.runAndWait(() -> {

            try (TestSession session =
                         new TestSession(initial)) {

                session.togglePause();

                // Queue two valid consecutive turns.

                session.press(KeyCode.W);

                session.press(KeyCode.RIGHT);

                session.togglePause();

                GameSnapshot paused =
                        session.capture();

                assertEquals(
                        Direction.UP,
                        paused.snake().direction()
                );

                assertEquals(
                        Direction.LEFT,
                        paused.snake().lastDirection()
                );

                assertEquals(
                        Direction.RIGHT,
                        paused.snake()
                                .secondPendingDirection()
                );

                assertTrue(
                        paused.snake().keyPressed()
                );

                // Additional inputs while paused
                // must not alter the saved direction state.

                session.press(KeyCode.DOWN);

                session.press(KeyCode.A);

                session.press(KeyCode.W);

                // Even if a tick is requested,
                // paused gameplay must not move.

                session.tick();

                session.tick();

                assertEquals(
                        paused,
                        session.capture()
                );

                assertEquals(
                        new GridPoint(5, 5),
                        session.snake.getHead()
                );

                // Resume and consume the first direction.

                session.togglePause();

                session.tick();

                assertEquals(
                        new GridPoint(5, 4),
                        session.snake.getHead()
                );

                // Consume the second direction.

                session.tick();

                assertEquals(
                        new GridPoint(6, 4),
                        session.snake.getHead()
                );

                session.togglePause();

                GameSnapshot resumed =
                        session.capture();

                assertFalse(
                        resumed.snake().keyPressed()
                );

                assertNull(
                        resumed.snake()
                                .secondPendingDirection()
                );

                assertEquals(
                        Direction.RIGHT,
                        resumed.snake().direction()
                );
            }
        });
    }

    // =====================================================
    // Test 2 - Restart clears the entire movement buffer
    // =====================================================

    @Test
    void restartShouldClearBothPendingDirections()
            throws Exception {

        GameSnapshot initial =
                createSnapshot(
                        bufferedSnake(),
                        List.of(),
                        List.of(),
                        0L
                );

        FxTestSupport.runAndWait(() -> {

            try (TestSession session =
                         new TestSession(initial)) {

                UUID previousSession =
                        session.controller.getSessionId();

                GameSnapshot beforeReset =
                        session.capture();

                assertTrue(
                        beforeReset.snake().keyPressed()
                );

                assertEquals(
                        Direction.RIGHT,
                        beforeReset.snake()
                                .secondPendingDirection()
                );

                // Restart through the actual keyboard handler.

                session.press(KeyCode.TAB);

                assertNotEquals(
                        previousSession,
                        session.controller.getSessionId()
                );

                // Start the new gameplay session
                // without queueing a direction change.

                session.press(KeyCode.LEFT);

                session.togglePause();

                GameSnapshot restarted =
                        session.capture();

                assertEquals(
                        Direction.LEFT,
                        restarted.snake().direction()
                );

                assertEquals(
                        Direction.LEFT,
                        restarted.snake().lastDirection()
                );

                assertFalse(
                        restarted.snake().keyPressed()
                );

                assertNull(
                        restarted.snake()
                                .secondPendingDirection()
                );

                assertEquals(0, restarted.score());

                assertEquals(
                        0,
                        restarted.coinsCollected()
                );

                assertEquals(
                        2,
                        restarted.snakeLength()
                );

                assertTrue(
                        restarted.activePowerUps().isEmpty()
                );
            }
        });
    }

    // =====================================================
    // Test 3 - Shield collision clears unsafe turns
    // =====================================================

    @Test
    void shieldCollisionShouldClearBothPendingDirections()
            throws Exception {

        GameSnapshot initial =
                createSnapshot(

                        bufferedSnake(),

                        // Obstacle blocks the first queued
                        // upward movement.

                        List.of(
                                new GridPoint(5, 4)
                        ),

                        List.of(
                                activeEffect(
                                        PowerUpType.SHIELD
                                )
                        ),

                        0L
                );

        FxTestSupport.runAndWait(() -> {

            try (TestSession session =
                         new TestSession(initial)) {

                assertTrue(
                        session.capture()
                                .hasActivePowerUp(
                                        PowerUpType.SHIELD
                                )
                );

                // Resume and attempt the blocked movement.

                session.togglePause();

                session.tick();

                assertFalse(
                        session.snake.getDead(),
                        "Shield should protect the snake"
                );

                assertEquals(
                        initial.snake().body(),
                        session.snake.snapshotBody(),
                        "Protected collision must not move the snake"
                );

                session.togglePause();

                GameSnapshot afterCollision =
                        session.capture();

                assertFalse(
                        afterCollision.hasActivePowerUp(
                                PowerUpType.SHIELD
                        )
                );

                assertFalse(
                        afterCollision.snake().keyPressed()
                );

                assertNull(
                        afterCollision.snake()
                                .secondPendingDirection()
                );

                assertEquals(
                        Direction.LEFT,
                        afterCollision.snake().direction()
                );

                assertEquals(
                        Direction.LEFT,
                        afterCollision.snake().lastDirection()
                );

                assertEquals(
                        0,
                        afterCollision.coinsCollected()
                );
            }
        });
    }

    // =====================================================
    // Test 4 - Pause during shield recovery
    // =====================================================

    @Test
    void pausedShieldRecoveryShouldPreserveQueuedInputs()
            throws Exception {

        long recoveryNanos = 750_000_000L;

        GameSnapshot initial =
                createSnapshot(
                        bufferedSnake(),
                        List.of(),
                        List.of(),
                        recoveryNanos
                );

        FxTestSupport.runAndWait(() -> {

            try (TestSession session =
                         new TestSession(initial)) {

                GameSnapshot before =
                        session.capture();

                assertTrue(
                        before.isShieldRecovering()
                );

                assertEquals(
                        recoveryNanos,
                        before.shieldRecoveryNanos()
                );

                // Attempt movement while the restored
                // session is still paused.

                session.press(KeyCode.S);

                session.press(KeyCode.A);

                session.tick();

                session.tick();

                session.tick();

                GameSnapshot after =
                        session.capture();

                assertEquals(
                        before,
                        after
                );

                assertEquals(
                        Direction.UP,
                        after.snake().direction()
                );

                assertEquals(
                        Direction.RIGHT,
                        after.snake()
                                .secondPendingDirection()
                );

                assertEquals(
                        recoveryNanos,
                        after.shieldRecoveryNanos()
                );
            }
        });
    }

    // =====================================================
    // Tests 5 and 6 - Speed-changing power-ups
    // =====================================================

    @ParameterizedTest
    @EnumSource(
            value = PowerUpType.class,
            names = {
                    "RAINBOW",
                    "SLOW_MOTION"
            }
    )
    void speedPowerUpsShouldPreserveFifoMovement(
            PowerUpType type) throws Exception {

        GameSnapshot initial =
                createSnapshot(
                        bufferedSnake(),
                        List.of(),
                        List.of(activeEffect(type)),
                        0L
                );

        FxTestSupport.runAndWait(() -> {

            try (TestSession session =
                         new TestSession(initial)) {

                GameSnapshot restored =
                        session.capture();

                assertTrue(
                        restored.hasActivePowerUp(type)
                );

                assertEquals(
                        initial.movementRate(),
                        restored.movementRate(),
                        0.000001
                );

                session.togglePause();

                // First queued turn must move UP,
                // regardless of the current speed.

                session.tick();

                assertEquals(
                        new GridPoint(5, 4),
                        session.snake.getHead()
                );

                // Second queued turn must move RIGHT.

                session.tick();

                assertEquals(
                        new GridPoint(6, 4),
                        session.snake.getHead()
                );

                assertFalse(
                        session.snake.getDead()
                );

                session.togglePause();

                GameSnapshot result =
                        session.capture();

                assertFalse(
                        result.snake().keyPressed()
                );

                assertNull(
                        result.snake()
                                .secondPendingDirection()
                );

                assertEquals(
                        Direction.RIGHT,
                        result.snake().direction()
                );
            }
        });
    }

    // =====================================================
    // Test 7 - Ghost border wrapping
    // =====================================================

    @Test
    void ghostWrappingShouldPreserveBufferedMovement()
            throws Exception {

        SnakeSnapshot snake =
                new SnakeSnapshot(
                        List.of(
                                new GridPoint(0, 5),
                                new GridPoint(1, 5)
                        ),
                        Direction.LEFT,
                        Direction.LEFT,
                        false
                );

        GameSnapshot initial =
                createSnapshot(
                        snake,
                        List.of(),
                        List.of(
                                activeEffect(
                                        PowerUpType.GHOST
                                )
                        ),
                        0L
                );

        FxTestSupport.runAndWait(() -> {

            try (TestSession session =
                         new TestSession(initial)) {

                session.togglePause();

                // Move left across the board boundary.

                session.tick();

                int rightEdge =
                        initial.configuration().width() - 1;

                assertEquals(
                        new GridPoint(rightEdge, 5),
                        session.snake.getHead()
                );

                assertFalse(
                        session.snake.getDead()
                );

                // Queue two consecutive turns.

                session.press(KeyCode.W);

                session.press(KeyCode.D);

                session.tick();

                assertEquals(
                        new GridPoint(rightEdge, 4),
                        session.snake.getHead()
                );

                // Move right across the opposite boundary.

                session.tick();

                assertEquals(
                        new GridPoint(0, 4),
                        session.snake.getHead()
                );

                assertFalse(
                        session.snake.getDead()
                );

                session.togglePause();

                GameSnapshot result =
                        session.capture();

                assertFalse(
                        result.snake().keyPressed()
                );

                assertNull(
                        result.snake()
                                .secondPendingDirection()
                );
            }
        });
    }

    // =====================================================
    // Real gameplay integration fixture
    // =====================================================

    private final class TestSession
            implements AutoCloseable {

        private final Stage stage;

        private final Scene scene;

        private final Snake snake;

        private final GameController controller;

        private TestSession(GameSnapshot snapshot) {

            var random =
                    new DefaultRandomSource();

            GameConfig config =
                    BoardStateRestorer
                            .restoreConfiguration(
                                    snapshot.configuration()
                            );

            Game game = new Game(config);

            Obstacle obstacles =
                    BoardStateRestorer.restoreObstacles(
                            snapshot,
                            random
                    );

            game.restoreScore(snapshot);

            snake = Snake.restore(
                    snapshot,
                    obstacles
            );

            Coin coin =
                    new Coin(snapshot.coin());

            GameView view =
                    new GameView(game);

            stage = new Stage();

            LeaderboardService leaderboard =
                    new LeaderboardService(
                            new FileLeaderboardRepository(
                                    directory.resolve(
                                            "leaderboard.tsv"
                                    )
                            )
                    );

            controller =
                    new GameController(
                            snake,
                            coin,
                            game,
                            view,
                            obstacles,
                            stage,
                            random,
                            stage::close,
                            leaderboard,
                            Clock.systemUTC()
                    );

            scene =
                    view.createScene(
                            snake,
                            coin
                    );

            scene.setOnKeyPressed(
                    controller::handle
            );

            controller.installPauseControls(scene);

            SavedGame saved =
                    new SavedGame(
                            UUID.randomUUID(),
                            Instant.now(),
                            snapshot
                    );

            controller.restorePausedSession(saved);

            stage.setScene(scene);

            stage.show();
        }

        private void press(KeyCode keyCode) {

            controller.handle(
                    createKeyEvent(
                            KeyEvent.KEY_PRESSED,
                            keyCode
                    )
            );
        }

        private void togglePause() {

            Event.fireEvent(
                    scene,
                    createKeyEvent(
                            KeyEvent.KEY_PRESSED,
                            KeyCode.P
                    )
            );

            Event.fireEvent(
                    scene,
                    createKeyEvent(
                            KeyEvent.KEY_RELEASED,
                            KeyCode.P
                    )
            );
        }

        private KeyEvent createKeyEvent(
                javafx.event.EventType<KeyEvent> type,
                KeyCode keyCode) {

            return new KeyEvent(
                    type,
                    "",
                    "",
                    keyCode,
                    false,
                    false,
                    false,
                    false
            );
        }

        private GameSnapshot capture() {

            return controller.captureSaveSnapshot();
        }

        /**
         * Executes one real gameplay tick.
         *
         * Reflection avoids exposing private gameplay
         * methods solely for testing purposes.
         */
        private void tick() {

            try {

                Method method =
                        GameController.class
                                .getDeclaredMethod(
                                        "runMovementTick"
                                );

                method.setAccessible(true);

                method.invoke(controller);

            } catch (ReflectiveOperationException exception) {

                throw new AssertionError(
                        "Unable to execute gameplay tick",
                        exception
                );
            }
        }

        @Override
        public void close() {

            stage.close();
        }
    }
}