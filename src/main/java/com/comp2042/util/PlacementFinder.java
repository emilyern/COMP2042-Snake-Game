
package com.comp2042.util;

import com.comp2042.model.GridPoint;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class PlacementFinder {

    private static final int MAX_RANDOM_ATTEMPTS = 4;

    private PlacementFinder() {
    }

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
