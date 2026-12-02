
package com.comp2042.model;

import com.comp2042.model.powerup.Coin;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.PlacementFinder;
import com.comp2042.util.RandomSource;

import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class Obstacle {

    private static final int MAX_OBSTACLES = 50;

    private final Color color = Color.BLACK;

    private final ArrayList<GridPoint> obstacles =
            new ArrayList<>();

    private final int x;
    private final int y;

    private final RandomSource randomSource;

    public Obstacle(int x, int y) {

        this(x, y, new DefaultRandomSource());
    }

    public Obstacle(int x, int y,
                    RandomSource randomSource) {

        this.x = x;
        this.y = y;
        this.randomSource = randomSource;
    }

    public void newObstacles(
            Snake snek,
            Coin coin,
            int amount) {

        generateObstacles(
                snek,
                coin.getPos(),
                amount
        );
    }

    void generateObstacles(
            Snake snek,
            GridPoint coinPosition,
            int amount) {

        // Calculate remaining obstacle capacity.
        int remainingCapacity =
                MAX_OBSTACLES - obstacles.size();

        int allowedAmount = Math.min(
                amount,
                remainingCapacity
        );

        // Stop if no additional obstacles are permitted.
        if (allowedAmount <= 0) {

            return;
        }

        // Collect all occupied board positions.
        Set<GridPoint> occupied = new HashSet<>(
                snek.getBody()
        );

        occupied.add(snek.getHead());

        occupied.add(coinPosition);

        occupied.addAll(obstacles);

        // Generate obstacles within available capacity.
        for (int i = 0; i < allowedAmount; i++) {

            Optional<GridPoint> availablePosition =
                    PlacementFinder.findAvailablePosition(
                            x,
                            y,
                            occupied,
                            randomSource
                    );

            // Stop if no available positions remain.
            if (availablePosition.isEmpty()) {

                break;
            }

            GridPoint position = availablePosition.get();

            obstacles.add(position);

            // Prevent duplicate obstacle placement.
            occupied.add(position);
        }
    }

    public ArrayList<GridPoint> getObstacles() {

        return obstacles;
    }

    public Color getColor() {

        return color;
    }

    public void reset() {

        obstacles.clear();
    }
}
