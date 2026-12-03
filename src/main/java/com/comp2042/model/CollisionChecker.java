
package com.comp2042.model;

import java.util.Collection;
import java.util.List;

public final class CollisionChecker {

    private CollisionChecker() {

    }

    public static boolean hitsObstacle(
            GridPoint position,
            Collection<GridPoint> obstacles) {

        return obstacles.contains(position);
    }

    public static boolean hitsSelf(
            GridPoint position,
            List<GridPoint> body,
            boolean growing) {

        // B09 - The tail moves away when the snake
        // is not growing.
        int firstOccupiedIndex = growing ? 0 : 1;

        for (int index = firstOccupiedIndex;
             index < body.size();
             index++) {

            if (body.get(index).equals(position)) {

                return true;
            }
        }

        return false;
    }
}
