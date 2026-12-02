
package com.comp2042.model;

import com.comp2042.model.powerup.Coin;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;
import javafx.scene.paint.Color;

import java.util.ArrayList;

public class Obstacle {

    private Color color = Color.BLACK;
    private ArrayList<GridPoint> obstacles = new ArrayList<>();
    private int x;
    private int y;

    private final RandomSource randomSource;

    public Obstacle(int x, int y) {
        this(x, y, new DefaultRandomSource());
    }

    public Obstacle(int x, int y, RandomSource randomSource) {
        this.x = x;
        this.y = y;
        this.randomSource = randomSource;
    }



    public void newObstacles(Snake snek, Coin coin, int amount) {

        generateObstacles(snek, coin.getPos(), amount);
    }

    void generateObstacles(Snake snek, GridPoint coinPosition,
                           int amount) {

        if (obstacles.size() > 50) {
            return;
        }

        GridPoint p;

        for (int i = 0; i < amount; i++) {

            do {
                p = new GridPoint(
                        randomSource.nextInt(x),
                        randomSource.nextInt(y)
                );

            } while (coinPosition.equals(p)
                    || snek.getBody().contains(p)
                    || snek.getHead().equals(p)
                    || obstacles.contains(p));

            obstacles.add(p);
        }
    }


    public Color getColor() {
        return color;
    }

    public ArrayList<GridPoint> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
