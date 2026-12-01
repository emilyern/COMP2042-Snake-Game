package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;
import javafx.scene.image.Image;

public class RainbowCoin extends Coin {
    private Image image = new Image("resources/views/res/rainbowcoin.png");

    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, new DefaultRandomSource());
    }

    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle,
                       RandomSource randomSource) {
        super(x, y, snek, obstacle, randomSource);
    }


    public double getSpeedBonus() {
        return 5;
    }

    public Image getImage() {
        return image;
    }
}
