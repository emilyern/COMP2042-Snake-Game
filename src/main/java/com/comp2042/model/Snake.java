
package com.comp2042.model;

import com.comp2042.model.powerup.Coin;

import java.util.ArrayList;

public class Snake {

    private boolean dead = false;

    private GridPoint head;

    private final ArrayList<GridPoint> body = new ArrayList<>();

    private final int gx;
    private final int gy;

    private boolean ignoreBorders = false;
    private boolean noBorder;

    private Obstacle obstacle;

    private int snakeDir = 270;

    public Snake(int x, int y, boolean noBorder,
                 Obstacle obstacle) {

        this.obstacle = obstacle;
        this.noBorder = noBorder;

        head = new GridPoint(x / 2, y / 2);

        body.add(new GridPoint(x / 2 + 1, y / 2));

        gx = x;
        gy = y;
    }

    public void move(Direction dir) {
        move(dir, null);
    }

    public boolean move(Direction dir,
                        GridPoint coinPosition) {

        // Prevent movement after death.
        if (dead) {
            return false;
        }

        GridPoint nextHead = head.translate(
                dir.getDx(),
                dir.getDy()
        );

        // Validate boundaries and handle border wrapping.
        if (borderControl(nextHead)) {

            if (!ignoreBorders && !noBorder) {

                dead = true;

                return false;
            }

            nextHead = new GridPoint(
                    Math.floorMod(nextHead.x(), gx),
                    Math.floorMod(nextHead.y(), gy)
            );
        }

        // Validate obstacle collision, including after wrapping.
        if (obstacle.getObstacles().contains(nextHead)) {

            dead = true;

            return false;
        }

        boolean collected = nextHead.equals(coinPosition);

        // The tail is only occupied if the snake is growing.
        int firstOccupiedIndex = collected ? 0 : 1;

        for (int i = firstOccupiedIndex; i < body.size(); i++) {

            if (body.get(i).equals(nextHead)) {

                dead = true;

                return false;
            }
        }

        // Remove the tail during normal movement.
        if (!collected) {
            body.remove(0);
        }

        // Apply movement only after successful validation.
        body.add(head);

        head = nextHead;

        snakeDir = dir.getRotation();

        return collected;
    }

    public int getBodyDir(int bodyCount) {

        if (bodyCount == 0) {

            return 0;

        } else if (body.get(bodyCount).y()
                == body.get(bodyCount - 1).y()) {

            return 270;

        } else {

            return 0;
        }
    }

    public boolean ateCoin(Coin coin) {

        return ateCoinAt(coin.getPos());
    }

    boolean ateCoinAt(GridPoint coinPosition) {

        return head.equals(coinPosition);
    }

    private boolean borderControl(GridPoint position) {

        return position.x() < 0
                || position.y() < 0
                || position.x() >= gx
                || position.y() >= gy;
    }

    public boolean hitSelf() {

        return body.contains(head);
    }

    public ArrayList<GridPoint> getBody() {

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
