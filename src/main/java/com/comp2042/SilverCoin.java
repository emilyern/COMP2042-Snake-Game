package com.comp2042;

import javafx.scene.image.Image;

public class SilverCoin extends Coin {
    private Image image = new Image("resources/views/res/silvercoin.png");

    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, new DefaultRandomSource());
    }

    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle,
                      RandomSource randomSource) {
        super(x, y, snek, obstacle, randomSource);
    }
    public Image getImage() {
        return image;
    }
}