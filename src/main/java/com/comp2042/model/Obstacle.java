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

/**
 * Manages obstacle positions within the gameplay board.
 *
 * <p>This class is responsible for generating, storing
 * and removing obstacles while avoiding positions
 * already occupied by the snake, coin or existing
 * obstacles during random generation.</p>
 *
 * <p>Random placement is delegated to {@link PlacementFinder}.
 * The use of an injected {@link RandomSource} allows
 * deterministic obstacle generation during testing.</p>
 *
 * <p>Internal obstacle positions are protected through
 * controlled insertion methods and defensive copying.</p>
 *
 * @see Snake
 * @see Board
 * @see PlacementFinder
 * @see RandomSource
 */
public class Obstacle {

    /** Default graphical colour of obstacles. */
    private static final Color OBSTACLE_COLOR =
            Color.BLACK;

    /** Maximum obstacle count permitted by random generation. */
    private static final int MAX_OBSTACLES = 50;

    /** Internal collection of occupied obstacle positions. */
    private final ArrayList<GridPoint> obstacles =
            new ArrayList<>();

    /** Width of the gameplay board in grid cells. */
    private final int width;

    /** Height of the gameplay board in grid cells. */
    private final int height;

    /** Random number source used for obstacle placement. */
    private final RandomSource randomSource;

    /**
     * Creates an obstacle model using the default
     * random number source.
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     */
    public Obstacle(int width, int height) {

        this(
                width,
                height,
                new DefaultRandomSource()
        );
    }

    /**
     * Creates an obstacle model with an injected
     * random number source.
     *
     * <p>Dependency injection allows callers to provide
     * deterministic random values during automated
     * regression testing.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param randomSource the random source used during placement
     */
    public Obstacle(
            int width,
            int height,
            RandomSource randomSource) {

        this.width = width;

        this.height = height;

        this.randomSource = randomSource;
    }

    /**
     * Requests the generation of additional obstacles
     * using the current snake and coin positions.
     *
     * <p>Placement is delegated to
     * {@link #generateObstacles(Snake, GridPoint, int)}.</p>
     *
     * @param snake the snake whose occupied cells must be avoided
     * @param coin the current coin whose position must be avoided
     * @param amount the requested number of additional obstacles
     * @throws NullPointerException if the coin is null
     */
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

    /**
     * Generates additional obstacles at available board positions.
     *
     * <p>The requested amount is restricted by the remaining
     * obstacle capacity. If no additional obstacles are allowed,
     * the method returns without modifying the existing
     * obstacle collection.</p>
     *
     * <p>A set of occupied positions is constructed from the
     * snake's head, body, current coin and existing obstacles.
     * Newly generated positions are also added to this set,
     * preventing duplicate placement during the same operation.</p>
     *
     * <p>Generation terminates early when no available
     * position can be found. Consequently, the actual
     * number of generated obstacles may be lower than
     * the requested amount.</p>
     *
     * @param snake the snake whose occupied positions must be avoided
     * @param coinPosition the position of the current coin
     * @param amount the requested number of additional obstacles
     */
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

    /**
     * Inserts a specified obstacle position into the model.
     *
     * <p>This package-private operation supports controlled
     * board initialisation and restoration. The caller is
     * responsible for ensuring that the supplied position
     * satisfies the applicable board and placement rules.</p>
     *
     * <p>This method does not perform boundary validation,
     * duplicate detection or maximum-capacity validation.</p>
     *
     * @param position the obstacle position to insert
     * @throws NullPointerException if the position is null
     */
    void addObstacle(GridPoint position) {

        obstacles.add(
                Objects.requireNonNull(position)
        );
    }

    // R17 - Package-private bulk insertion for model setup.

    /**
     * Inserts a collection of obstacle positions.
     *
     * <p>Each position is inserted through
     * {@link #addObstacle(GridPoint)}. The caller must
     * validate the positions before bulk insertion.</p>
     *
     * <p>The operation is not transactional: positions
     * inserted before an invalid entry are not rolled back.</p>
     *
     * @param positions the obstacle positions to insert
     * @throws NullPointerException if the collection or
     *         one of its positions is null
     */
    void addObstacles(Collection<GridPoint> positions) {

        for (GridPoint position : positions) {

            addObstacle(position);
        }
    }

    /**
     * Returns the graphical colour used for obstacles.
     *
     * @return the obstacle rendering colour
     */
    public Color getColor() {

        return OBSTACLE_COLOR;
    }

    // R17 - Return a defensive copy rather than
    // exposing the internal mutable collection.

    /**
     * Returns a defensive copy of the current obstacle positions.
     *
     * <p>Modifying the returned collection does not modify
     * the internal obstacle collection. Individual positions
     * are immutable {@link GridPoint} records.</p>
     *
     * @return a mutable copy of the occupied obstacle positions
     */
    public ArrayList<GridPoint> getObstacles() {

        return new ArrayList<>(obstacles);
    }

    /**
     * Removes all existing obstacles.
     *
     * <p>The board dimensions and configured random source
     * remain unchanged, allowing the obstacle model to
     * be reused when a game session restarts.</p>
     */
    public void reset() {

        obstacles.clear();
    }
}