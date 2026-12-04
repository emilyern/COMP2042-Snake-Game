package com.comp2042.model;

import com.comp2042.model.powerup.Coin;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.PlacementFinder;
import com.comp2042.util.RandomSource;

import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class Obstacle {

    private static final Color OBSTACLE_COLOR =
            Color.BLACK;

    private static final int MAX_OBSTACLES = 50;

    private final ArrayList<GridPoint> obstacles =
            new ArrayList<>();

    private final int width;

    private final int height;

    private final RandomSource randomSource;

    public Obstacle(int width, int height) {

        this(
                width,
                height,
                new DefaultRandomSource()
        );
    }

    public Obstacle(
            int width,
            int height,
            RandomSource randomSource) {

        this.width = width;

        this.height = height;

        this.randomSource = randomSource;
    }

    public void newObstacles(
            Snake snake,
            Coin coin,
            int amount) {

        generateObstacles(
                snake,
                coin.getPos(),
                amount
        );
    }

    // B06/B07/B10 - Preserve bounded obstacle placement.
    public void generateObstacles(
            Snake snake,
            GridPoint coinPosition,
            int amount) {

        int remainingCapacity =
                MAX_OBSTACLES - obstacles.size();

        int allowedAmount =
                Math.min(amount, remainingCapacity);

        if (allowedAmount <= 0) {

            return;
        }

        Set<GridPoint> occupiedPositions =
                new HashSet<>(snake.getBody());

        occupiedPositions.add(
                snake.getHead()
        );

        occupiedPositions.add(
                coinPosition
        );

        occupiedPositions.addAll(
                obstacles
        );

        for (int index = 0;
             index < allowedAmount;
             index++) {

            Optional<GridPoint> availablePosition =
                    PlacementFinder.findAvailablePosition(
                            width,
                            height,
                            occupiedPositions,
                            randomSource
                    );

            if (availablePosition.isEmpty()) {

                break;
            }

            GridPoint position =
                    availablePosition.get();

            addObstacle(position);

            occupiedPositions.add(position);
        }
    }

    // R17 - Package-private controlled insertion.
    void addObstacle(GridPoint position) {

        obstacles.add(
                Objects.requireNonNull(position)
        );
    }

    // R17 - Package-private bulk insertion for model setup.
    void addObstacles(Collection<GridPoint> positions) {

        for (GridPoint position : positions) {

            addObstacle(position);
        }
    }

    public Color getColor() {

        return OBSTACLE_COLOR;
    }

    // R17 - Return a defensive copy rather than
    // exposing the internal mutable collection.
    public ArrayList<GridPoint> getObstacles() {

        return new ArrayList<>(obstacles);
    }

    public void reset() {

        obstacles.clear();
    }
}