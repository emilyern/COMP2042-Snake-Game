
package com.comp2042.model.powerup;

import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.PlacementFinder;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import javafx.scene.image.Image;

import java.util.HashSet;
import java.util.Set;

public class Coin {

    private GridPoint pos;

    // B21 - Centralised resource loading.
    private Image image = ResourceLoader.loadImage(
            "resources/views/res/redcoin.png"
    );

    public Coin(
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

    public Coin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle,
            RandomSource randomSource) {

        // B10 - Collect occupied board positions.
        Set<GridPoint> occupied = new HashSet<>(
                snek.getBody()
        );

        occupied.add(
                snek.getHead()
        );

        occupied.addAll(
                obstacle.getObstacles()
        );

        // B10 - Prevent unbounded placement loops.
        pos = PlacementFinder.findAvailablePosition(
                x,
                y,
                occupied,
                randomSource
        ).orElseThrow(
                NoAvailablePositionException::new
        );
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

    public static final class NoAvailablePositionException
            extends IllegalStateException {

        private NoAvailablePositionException() {

            super("No available position for a new coin");
        }
    }
}
