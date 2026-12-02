
package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import javafx.scene.image.Image;

public class RainbowCoin extends Coin {

    // B21 - Centralised resource loading.
    private Image image = ResourceLoader.loadImage(
            "resources/views/res/rainbowcoin.png"
    );

    public RainbowCoin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle) {

        this(
                x,
                y,
                snek,
                obstacle,
                new DefaultRandomSource()
        );
    }

    public RainbowCoin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle,
            RandomSource randomSource) {

        super(
                x,
                y,
                snek,
                obstacle,
                randomSource
        );
    }

    public double getSpeedBonus() {

        return 5;
    }

    @Override
    public Image getImage() {

        return image;
    }
}
