
package com.comp2042.model;

import com.comp2042.controller.GameLoop;
import com.comp2042.model.powerup.TimedPowerUpContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ShieldCollisionTest {

    private static final GridPoint FAR_COIN =
            new GridPoint(0, 0);

    private Snake snake;

    private Obstacle obstacle;

    private TimedPowerUpContext context;

    @BeforeEach
    void setUp() {

        obstacle = new Obstacle(5, 5);

        snake = new Snake(
                5,
                5,
                false,
                obstacle
        );

        context = new TimedPowerUpContext(
                () -> 8.0,
                () -> false,
                speed -> {},
                wrapping -> snake.ignoreBorders(
                        wrapping
                ),
                () -> {}
        );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private void moveToLeftBoundary() {

        snake.move(
                Direction.LEFT,
                FAR_COIN
        );

        snake.move(
                Direction.LEFT,
                FAR_COIN
        );

        assertEquals(
                new GridPoint(0, 2),
                snake.getHead()
        );

        assertFalse(
                snake.getDead()
        );
    }

    private boolean protectedMove(
            Direction direction,
            GridPoint coinPosition) {

        return snake.move(
                direction,
                coinPosition,
                context::consumeShield
        );
    }

    // F06 - Use the obstacle modification interface
    // rather than modifying a defensive copy.

    private void placeObstacle(GridPoint position) {

        obstacle.addObstacles(
                List.of(position)
        );

        assertTrue(
                obstacle.getObstacles().contains(position),
                "Test obstacle must exist on the board"
        );
    }

    // =====================================================
    // Wall collision tests
    // =====================================================

    // Test 1 - Preserve original fatal collision.

    @Test
    void wallCollisionWithoutShieldShouldKillSnake() {

        moveToLeftBoundary();

        boolean collected =
                protectedMove(
                        Direction.LEFT,
                        FAR_COIN
                );

        assertFalse(collected);

        assertTrue(
                snake.getDead()
        );
    }

    // Test 2 - Shield protects against wall collision.

    @Test
    void shieldShouldPreventWallCollision() {

        moveToLeftBoundary();

        context.enableShield();

        GridPoint previousHead =
                snake.getHead();

        List<GridPoint> previousBody =
                List.copyOf(
                        snake.getBody()
                );

        int previousRotation =
                snake.getSnakeDir();

        boolean collected =
                protectedMove(
                        Direction.LEFT,
                        FAR_COIN
                );

        assertFalse(collected);

        assertFalse(
                snake.getDead()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertEquals(
                previousBody,
                snake.getBody()
        );

        assertEquals(
                previousRotation,
                snake.getSnakeDir()
        );
    }

    // =====================================================
    // Obstacle collision tests
    // =====================================================

    // Test 3 - Shield protects against obstacles.

    @Test
    void shieldShouldPreventObstacleCollision() {

        GridPoint blockedCell =
                new GridPoint(1, 2);

        // F06 - Correct obstacle placement.

        placeObstacle(blockedCell);

        context.enableShield();

        GridPoint previousHead =
                snake.getHead();

        List<GridPoint> previousBody =
                List.copyOf(
                        snake.getBody()
                );

        int previousRotation =
                snake.getSnakeDir();

        boolean collected =
                protectedMove(
                        Direction.LEFT,
                        FAR_COIN
                );

        assertFalse(collected);

        assertFalse(
                snake.getDead()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertEquals(
                previousBody,
                snake.getBody()
        );

        assertEquals(
                previousRotation,
                snake.getSnakeDir()
        );

        // Protection must not remove the obstacle.

        assertTrue(
                obstacle.getObstacles().contains(
                        blockedCell
                )
        );
    }

    // =====================================================
    // Self-collision tests
    // =====================================================

    // Test 4 - Shield prevents a body collision.

    @Test
    void shieldShouldPreventSelfCollision() {

        // Grow the snake to create a body collision.

        assertTrue(
                snake.move(
                        Direction.LEFT,
                        new GridPoint(1, 2)
                )
        );

        assertTrue(
                snake.move(
                        Direction.UP,
                        new GridPoint(1, 1)
                )
        );

        assertTrue(
                snake.move(
                        Direction.RIGHT,
                        new GridPoint(2, 1)
                )
        );

        assertFalse(
                snake.getDead()
        );

        context.enableShield();

        GridPoint previousHead =
                snake.getHead();

        List<GridPoint> previousBody =
                List.copyOf(
                        snake.getBody()
                );

        int previousRotation =
                snake.getSnakeDir();

        // Moving down would hit the snake's body.

        assertFalse(
                protectedMove(
                        Direction.DOWN,
                        FAR_COIN
                )
        );

        assertFalse(
                snake.getDead()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertEquals(
                previousBody,
                snake.getBody()
        );

        assertEquals(
                previousRotation,
                snake.getSnakeDir()
        );
    }

    // =====================================================
    // Shield consumption and expiration
    // =====================================================

    // Test 5 - Shield protects only once.

    @Test
    void secondFatalCollisionShouldKillSnake() {

        moveToLeftBoundary();

        context.enableShield();

        protectedMove(
                Direction.LEFT,
                FAR_COIN
        );

        assertFalse(
                snake.getDead()
        );

        assertFalse(
                context.isShieldActive()
        );

        protectedMove(
                Direction.LEFT,
                FAR_COIN
        );

        assertTrue(
                snake.getDead()
        );
    }

    // Test 6 - Expired Shield cannot protect.

    @Test
    void expiredShieldShouldNotPreventCollision() {

        moveToLeftBoundary();

        context.enableShield();

        context.advance(
                Duration.ofSeconds(10)
        );

        assertFalse(
                context.isShieldActive()
        );

        protectedMove(
                Direction.LEFT,
                FAR_COIN
        );

        assertTrue(
                snake.getDead()
        );
    }

    // =====================================================
    // Normal movement and collection
    // =====================================================

    // Test 7 - Safe movement does not consume Shield.

    @Test
    void successfulMovementShouldPreserveShield() {

        context.enableShield();

        int initialLength =
                snake.getBody().size();

        boolean collected =
                protectedMove(
                        Direction.LEFT,
                        FAR_COIN
                );

        assertFalse(collected);

        assertFalse(
                snake.getDead()
        );

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                new GridPoint(1, 2),
                snake.getHead()
        );

        assertEquals(
                initialLength,
                snake.getBody().size()
        );
    }

    // Test 8 - Normal coin collection still grows the snake.

    @Test
    void successfulCollectionShouldGrowSnakeAndPreserveShield() {

        context.enableShield();

        int initialLength =
                snake.getBody().size();

        boolean collected =
                protectedMove(
                        Direction.LEFT,
                        new GridPoint(1, 2)
                );

        assertTrue(collected);

        assertFalse(
                snake.getDead()
        );

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                initialLength + 1,
                snake.getBody().size()
        );
    }

    // =====================================================
    // Ghost compatibility
    // =====================================================

    // Test 9 - Successful wrapping is not a collision.

    @Test
    void successfulGhostWrappingShouldPreserveShield() {

        context.enableShield();

        context.enableBorderWrapping();

        moveToLeftBoundary();

        protectedMove(
                Direction.LEFT,
                FAR_COIN
        );

        assertFalse(
                snake.getDead()
        );

        assertEquals(
                new GridPoint(4, 2),
                snake.getHead()
        );

        assertTrue(
                context.isShieldActive()
        );
    }

    // Test 10 - Wrapping into an obstacle consumes Shield.

    @Test
    void shieldShouldProtectAgainstWrappedObstacleCollision() {

        context.enableShield();

        context.enableBorderWrapping();

        GridPoint blockedCell =
                new GridPoint(4, 2);

        // F06 - Correct obstacle placement.

        placeObstacle(blockedCell);

        moveToLeftBoundary();

        GridPoint previousHead =
                snake.getHead();

        List<GridPoint> previousBody =
                List.copyOf(
                        snake.getBody()
                );

        int previousRotation =
                snake.getSnakeDir();

        boolean collected =
                protectedMove(
                        Direction.LEFT,
                        FAR_COIN
                );

        assertFalse(collected);

        assertFalse(
                snake.getDead()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertEquals(
                previousBody,
                snake.getBody()
        );

        assertEquals(
                previousRotation,
                snake.getSnakeDir()
        );

        assertTrue(
                obstacle.getObstacles().contains(
                        blockedCell
                )
        );
    }

    // =====================================================
    // Atomic movement and validation
    // =====================================================

    // Test 11 - Shield cannot revive a dead snake.

    @Test
    void shieldShouldNotReviveDeadSnake() {

        moveToLeftBoundary();

        snake.move(
                Direction.LEFT,
                FAR_COIN
        );

        assertTrue(
                snake.getDead()
        );

        context.enableShield();

        GridPoint previousHead =
                snake.getHead();

        boolean collected =
                protectedMove(
                        Direction.UP,
                        FAR_COIN
                );

        assertFalse(collected);

        assertTrue(
                snake.getDead()
        );

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertTrue(
                context.isShieldActive()
        );
    }

    // Test 12 - Validation does not mutate gameplay state.

    @Test
    void canMoveShouldNotModifySnakeOrConsumeShield() {

        context.enableShield();

        // F06 - Correct obstacle placement.

        placeObstacle(
                new GridPoint(1, 2)
        );

        GridPoint previousHead =
                snake.getHead();

        List<GridPoint> previousBody =
                List.copyOf(
                        snake.getBody()
                );

        int previousRotation =
                snake.getSnakeDir();

        assertFalse(
                snake.canMove(
                        Direction.LEFT,
                        FAR_COIN
                )
        );

        assertTrue(
                snake.canMove(
                        Direction.UP,
                        FAR_COIN
                )
        );

        assertFalse(
                snake.getDead()
        );

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertEquals(
                previousBody,
                snake.getBody()
        );

        assertEquals(
                previousRotation,
                snake.getSnakeDir()
        );
    }

    // Test 13 - Continue safely after Shield absorption.

    @Test
    void snakeShouldContinueMovingAfterProtectedCollision() {

        moveToLeftBoundary();

        context.enableShield();

        protectedMove(
                Direction.LEFT,
                FAR_COIN
        );

        assertFalse(
                snake.getDead()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertTrue(
                snake.canMove(
                        Direction.UP,
                        FAR_COIN
                )
        );

        protectedMove(
                Direction.UP,
                FAR_COIN
        );

        assertFalse(
                snake.getDead()
        );

        assertEquals(
                new GridPoint(0, 1),
                snake.getHead()
        );

        assertEquals(
                Direction.UP.getRotation(),
                snake.getSnakeDir()
        );
    }

    // =====================================================
    // GameLoop integration
    // =====================================================

    // Test 14 - Blocked movement must not award a coin.

    @Test
    void protectedCollisionShouldNotTriggerCoinCollection() {

        GridPoint blockedCell =
                new GridPoint(1, 2);

        // F06 - Correct obstacle placement.

        placeObstacle(blockedCell);

        context.enableShield();

        GridPoint previousHead =
                snake.getHead();

        List<GridPoint> previousBody =
                List.copyOf(
                        snake.getBody()
                );

        AtomicInteger effectCount =
                new AtomicInteger();

        AtomicInteger scoreCount =
                new AtomicInteger();

        AtomicInteger spawnCount =
                new AtomicInteger();

        AtomicInteger completedTicks =
                new AtomicInteger();

        GameLoop loop =
                new GameLoop(

                        snake::getDead,

                        // Deliberately simulate a coin
                        // at a blocked destination to
                        // verify collision priority.

                        () -> protectedMove(
                                Direction.LEFT,
                                blockedCell
                        ),

                        effectCount::incrementAndGet,

                        scoreCount::incrementAndGet,

                        () -> false,

                        spawnCount::incrementAndGet,

                        won -> {

                            assertFalse(won);

                            completedTicks.incrementAndGet();
                        }
                );

        loop.tick();

        assertFalse(
                snake.getDead()
        );

        assertFalse(
                context.isShieldActive()
        );

        assertEquals(
                previousHead,
                snake.getHead()
        );

        assertEquals(
                previousBody,
                snake.getBody()
        );

        assertEquals(
                0,
                effectCount.get()
        );

        assertEquals(
                0,
                scoreCount.get()
        );

        assertEquals(
                0,
                spawnCount.get()
        );

        assertEquals(
                1,
                completedTicks.get()
        );
    }
}
