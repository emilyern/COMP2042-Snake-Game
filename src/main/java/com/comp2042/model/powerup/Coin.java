
package com.comp2042.model.powerup;

import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.PlacementFinder;
import com.comp2042.util.RandomSource;

import javafx.scene.image.Image;

import java.util.HashSet;
import java.util.Set;

public class Coin {

    private GridPoint pos;

    private Image image = new Image(
            "resources/views/res/redcoin.png"
    );

    public Coin(int x, int y,
                Snake snake,
                Obstacle obstacle) {

        this(
                x,
                y,
                snake,
                obstacle,
                new DefaultRandomSource()
        );
    }

    public Coin(int x, int y,
                Snake snake,
                Obstacle obstacle,
                RandomSource randomSource) {

        Set<GridPoint> occupied = new HashSet<>(
                snake.getBody()
        );

        occupied.add(snake.getHead());

        occupied.addAll(obstacle.getObstacles());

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

            super("No available position for coin placement");
        }
    }
}
