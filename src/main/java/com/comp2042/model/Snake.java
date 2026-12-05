
package com.comp2042.model;

import com.comp2042.model.powerup.Coin;

import java.util.ArrayList;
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
