package com.comp2042.model;

import com.comp2042.model.powerup.Coin;

import java.util.ArrayList;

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

    public void move(Direction direction) {

        move(direction, null);
    }

    public boolean move(
            Direction direction,
            GridPoint coinPosition) {

        if (dead) {

            return false;
        }

        GridPoint nextHead = head.translate(
                direction.getDx(),
                direction.getDy()
        );

        // R06 - Delegate boundary handling to Board.
        if (board.isOutside(nextHead)) {

            if (!ignoreBorders && !noBorder) {

                dead = true;

                return false;
            }

            nextHead = board.wrap(nextHead);
        }

        // R06 - Delegate obstacle collision checking.
        if (CollisionChecker.hitsObstacle(
                nextHead,
                obstacle.getObstacles())) {

            dead = true;

            return false;
        }

        // Determine whether this movement collects a coin.
        boolean coinCollected =
                nextHead.equals(coinPosition);

        // R06 - Delegate self-collision checking.
        if (CollisionChecker.hitsSelf(
                nextHead,
                body,
                coinCollected)) {

            dead = true;

            return false;
        }

        // Remove the tail only when the snake is not growing.
        if (!coinCollected) {

            body.remove(0);
        }

        body.add(head);

        head = nextHead;

        headRotation =
                direction.getRotation();

        return coinCollected;
    }

    public boolean ateCoin(Coin coin) {

        return ateCoinAt(
                coin.getPos()
        );
    }

    // Preserve the existing regression-test interface.
    boolean ateCoinAt(GridPoint coinPosition) {

        return head.equals(coinPosition);
    }

    public boolean hitSelf() {

        return CollisionChecker.hitsSelf(
                head,
                body,
                true
        );
    }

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

    // R17 - Preserve defensive copying of body coordinates.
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

    // Preserve existing rendering interface.
    public int getSnakeDir() {

        return headRotation;
    }
}