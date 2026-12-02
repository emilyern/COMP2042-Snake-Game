
package com.comp2042.util;

import com.comp2042.model.GridPoint;

import java.util.Collection;
import java.util.Optional;

public final class PlacementFinder {

    private PlacementFinder() {
    }

    public static Optional<GridPoint> findAvailablePosition(
            int width,
            int height,
            Collection<GridPoint> occupied,
            RandomSource randomSource) {

        GridPoint position;

        do {

            position = new GridPoint(
                    randomSource.nextInt(width),
                    randomSource.nextInt(height)
            );

        } while (occupied.contains(position));

        return Optional.of(position);
    }
}
