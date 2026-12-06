package com.comp2042.util;

import com.comp2042.model.GridPoint;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Provides bounded random placement within a gameplay board.
 *
 * <p>Identifies unoccupied grid positions that can be
 * used when placing gameplay objects such as coins
 * and obstacles.</p>
 *
 * <p>Uses an injected {@link RandomSource} to support
 * deterministic testing of placement behaviour.</p>
 *
 * <p>Available positions are identified before attempting
 * random coordinate selection. A limited number of random
 * attempts is permitted before selecting directly from
 * the available positions.</p>
 *
 * <p>This prevents indefinite random-placement loops
 * when the board is nearly full and provides explicit
 * handling when no available position remains.</p>
 *
 * @see GridPoint
 * @see RandomSource
 */
public final class PlacementFinder {

    /** Maximum coordinate-based random placement attempts. */
    private static final int MAX_RANDOM_ATTEMPTS = 4;

    /**
     * Prevents instantiation of this utility class.
     */
    private PlacementFinder() {
    }

    /**
     * Finds a randomly selected unoccupied board position.
     *
     * <p>Board positions are enumerated using zero-based
     * coordinates. The horizontal coordinate ranges from
     * zero to width minus one, while the vertical coordinate
     * ranges from zero to height minus one.</p>
     *
     * <p>Occupied positions are copied into a set to support
     * efficient membership checking. All available positions
     * are then collected in row-major order.</p>
     *
     * <p>When no available position exists, an empty optional
     * is returned without requesting a random value.</p>
     *
     * <p>Up to four coordinate-based random attempts are
     * performed. If none identifies an available position,
     * a position is selected directly from the available list.</p>
     *
     * <p>The supplied occupied collection is not modified.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param occupied the collection of occupied grid positions
     * @param randomSource the source of random integer values
     * @return an optional containing an available grid position,
     *         or an empty optional when the board is full
     * @throws IllegalArgumentException if either board
     *         dimension is not positive
     * @throws NullPointerException if the occupied collection is
     *         null, or if randomness is required and the random
     *         source is null
     */
    public static Optional<GridPoint> findAvailablePosition(
            int width,
            int height,
            Collection<GridPoint> occupied,
            RandomSource randomSource) {

        if (width <= 0 || height <= 0) {

            throw new IllegalArgumentException(
                    "Board dimensions must be positive"
            );
        }

        Set<GridPoint> occupiedCells =
                new HashSet<>(occupied);

        List<GridPoint> availableCells =
                new ArrayList<>();

        // Identify every available position.
        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                GridPoint position = new GridPoint(x, y);

                if (!occupiedCells.contains(position)) {

                    availableCells.add(position);
                }
            }
        }

        // No valid placement exists.
        if (availableCells.isEmpty()) {

            return Optional.empty();
        }

        // Preserve coordinate-based random selection,
        // but limit the number of attempts.
        for (int attempt = 0;
             attempt < MAX_RANDOM_ATTEMPTS;
             attempt++) {

            GridPoint position = new GridPoint(
                    randomSource.nextInt(width),
                    randomSource.nextInt(height)
            );

            if (!occupiedCells.contains(position)) {

                return Optional.of(position);
            }
        }

        // Guaranteed selection from valid positions.
        int selectedIndex = randomSource.nextInt(
                availableCells.size()
        );

        return Optional.of(
                availableCells.get(selectedIndex)
        );
    }
}