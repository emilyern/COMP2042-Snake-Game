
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

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;

        this.head = new GridPoint(x / 2, y / 2);
        this.body.add(new GridPoint(x / 2 + 1, y / 2));

        this.gx = x;
        this.gy = y;
    }


    public void move(Direction dir) {

        GridPoint previousHead = head;

        body.add(head);

        snakeDir = dir.getRotation();

        head = head.translate(dir.getDx(), dir.getDy());

        if (borderControl() && (!ignoreBorders && !noBorder)
                || obstacle.getObstacles().contains(head)) {

            head = previousHead;
            dead = true;

        } else if (borderControl() && (ignoreBorders || noBorder)) {

            switch (dir) {

                case UP:
                    head = new GridPoint(head.x(), gy - 1);
                    break;

                case DOWN:
                    head = new GridPoint(head.x(), 0);
                    break;

                case LEFT:
                    head = new GridPoint(gx - 1, head.y());
                    break;

                case RIGHT:
                    head = new GridPoint(0, head.y());
                    break;
            }

            if (obstacle.getObstacles().contains(head)) {
                head = previousHead;
                dead = true;
            }
        }

        if (body.size() > 4
                && hitSelf()
                && !body.get(0).equals(head)) {

            dead = true;
        }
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
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }

        return head.equals(coin.getPos());
    }

    private boolean borderControl() {
        return head.x() < 0 || head.y() < 0
                || head.x() >= gx || head.y() >= gy;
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
