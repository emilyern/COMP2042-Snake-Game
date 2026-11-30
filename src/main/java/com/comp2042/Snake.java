package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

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
    private Image imgInputHead = new Image("resources/views/res/snakehead.png");
    private ImageView imageHead = new ImageView(imgInputHead);
    private Image imgInputBody = new Image("resources/views/res/snakebody.png");
    private ImageView imageBody = new ImageView(imgInputBody);
    private Image imgInputTurn = new Image("resources/views/res/snaketurnleft.png");
    private ImageView imageTurn = new ImageView(imgInputTurn);
    private Image imgInputTail = new Image("resources/views/res/snaketail.png");
    private ImageView imageTail = new ImageView(imgInputTail);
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
        body.add(head);

        snakeDir = dir.getRotation();

        head = head.translate(dir.getDx(), dir.getDy());

        if (borderControl() && (!ignoreBorders && !noBorder)
                || obstacle.getObstacles().contains(head)) {

            head = head.translate(-dir.getDx(), -dir.getDy());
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
        }

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).y() == body.get(bodyCount - 1).y()) {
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

    public ImageView getImageViewHead() {
        return imageHead;
    }

    public ImageView getImageViewBody() {
        return imageBody;
    }

    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    public int getSnakeDir() {
        return snakeDir;
    }

    public ImageView getImageViewTail() {
        return imageTail;
    }
}
