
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

public class Coin {

    private final GridPoint pos;

    // R07 - Store coin metadata centrally.
    private final CoinType type;

    // R07 - Load only the image belonging to this coin type.
    private final Image image;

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

        this(
                x,
                y,
                snek,
                obstacle,
                randomSource,
                CoinType.NORMAL
        );
    }

    // R07 - Shared constructor for all coin types.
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

    /** Restores the exact coin position and metadata without random placement. */
    public Coin(CoinSnapshot snapshot) {
        Objects.requireNonNull(snapshot);
        this.pos = snapshot.position();
        this.type = snapshot.type();
        this.image = ResourceLoader.loadImage(type.getImagePath());
    }

    public GridPoint getPos() {

        return pos;
    }

    public CoinType getType() {

        return type;
    }

    // R07 - Delegate score points to coin metadata.
    public int getPoints() {

        return getType().getPoints();
    }

    public Image getImage() {

        return image;
    }

    // R07 - Execute the assigned power-up strategy.
    public void applyEffect(PowerUpContext context) {

        type.applyEffect(context);
    }

    public static final class NoAvailablePositionException
            extends IllegalStateException {

        private NoAvailablePositionException() {

            super("No available position for a new coin");
        }
    }
}
