
package com.comp2042.model.powerup;

import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;
import javafx.scene.image.Image;

public class Coin {

    private GridPoint pos;
    private Image image = new Image("resources/views/res/redcoin.png");

    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, new DefaultRandomSource());
    }

    public Coin(int x, int y, Snake snek, Obstacle obstacle,
                RandomSource randomSource) {

        int tx;
        int ty;

        do {
            tx = randomSource.nextInt(x);
            ty = randomSource.nextInt(y);

            pos = new GridPoint(tx, ty);

        } while (snek.getHead().equals(pos)
                || snek.getBody().contains(pos)
                || obstacle.getObstacles().contains(pos));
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
