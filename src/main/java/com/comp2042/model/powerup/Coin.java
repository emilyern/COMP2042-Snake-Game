package com.comp2042.model.powerup;

import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.save.CoinSnapshot;

import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.PlacementFinder;
import com.comp2042.util.RandomSource;
import com.comp2042.util.ResourceLoader;

import javafx.scene.image.Image;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a collectible coin positioned on the game board.
 *
 * <p>Each coin contains an immutable position, coin type and
 * associated graphical resource. Score values and special
 * effects are delegated to {@link CoinType}, avoiding
 * duplicated behaviour across individual coin subclasses.</p>
 *
 * <p>Random placement is delegated to {@link PlacementFinder}.
 * An injected {@link RandomSource} supports deterministic testing
 * and prevents placement from depending directly on a particular
 * random number generator implementation.</p>
 *
 * @see CoinType
 * @see CoinFactory
 * @see PowerUpEffect
 * @see CoinSnapshot
 */
public class Coin {

    /** Position occupied by the coin. */
    private final GridPoint pos;

    // R07 - Store coin metadata centrally.

    /** Type defining the coin's score, image and effect. */
    private final CoinType type;

    // R07 - Load only the image belonging to this coin type.

    /** Image associated with the selected coin type. */
    private final Image image;

    /**
     * Creates a normal coin using the default random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the snake whose occupied positions must be avoided
     * @param obstacle the obstacles whose positions must be avoided
     * @throws NoAvailablePositionException if no free cell exists
     */
    public Coin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle) {

        this(x, y, snek, obstacle, new DefaultRandomSource());
    }

    /**
     * Creates a normal coin using an injected random source.
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @throws NoAvailablePositionException if no free cell exists
     */
    public Coin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle,
            RandomSource randomSource) {

        this(x, y, snek, obstacle, randomSource, CoinType.NORMAL);
    }

    // R07 - Shared constructor for all coin types.

    /**
     * Creates a coin of the specified type at an available
     * board position.
     *
     * <p>Loads the image associated with the coin type and
     * excludes all cells occupied by the snake and obstacles
     * from the placement search.</p>
     *
     * <p>If no suitable position exists, an exception is
     * raised rather than repeatedly attempting random placement.</p>
     *
     * @param x the board width in grid cells
     * @param y the board height in grid cells
     * @param snek the current snake
     * @param obstacle the current obstacle model
     * @param randomSource the random source used for placement
     * @param type the coin type to create
     * @throws NullPointerException if the coin type is null
     * @throws NoAvailablePositionException if no free cell exists
     */
    protected Coin(
            int x,
            int y,
            Snake snek,
            Obstacle obstacle,
            RandomSource randomSource,
            CoinType type) {

        this.type = Objects.requireNonNull(
                type,
                "Coin type must not be null"
        );

        // B21/R07 - Centralised resource loading.
        this.image = ResourceLoader.loadImage(
                type.getImagePath()
        );

        // B10 - Collect occupied board positions.
        Set<GridPoint> occupied = new HashSet<>(
                snek.getBody()
        );

        occupied.add(snek.getHead());

        occupied.addAll(obstacle.getObstacles());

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

    /**
     * Restores the exact coin position and metadata from
     * a saved snapshot without performing random placement.
     *
     * @param snapshot the saved coin state
     * @throws NullPointerException if the snapshot is null
     */
    public Coin(CoinSnapshot snapshot) {

        Objects.requireNonNull(snapshot);
        this.pos = snapshot.position();
        this.type = snapshot.type();
        this.image = ResourceLoader.loadImage(type.getImagePath());
    }

    /**
     * Returns the coin's position.
     *
     * @return the immutable grid coordinate of the coin
     */
    public GridPoint getPos() {
        return pos;
    }

    /**
     * Returns the type associated with this coin.
     *
     * @return the coin type
     */
    public CoinType getType() {
        return type;
    }

    // R07 - Delegate score points to coin metadata.

    /**
     * Returns the number of points awarded upon collection.
     *
     * @return the score value defined by the coin type
     */
    public int getPoints() {
        return getType().getPoints();
    }

    /**
     * Returns the image used to render the coin.
     *
     * @return the associated graphical resource
     */
    public Image getImage() {
        return image;
    }

    // R07 - Execute the assigned power-up strategy.

    /**
     * Executes the effect associated with this coin.
     *
     * <p>Effect execution is delegated to the coin type.
     * The supplied context provides access to supported
     * gameplay operations without requiring this class
     * to depend directly on the gameplay controller.</p>
     *
     * @param context the context in which the effect is applied
     * @throws NullPointerException if the context is null
     */
    public void applyEffect(PowerUpContext context) {
        type.applyEffect(context);
    }

    /**
     * Indicates that no available board position could
     * be found for a newly generated coin.
     *
     * <p>Callers may handle this condition as placement
     * exhaustion instead of allowing an infinite placement loop.</p>
     */
    public static final class NoAvailablePositionException
            extends IllegalStateException {

        /**
         * Creates an exception describing placement exhaustion.
         */
        private NoAvailablePositionException() {
            super("No available position for a new coin");
        }
    }
}