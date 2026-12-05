
package com.comp2042.model;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.save.GameSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public class Snake {

    private boolean dead = false;

    private GridPoint head;

    private final ArrayList<GridPoint> body =
            new ArrayList<>();

    private final Board board;

    private final Obstacle obstacle;

    private final boolean noBorder;

    private boolean ignoreBorders = false;

    // R17 - Descriptive field naming.
    private int headRotation = 270;

    public Snake(
            int width,
            int height,
            boolean noBorder,
            Obstacle obstacle) {

        this.board = new Board(width, height);

        this.noBorder = noBorder;

        this.obstacle = obstacle;

        head = new GridPoint(
                width / 2,
                height / 2
        );

        body.add(
                new GridPoint(
                        width / 2 + 1,
                        height / 2
                )
        );
    }

    // =====================================================
    // Existing movement interfaces
    // =====================================================

    /** Returns all occupied snake cells in head-to-tail order. */
    public List<GridPoint> snapshotBody() {
        ArrayList<GridPoint> positions = new ArrayList<>();
        positions.add(head);
        positions.addAll(body.reversed());
        return List.copyOf(positions);
    }

    /** Restores a validated snapshot; the internal body is tail-to-head. */
    public static Snake restore(GameSnapshot snapshot,
                                Obstacle obstacle) {
        BoardStateRestorer.validateSnakeBody(snapshot);
        var saved = snapshot.snake();
        if (saved.length() < 2 || (long) saved.length() != 2L + snapshot.coinsCollected()) {
            throw new IllegalArgumentException("Invalid saved snake length");
        }
        var config = snapshot.configuration();
        Snake snake = new Snake(config.width(), config.height(), config.noBorder(), obstacle);
        snake.head = saved.head();
        snake.body.clear();
        snake.body.addAll(saved.body().subList(1, saved.length()).reversed());
        Direction facing = saved.keyPressed() ? saved.lastDirection() : saved.direction();
        if (config.width() > 2 && config.height() > 2
                && directionBetween(saved.body().get(1), saved.head(), config.width(), config.height()) != facing) {
            throw new IllegalArgumentException("Saved snake direction does not match its head");
        }
        snake.headRotation = facing.getRotation();
        snake.ignoreBorders(snapshot.isBorderWrappingEnabled());
        return snake;
    }

    /** Resolves adjacent segments, including a segment crossing a wrapped edge. */
    public static Direction directionBetween(GridPoint from, GridPoint to, int width, int height) {
        for (Direction direction : Direction.values()) {
            if (Math.floorMod(from.x() + direction.getDx(), width) == to.x()
                    && Math.floorMod(from.y() + direction.getDy(), height) == to.y()) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Disconnected snake segments");
    }

    public void move(Direction direction) {

        move(direction, null);
    }

    public boolean move(
            Direction direction,
            GridPoint coinPosition) {

        // Preserve existing behaviour when
        // collision protection is not supplied.

        return move(
                direction,
                coinPosition,
                () -> false
        );
    }

    // =====================================================
    // F06 - Shield-aware atomic movement
    // =====================================================

    public boolean move(
            Direction direction,
            GridPoint coinPosition,
            BooleanSupplier collisionProtection) {

        Objects.requireNonNull(
                collisionProtection,
                "Collision protection must not be null"
        );

        // Shield must never revive an already dead snake.

        if (dead) {

            return false;
        }

        GridPoint nextHead =
                resolveDestination(
                        direction,
                        coinPosition
                );

        // F06 - Request protection only when
        // an actual fatal collision is detected.

        if (nextHead == null) {

            dead =
                    !collisionProtection.getAsBoolean();

            // Protected or unprotected collisions
            // must not modify head or body positions.

            return false;
        }

        boolean coinCollected =
                nextHead.equals(coinPosition);

        // B09 - Remove the tail only when
        // the snake is not growing.

        if (!coinCollected) {

            body.remove(0);
        }

        body.add(head);

        head = nextHead;

        headRotation =
                direction.getRotation();

        return coinCollected;
    }

    // =====================================================
    // F06 - Non-mutating movement validation
    // =====================================================

    public boolean canMove(
            Direction direction,
            GridPoint coinPosition) {

        return !dead
                && resolveDestination(
                direction,
                coinPosition
        ) != null;
    }

    private GridPoint resolveDestination(
            Direction direction,
            GridPoint coinPosition) {

        GridPoint nextHead = head.translate(
                direction.getDx(),
                direction.getDy()
        );

        // R06 - Delegate boundary handling to Board.

        if (board.isOutside(nextHead)) {

            if (!ignoreBorders && !noBorder) {

                return null;
            }

            nextHead = board.wrap(nextHead);
        }

        // R06 - Delegate obstacle collision checking.

        if (CollisionChecker.hitsObstacle(
                nextHead,
                obstacle.getObstacles())) {

            return null;
        }

        boolean coinCollected =
                nextHead.equals(coinPosition);

        // R06 - Delegate self-collision checking.

        if (CollisionChecker.hitsSelf(
                nextHead,
                body,
                coinCollected)) {

            return null;
        }

        return nextHead;
    }

    // =====================================================
    // Coin detection
    // =====================================================

    public boolean ateCoin(Coin coin) {

        return ateCoinAt(
                coin.getPos()
        );
    }

    // Preserve the existing regression-test interface.

    boolean ateCoinAt(GridPoint coinPosition) {

        return head.equals(coinPosition);
    }

    // =====================================================
    // Collision queries
    // =====================================================

    public boolean hitSelf() {

        return CollisionChecker.hitsSelf(
                head,
                body,
                true
        );
    }

    // =====================================================
    // Rendering information
    // =====================================================

    public int getBodyDir(int index) {

        if (index == 0) {

            return 0;
        }

        GridPoint currentSegment =
                body.get(index);

        GridPoint previousSegment =
                body.get(index - 1);

        return currentSegment.y()
                == previousSegment.y()
                ? 270
                : 0;
    }

    // R17 - Preserve defensive copying.

    public ArrayList<GridPoint> getBody() {

        return new ArrayList<>(body);
    }

    public GridPoint getHead() {

        return head;
    }

    public boolean getDead() {

        return dead;
    }

    public void ignoreBorders(boolean enabled) {

        this.ignoreBorders = enabled;
    }

    public int getSnakeDir() {

        return headRotation;
    }
}
