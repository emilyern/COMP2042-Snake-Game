package com.comp2042.model;

import java.util.Collection;
import java.util.List;

/**
 * Provides stateless collision detection operations
 * for snake movement.
 *
 * <p>This utility class separates obstacle and self-collision
 * calculations from the mutable state of the snake.</p>
 *
 * <p>The supplied coordinates and collections are inspected
 * without being modified, allowing collision detection
 * to be tested independently of the game controller
 * and graphical interface.</p>
 *
 * @see Snake
 * @see Obstacle
 * @see GridPoint
 */
public final class CollisionChecker {

    /**
     * Prevents instantiation of this utility class.
     */
    private CollisionChecker() {

    }

    /**
     * Determines whether a proposed position overlaps
     * an existing obstacle.
     *
     * @param position the proposed snake position
     * @param obstacles the collection of occupied obstacle positions
     * @return {@code true} if an obstacle occupies the position;
     *         otherwise {@code false}
     */
    public static boolean hitsObstacle(
            GridPoint position,
            Collection<GridPoint> obstacles) {

        return obstacles.contains(position);
    }

    /**
     * Determines whether a proposed snake position
     * overlaps its own body.
     *
     * <p>The body is expected to be ordered from tail
     * to head, excluding the separately stored head.</p>
     *
     * <p>When the snake is not growing, the current tail
     * position is excluded from collision detection because
     * the tail will move away during the same movement tick.
     * When the snake is growing, the tail remains occupied
     * and must be included in the collision check.</p>
     *
     * @param position the proposed snake head position
     * @param body the snake body positions in tail-to-head order
     * @param growing whether the snake will grow during this movement
     * @return {@code true} if the proposed position causes
     *         a self-collision; otherwise {@code false}
     */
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