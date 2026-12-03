
package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CollisionCheckerTest {

    private final GridPoint tail =
            new GridPoint(1, 2);

    private final GridPoint middle =
            new GridPoint(2, 2);

    private final GridPoint neck =
            new GridPoint(3, 2);

    private final List<GridPoint> body =
            List.of(tail, middle, neck);

    @Test
    void shouldDetectObstacleCollision() {

        List<GridPoint> obstacles = List.of(
                new GridPoint(2, 3),
                new GridPoint(4, 4)
        );

        assertTrue(
                CollisionChecker.hitsObstacle(
                        new GridPoint(2, 3),
                        obstacles
                )
        );
    }

    @Test
    void shouldAllowPositionWithoutObstacle() {

        List<GridPoint> obstacles = List.of(
                new GridPoint(2, 3)
        );

        assertFalse(
                CollisionChecker.hitsObstacle(
                        new GridPoint(1, 1),
                        obstacles
                )
        );
    }

    @Test
    void shouldAllowMovementWithoutObstacles() {

        assertFalse(
                CollisionChecker.hitsObstacle(
                        new GridPoint(2, 3),
                        List.of()
                )
        );
    }

    @Test
    void shouldDetectCollisionWithMiddleBodySegment() {

        assertTrue(
                CollisionChecker.hitsSelf(
                        middle,
                        body,
                        false
                )
        );
    }

    @Test
    void shouldDetectCollisionWithNeck() {

        assertTrue(
                CollisionChecker.hitsSelf(
                        neck,
                        body,
                        false
                )
        );
    }

    @Test
    void shouldAllowMovementIntoUnoccupiedPosition() {

        assertFalse(
                CollisionChecker.hitsSelf(
                        new GridPoint(4, 2),
                        body,
                        false
                )
        );
    }

    @Test
    void shouldAllowMovementIntoDepartingTail() {

        assertFalse(
                CollisionChecker.hitsSelf(
                        tail,
                        body,
                        false
                )
        );
    }

    @Test
    void shouldDetectTailCollisionWhenGrowing() {

        assertTrue(
                CollisionChecker.hitsSelf(
                        tail,
                        body,
                        true
                )
        );
    }

    @Test
    void shouldDetectBodyCollisionWhenGrowing() {

        assertTrue(
                CollisionChecker.hitsSelf(
                        middle,
                        body,
                        true
                )
        );
    }

    @Test
    void shouldAllowUnoccupiedPositionWhenGrowing() {

        assertFalse(
                CollisionChecker.hitsSelf(
                        new GridPoint(4, 2),
                        body,
                        true
                )
        );
    }

    @Test
    void shouldHandleEmptyBody() {

        assertFalse(
                CollisionChecker.hitsSelf(
                        new GridPoint(1, 1),
                        List.of(),
                        false
                )
        );

        assertFalse(
                CollisionChecker.hitsSelf(
                        new GridPoint(1, 1),
                        List.of(),
                        true
                )
        );
    }

    @Test
    void shouldHandleSingleSegmentBody() {

        List<GridPoint> singleBody = List.of(tail);

        assertFalse(
                CollisionChecker.hitsSelf(
                        tail,
                        singleBody,
                        false
                )
        );

        assertTrue(
                CollisionChecker.hitsSelf(
                        tail,
                        singleBody,
                        true
                )
        );
    }

    @Test
    void shouldDetectObstacleAtWrappedPosition() {

        Board board = new Board(6, 5);

        GridPoint wrappedPosition =
                board.wrap(new GridPoint(-1, 2));

        List<GridPoint> obstacles = List.of(
                new GridPoint(5, 2)
        );

        assertTrue(
                CollisionChecker.hitsObstacle(
                        wrappedPosition,
                        obstacles
                )
        );
    }

    @Test
    void shouldDetectSelfCollisionAtWrappedPosition() {

        Board board = new Board(6, 5);

        GridPoint wrappedPosition =
                board.wrap(new GridPoint(6, 2));

        List<GridPoint> wrappedBody = List.of(
                new GridPoint(1, 2),
                new GridPoint(0, 2)
        );

        assertTrue(
                CollisionChecker.hitsSelf(
                        wrappedPosition,
                        wrappedBody,
                        false
                )
        );
    }

    @Test
    void shouldNotModifyBodyDuringCollisionCheck() {

        List<GridPoint> mutableBody =
                new ArrayList<>(body);

        CollisionChecker.hitsSelf(
                middle,
                mutableBody,
                false
        );

        assertEquals(body, mutableBody);
    }

    @Test
    void shouldNotModifyObstaclesDuringCollisionCheck() {

        List<GridPoint> obstacles =
                new ArrayList<>(
                        List.of(new GridPoint(2, 3))
                );

        List<GridPoint> original =
                new ArrayList<>(obstacles);

        CollisionChecker.hitsObstacle(
                new GridPoint(2, 3),
                obstacles
        );

        assertEquals(original, obstacles);
    }
}
