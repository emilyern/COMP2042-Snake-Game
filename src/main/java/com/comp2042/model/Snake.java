
package com.comp2042.model;

import com.comp2042.model.powerup.Coin;

import java.util.ArrayList;

public class Snake {
    private boolean dead = false;
    private GridPoint head;
    private final ArrayList<GridPoint> body =
            new ArrayList<>();

    // R06 - Delegate board geometry and wrapping.
    private final Board board;
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private int snakeDir = 270;

    public Snake(
            int x,
            int y,
            boolean noBorder,
            Obstacle obstacle) {

        // R06 - Replace separate board dimensions
        // with a dedicated Board object.
        this.board = new Board(x, y);
        this.noBorder = noBorder;
        this.obstacle = obstacle;
        head = new GridPoint(
                x / 2,
                y / 2
        );

        body.add(
                new GridPoint(
                        x / 2 + 1,
                        y / 2
                )
        );
    }

    // B09 - Preserve existing movement compatibility.
    public void move(Direction dir) {
        move(dir, null);
    }

    public boolean move(
            Direction dir,
            GridPoint coinPosition) {
        if (dead) {
            return false;
        }

        GridPoint nextHead = head.translate(
                dir.getDx(),
                dir.getDy()
        );

        // R06 - Delegate board-boundary checking.
        if (board.isOutside(nextHead)) {
            if (!ignoreBorders && !noBorder) {
                dead = true;
                return false;
            }

            // R06 - Delegate coordinate wrapping.
            nextHead = board.wrap(nextHead);
        }

        // B08/R06 - Check obstacles after wrapping.
        if (CollisionChecker.hitsObstacle(
                nextHead,
                obstacle.getObstacles()
        )) {

            dead = true;
            return false;
        }

        // B09 - Determine whether the snake will grow.
        boolean collected =
                nextHead.equals(coinPosition);

        // R06 - Delegate self-collision checking.
        if (CollisionChecker.hitsSelf(
                nextHead,
                body,
                collected
        )) {
            dead = true;
            return false;
        }

        // B09 - Remove the tail only when not growing.
        if (!collected) {
            body.remove(0);
        }

        body.add(head);
        head = nextHead;
        snakeDir = dir.getRotation();
        return collected;
    }

    public boolean ateCoin(Coin coin) {
        return ateCoinAt(coin.getPos());
    }

    // B09 - Coin detection remains a pure query.
    boolean ateCoinAt(GridPoint coinPosition) {
        return head.equals(coinPosition);
    }

    public boolean hitSelf() {
        // R06 - Check all currently occupied body positions.
        return CollisionChecker.hitsSelf(
                head,
                body,
                true
        );
    }

    public int getBodyDir(int bodyCount) {

        if (bodyCount == 0) {
            return 0;
        }

        GridPoint current = body.get(bodyCount);
        GridPoint previous = body.get(
                bodyCount - 1
        );

        if (current.y() == previous.y()) {
            return 270;
        }

        return 0;
    }

    public ArrayList<GridPoint> getBody() {
        // R04 - Preserve defensive copying.
        return new ArrayList<>(body);
    }

    public GridPoint getHead() {
        return head;
    }

    public boolean getDead() {
        return dead;
    }

    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    public int getSnakeDir() {
        return snakeDir;
    }
}
