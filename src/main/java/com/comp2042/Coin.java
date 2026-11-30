package com.comp2042;

import javafx.scene.image.Image;

import java.util.Random;

public class Coin {
    private GridPoint pos;
    private Image image = new Image("resources/views/res/redcoin.png");

    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        int tx;
        int ty;
        do {
            Random rnd = new Random();

            tx = rnd.nextInt(x);
            ty = rnd.nextInt(y);
            pos = new GridPoint(tx, ty);
        } while (snek.getHead().equals(pos) || snek.getBody().contains(pos) || obstacle.getObstacles().contains(pos));
    }

    public GridPoint getPos() {
        return pos;
    }

    public int getPoints() {
        return 5;
    }

    public Image getImage() {
        return image;
    }
}
